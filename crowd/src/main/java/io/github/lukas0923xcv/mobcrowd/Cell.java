package io.github.lukas0923xcv.mobcrowd;

import java.lang.invoke.VarHandle;
import java.util.Arrays;
import net.minecraft.world.entity.Entity;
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
    static final int FLAG_BITS = 7;
    /** Set in a tag, but not a flag of the body: the mob has left, and any earlier hit of it is void. */
    static final int GONE = 8;
    private static final int READ_TRIES = 4;
    private static final int REMEMBERED = 64;

    private int version;
    private int size;
    // One array for each number, so that the CPU can compare several mobs at once. The box of an ordinary mob
    // follows from its position and its size. The size nearly never changes, so with many threads only the
    // position travels from one core to the next.
    private double[] xs = new double[8];
    private double[] ys = new double[8];
    private double[] zs = new double[8];
    private double[] halfWidths = new double[8];
    private double[] heights = new double[8];
    /** The boxes as they are, for a cell with other entities too; otherwise null. */
    private Boxes boxes;
    private int[] tags = new int[8];
    private Body[] bodies = new Body[8];
    /** Whether a boat was ever in here. Only their pushes depend on heights, so other cells don't copy them. */
    private boolean boats;
    /** The slots of the last writes; write number n is the one that raises the version from 2n to 2n + 2. */
    private final int[] written = new int[REMEMBERED];

    /** @param unusual whether to take entities that aren't {@link #isOrdinary} */
    Cell(boolean unusual) {
        this.boxes = unusual ? new Boxes(8) : null;
    }

    /** Whether the box is the one that the entity's position and size give. */
    static boolean isOrdinary(Entity entity, AABB box) {
        Vec3 position = entity.position();
        float halfWidth = entity.getBbWidth() / 2.0F;
        return box.minX == position.x - halfWidth && box.maxX == position.x + halfWidth
            && box.minZ == position.z - halfWidth && box.maxZ == position.z + halfWidth
            && box.minY == position.y && box.maxY == position.y + entity.getBbHeight();
    }

    synchronized void add(Body body) {
        int slot = this.size;
        this.startWrite(slot);
        if (slot == this.bodies.length) {
            this.xs = Arrays.copyOf(this.xs, slot * 2);
            this.ys = Arrays.copyOf(this.ys, slot * 2);
            this.zs = Arrays.copyOf(this.zs, slot * 2);
            this.halfWidths = Arrays.copyOf(this.halfWidths, slot * 2);
            this.heights = Arrays.copyOf(this.heights, slot * 2);
            if (this.boxes != null) {
                Boxes larger = this.boxes.copyOf(slot * 2);
                VarHandle.storeStoreFence(); // searches read it without a lock
                this.boxes = larger;
            }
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
        this.xs[slot] = this.xs[last];
        this.ys[slot] = this.ys[last];
        this.zs[slot] = this.zs[last];
        this.halfWidths[slot] = this.halfWidths[last];
        this.heights[slot] = this.heights[last];
        if (this.boxes != null) {
            this.boxes.set(slot, this.boxes.get(last));
        }
        this.tags[slot] = this.tags[last];
        this.bodies[slot] = moved;
        this.bodies[last] = null;
        moved.slot = slot;
        body.cell = null;
        VarHandle.storeStoreFence();
        this.version++;
    }

    /** Does nothing if the body has left this cell. */
    synchronized void updateFlags(Body body) {
        if (body.cell == this) {
            int tag = body.order << FLAG_BITS | body.readFlags();
            if (this.tags[body.slot] != tag) {
                this.tags[body.slot] = tag; // one int, which readers can't see half-written
            }
        }
    }

    /** Does nothing if the body has left this cell. */
    synchronized void updateBox(Body body) {
        if (body.cell == this && !this.isCurrent(body)) {
            this.startWrite(body.slot);
            this.copyBox(body);
            VarHandle.storeStoreFence();
            this.version++;
        }
    }

    /** Even a write that changes nothing takes the memory away from all other cores. */
    private boolean isCurrent(Body body) {
        int slot = body.slot;
        Entity entity = body.entity;
        Vec3 position = entity.position();
        return this.xs[slot] == position.x && this.ys[slot] == position.y && this.zs[slot] == position.z
            && this.halfWidths[slot] == entity.getBbWidth() / 2.0F && this.heights[slot] == entity.getBbHeight()
            && (this.boxes == null || this.boxes.get(slot).equals(entity.getBoundingBox()));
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
        int slot = body.slot;
        Entity entity = body.entity;
        Vec3 position = entity.position();
        this.xs[slot] = position.x;
        if (this.ys[slot] != position.y) {
            this.ys[slot] = position.y;
        }
        this.zs[slot] = position.z;
        float halfWidth = entity.getBbWidth() / 2.0F;
        float height = entity.getBbHeight();
        if (this.halfWidths[slot] != halfWidth || this.heights[slot] != height) {
            this.halfWidths[slot] = halfWidth;
            this.heights[slot] = height;
        }
        if (this.boxes != null) {
            this.boxes.set(slot, entity.getBoundingBox());
        }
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
                double x = this.xs[slot];
                double y = this.ys[slot];
                double z = this.zs[slot];
                double halfWidth = this.halfWidths[slot];
                AABB current = this.boxes != null ? this.boxes.get(slot)
                    : new AABB(x - halfWidth, y, z - halfWidth, x + halfWidth, y + this.heights[slot], z + halfWidth);
                int tag = this.tags[slot];
                hits.add(body, current.intersects(box) ? tag : tag | GONE, x, z, current.minY);
            }
        }
    }

    /** The arrays only differ in length while another thread replaces them. They never get shorter. */
    private int room() {
        int room = Math.min(this.bodies.length, this.tags.length);
        room = Math.min(room, Math.min(this.xs.length, Math.min(this.ys.length, this.zs.length)));
        room = Math.min(room, Math.min(this.halfWidths.length, this.heights.length));
        return this.boxes == null ? room : Math.min(room, this.boxes.minX.length);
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
        if (this.boxes != null) {
            this.boxes.compare(box, overlaps, size);
        } else {
            this.compare(box, overlaps, size);
        }
        System.arraycopy(overlaps, 0, hits.overlaps, at, size);
        System.arraycopy(this.tags, 0, hits.tags, at, size);
        System.arraycopy(this.xs, 0, hits.xs, at, size);
        System.arraycopy(this.zs, 0, hits.zs, at, size);
        System.arraycopy(this.bodies, 0, hits.bodies, at, size);
        if (this.boats || hits.withHeights) {
            System.arraycopy(this.boxes != null ? this.boxes.minY : this.ys, 0, hits.heights, at, size);
        }
    }

    /**
     * Writes a number above 0 for every box that touches {@code box}. {@code a < b} and {@code b - a > 0} are
     * the same for all doubles, also for NaN and infinity. Without branches the compiler can do several
     * boxes at once, as long as all arrays are used with the same index. The boxes are worked out the same
     * way as in {@code EntityDimensions.makeBoundingBox}.
     */
    private void compare(AABB box, double[] overlaps, int size) {
        double boxMinX = box.minX;
        double boxMinY = box.minY;
        double boxMinZ = box.minZ;
        double boxMaxX = box.maxX;
        double boxMaxY = box.maxY;
        double boxMaxZ = box.maxZ;
        double[] xs = this.xs;
        double[] ys = this.ys;
        double[] zs = this.zs;
        double[] halfWidths = this.halfWidths;
        double[] heights = this.heights;
        for (int i = 0; i < size; i++) {
            double halfWidth = halfWidths[i];
            double x = Math.min(boxMaxX - (xs[i] - halfWidth), (xs[i] + halfWidth) - boxMinX);
            double y = Math.min(boxMaxY - ys[i], (ys[i] + heights[i]) - boxMinY);
            double z = Math.min(boxMaxZ - (zs[i] - halfWidth), (zs[i] + halfWidth) - boxMinZ);
            overlaps[i] = Math.min(Math.min(x, z), y);
        }
    }

    private static final class Boxes {
        final double[] minX;
        final double[] minY;
        final double[] minZ;
        final double[] maxX;
        final double[] maxY;
        final double[] maxZ;

        Boxes(int length) {
            this.minX = new double[length];
            this.minY = new double[length];
            this.minZ = new double[length];
            this.maxX = new double[length];
            this.maxY = new double[length];
            this.maxZ = new double[length];
        }

        Boxes copyOf(int length) {
            Boxes copy = new Boxes(length);
            System.arraycopy(this.minX, 0, copy.minX, 0, this.minX.length);
            System.arraycopy(this.minY, 0, copy.minY, 0, this.minY.length);
            System.arraycopy(this.minZ, 0, copy.minZ, 0, this.minZ.length);
            System.arraycopy(this.maxX, 0, copy.maxX, 0, this.maxX.length);
            System.arraycopy(this.maxY, 0, copy.maxY, 0, this.maxY.length);
            System.arraycopy(this.maxZ, 0, copy.maxZ, 0, this.maxZ.length);
            return copy;
        }

        AABB get(int slot) {
            return new AABB(this.minX[slot], this.minY[slot], this.minZ[slot], this.maxX[slot], this.maxY[slot], this.maxZ[slot]);
        }

        void set(int slot, AABB box) {
            this.minX[slot] = box.minX;
            this.minY[slot] = box.minY;
            this.minZ[slot] = box.minZ;
            this.maxX[slot] = box.maxX;
            this.maxY[slot] = box.maxY;
            this.maxZ[slot] = box.maxZ;
        }

        /** The same as {@link Cell#compare}. */
        void compare(AABB box, double[] overlaps, int size) {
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
}
