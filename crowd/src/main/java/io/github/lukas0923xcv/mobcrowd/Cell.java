package io.github.lukas0923xcv.mobcrowd;

import java.lang.invoke.VarHandle;
import java.util.Arrays;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The mobs of one half-block column, with everything the neighbour search reads of them side by side in
 * memory. In a crowd every mob reads the data of hundreds of others, and following a pointer to each of
 * them costs far more than the comparison itself.
 *
 * <p>Writers hold the monitor of the cell. Readers take no lock: {@link #version} is odd or has changed
 * if they may have read a half-written row. With many threads in one crowd that happens to a good part of
 * the searches, so they only read the rows again that {@link #written} names.
 */
final class Cell {
    /** The lowest bits of {@link #tags} hold the flags of {@link Body}, the others the order. */
    static final int FLAG_BITS = 5;
    /** Set in a tag, but not a flag of the body: the mob has left, and any earlier hit of it is void. */
    static final int GONE = 8;
    private static final int READ_TRIES = 4;
    private static final int REMEMBERED = 64;

    private int version;
    private int size;
    // The bounding boxes and the positions. One array for each number, so that the CPU can compare several
    // mobs at once.
    private double[] minX = new double[8];
    private double[] minY = new double[8];
    private double[] minZ = new double[8];
    private double[] maxX = new double[8];
    private double[] maxY = new double[8];
    private double[] maxZ = new double[8];
    private double[] xs = new double[8];
    private double[] zs = new double[8];
    private int[] tags = new int[8];
    private Body[] bodies = new Body[8];
    /** Whether a boat was ever in here. Only their pushes depend on heights, so other cells don't copy them. */
    private boolean boats;
    /** The slots of the last writes; write number n is the one that raises the version from 2n to 2n + 2. */
    private final int[] written = new int[REMEMBERED];

    synchronized void add(Body body) {
        int slot = this.size;
        this.startWrite(slot);
        if (slot == this.bodies.length) {
            this.minX = Arrays.copyOf(this.minX, slot * 2);
            this.minY = Arrays.copyOf(this.minY, slot * 2);
            this.minZ = Arrays.copyOf(this.minZ, slot * 2);
            this.maxX = Arrays.copyOf(this.maxX, slot * 2);
            this.maxY = Arrays.copyOf(this.maxY, slot * 2);
            this.maxZ = Arrays.copyOf(this.maxZ, slot * 2);
            this.xs = Arrays.copyOf(this.xs, slot * 2);
            this.zs = Arrays.copyOf(this.zs, slot * 2);
            this.tags = Arrays.copyOf(this.tags, slot * 2);
            this.bodies = Arrays.copyOf(this.bodies, slot * 2);
        }
        this.bodies[slot] = body;
        body.cell = this;
        body.slot = slot;
        // The mob may change on another thread right now. Either that thread sees the cell (see
        // Body.update), or this one sees the change.
        VarHandle.fullFence();
        this.copyBox(body);
        this.copyPosition(body);
        int flags = body.readFlags();
        this.tags[slot] = body.order << FLAG_BITS | flags;
        if ((flags & Body.BOAT) != 0) {
            this.boats = true;
        }
        this.size = slot + 1;
        VarHandle.storeStoreFence();
        this.version++;
    }

    /**
     * The last body moves into the free slot. A reader that has seen the removed one already learns from
     * the {@link CrowdIndex} that it has left.
     */
    synchronized void remove(Body body) {
        int slot = body.slot;
        int last = this.size - 1;
        this.startWrite(slot);
        this.size = last;
        Body moved = this.bodies[last];
        this.minX[slot] = this.minX[last];
        this.minY[slot] = this.minY[last];
        this.minZ[slot] = this.minZ[last];
        this.maxX[slot] = this.maxX[last];
        this.maxY[slot] = this.maxY[last];
        this.maxZ[slot] = this.maxZ[last];
        this.xs[slot] = this.xs[last];
        this.zs[slot] = this.zs[last];
        this.tags[slot] = this.tags[last];
        this.bodies[slot] = moved;
        this.bodies[last] = null;
        moved.slot = slot;
        body.cell = null;
        VarHandle.storeStoreFence();
        this.version++;
    }

    /** @return false if the body has left this cell */
    synchronized boolean update(Body body, int what) {
        if (body.cell != this) {
            return false;
        }
        if (what == Body.FLAGS) {
            // one int, which readers can't see half-written
            this.tags[body.slot] = body.order << FLAG_BITS | body.readFlags();
            return true;
        }
        this.startWrite(body.slot);
        if (what == Body.BOX) {
            this.copyBox(body);
        } else {
            this.copyPosition(body);
        }
        VarHandle.storeStoreFence();
        this.version++;
        return true;
    }

    private void startWrite(int slot) {
        this.written[this.version >>> 1 & REMEMBERED - 1] = slot;
        VarHandle.storeStoreFence();
        this.version++;
        VarHandle.storeStoreFence();
    }

    synchronized void setOrder(Body body, int order) {
        body.order = order;
        this.tags[body.slot] = order << FLAG_BITS | body.readFlags();
    }

    private void copyBox(Body body) {
        AABB box = body.entity.getBoundingBox();
        int slot = body.slot;
        this.minX[slot] = box.minX;
        this.minY[slot] = box.minY;
        this.minZ[slot] = box.minZ;
        this.maxX[slot] = box.maxX;
        this.maxY[slot] = box.maxY;
        this.maxZ[slot] = box.maxZ;
    }

    private void copyPosition(Body body) {
        Vec3 position = body.entity.position();
        this.xs[body.slot] = position.x;
        this.zs[body.slot] = position.z;
    }

    /**
     * Adds every body, with whether its box touches {@code box} as {@code AABB.intersects} says. A mob
     * that moves meanwhile is added once more, or as {@link #GONE}, and its last hit counts.
     */
    void find(AABB box, Hits hits) {
        int before = hits.count();
        for (int i = 0; i < READ_TRIES; i++) {
            int writes = this.version >>> 1;
            VarHandle.loadLoadFence();
            this.scan(box, hits);
            VarHandle.loadLoadFence();
            if (this.version == writes << 1 || this.catchUp(writes, box, hits)) {
                return;
            }
            hits.setCount(before);
        }
        synchronized (this) {
            this.scan(box, hits);
        }
    }

    /**
     * Reads the rows again that were written after the first {@code seen} writes.
     *
     * @return false if that didn't come to an end, so the whole cell has to be read again
     */
    private boolean catchUp(int seen, AABB box, Hits hits) {
        for (int i = 0; i < REMEMBERED; i++) {
            int version = this.version;
            VarHandle.loadLoadFence();
            if (version == seen << 1) {
                return true;
            }
            if ((version & 1) != 0) {
                Thread.onSpinWait();
                continue;
            }
            int writes = version >>> 1;
            if (writes - seen >= REMEMBERED) {
                return false;
            }
            hits.ensureRoom(writes - seen);
            for (int write = seen; write != writes; write++) {
                this.readAgain(this.written[write & REMEMBERED - 1], box, hits);
            }
            VarHandle.loadLoadFence();
            // a write that has started since may have replaced the oldest slot
            if ((this.version >>> 1) - seen >= REMEMBERED) {
                return false;
            }
            seen = writes;
        }
        return false;
    }

    private void readAgain(int slot, AABB box, Hits hits) {
        if (slot < this.room()) { // otherwise a write is going on, and the next round looks at its result
            Body body = this.bodies[slot];
            if (body != null) {
                boolean touches = this.minX[slot] < box.maxX && this.maxX[slot] > box.minX
                    && this.minZ[slot] < box.maxZ && this.maxZ[slot] > box.minZ
                    && this.minY[slot] < box.maxY && this.maxY[slot] > box.minY;
                int tag = this.tags[slot];
                hits.add(body, touches ? tag : tag | GONE, this.xs[slot], this.zs[slot], this.minY[slot]);
            }
        }
    }

    /** The arrays only differ in length while another thread replaces them. They never get shorter. */
    private int room() {
        int room = Math.min(this.bodies.length, this.tags.length);
        room = Math.min(room, Math.min(this.minX.length, this.maxX.length));
        room = Math.min(room, Math.min(this.minY.length, this.maxY.length));
        room = Math.min(room, Math.min(this.minZ.length, this.maxZ.length));
        return Math.min(room, Math.min(this.xs.length, this.zs.length));
    }

    /**
     * Copies the whole cell, also the mobs that don't touch the box. In a crowd nearly all do, and copying
     * whole arrays is much faster: each single write of an object into an array has to tell the garbage
     * collector about it.
     */
    private void scan(AABB box, Hits hits) {
        // a body that is being added right now is read again afterwards
        int size = Math.min(this.size, this.room());
        int at = hits.append(size);
        double[] overlaps = hits.scratch(size);
        this.compare(box, overlaps, size);
        System.arraycopy(overlaps, 0, hits.overlaps, at, size);
        System.arraycopy(this.tags, 0, hits.tags, at, size);
        System.arraycopy(this.xs, 0, hits.xs, at, size);
        System.arraycopy(this.zs, 0, hits.zs, at, size);
        System.arraycopy(this.bodies, 0, hits.bodies, at, size);
        if (this.boats || hits.withHeights) {
            System.arraycopy(this.minY, 0, hits.heights, at, size);
        }
    }

    /**
     * Writes a number above 0 for every box that touches {@code box}. {@code a < b} and {@code b - a > 0} are
     * the same for all doubles, also for NaN and infinity. Without branches the compiler can do several
     * boxes at once, as long as all arrays are used with the same index.
     */
    private void compare(AABB box, double[] overlaps, int size) {
        double boxMinX = box.minX;
        double boxMinY = box.minY;
        double boxMinZ = box.minZ;
        double boxMaxX = box.maxX;
        double boxMaxY = box.maxY;
        double boxMaxZ = box.maxZ;
        double[] minX = this.minX;
        double[] minY = this.minY;
        double[] minZ = this.minZ;
        double[] maxX = this.maxX;
        double[] maxY = this.maxY;
        double[] maxZ = this.maxZ;
        for (int i = 0; i < size; i++) {
            double x = Math.min(boxMaxX - minX[i], maxX[i] - boxMinX);
            double y = Math.min(boxMaxY - minY[i], maxY[i] - boxMinY);
            double z = Math.min(boxMaxZ - minZ[i], maxZ[i] - boxMinZ);
            overlaps[i] = Math.min(Math.min(x, z), y);
        }
    }
}
