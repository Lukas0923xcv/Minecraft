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
    /** minX, minY, minZ, maxX, maxY, maxZ of the bounding box, then x and z of the position */
    static final int ROW = 8;
    /** The lowest bits of {@link #tags} hold the flags of {@link Body}, the others the order. */
    static final int FLAG_BITS = 4;
    /** Set in a tag, but not a flag of the body: the mob has left, and any earlier hit of it is void. */
    static final int GONE = 8;
    private static final int READ_TRIES = 4;
    private static final int REMEMBERED = 64;

    private int version;
    private int size;
    private double[] rows = new double[8 * ROW];
    private int[] tags = new int[8];
    private Body[] bodies = new Body[8];
    /** The slots of the last writes; write number n is the one that raises the version from 2n to 2n + 2. */
    private final int[] written = new int[REMEMBERED];

    synchronized void add(Body body) {
        int slot = this.size;
        this.startWrite(slot);
        if (slot == this.bodies.length) {
            this.rows = Arrays.copyOf(this.rows, slot * 2 * ROW);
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
        this.tags[slot] = body.order << FLAG_BITS | body.readFlags();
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
        System.arraycopy(this.rows, last * ROW, this.rows, slot * ROW, ROW);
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
        double[] rows = this.rows;
        int row = body.slot * ROW;
        rows[row] = box.minX;
        rows[row + 1] = box.minY;
        rows[row + 2] = box.minZ;
        rows[row + 3] = box.maxX;
        rows[row + 4] = box.maxY;
        rows[row + 5] = box.maxZ;
    }

    private void copyPosition(Body body) {
        Vec3 position = body.entity.position();
        int row = body.slot * ROW;
        this.rows[row + 6] = position.x;
        this.rows[row + 7] = position.z;
    }

    /**
     * Adds every body whose box touches {@code box}; the test is the one of {@code AABB.intersects}. A mob
     * that moves meanwhile is added once more, or as {@link #GONE}, and its last hit counts.
     */
    void find(Body except, AABB box, Hits hits) {
        int before = hits.count();
        for (int i = 0; i < READ_TRIES; i++) {
            int writes = this.version >>> 1;
            VarHandle.loadLoadFence();
            this.scan(except, box, hits);
            VarHandle.loadLoadFence();
            if (this.version == writes << 1 || this.catchUp(writes, except, box, hits)) {
                return;
            }
            hits.setCount(before);
        }
        synchronized (this) {
            this.scan(except, box, hits);
        }
    }

    /**
     * Reads the rows again that were written after the first {@code seen} writes.
     *
     * @return false if that didn't come to an end, so the whole cell has to be read again
     */
    private boolean catchUp(int seen, Body except, AABB box, Hits hits) {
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
                this.readAgain(this.written[write & REMEMBERED - 1], except, box, hits);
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

    private void readAgain(int slot, Body except, AABB box, Hits hits) {
        double[] rows = this.rows;
        int[] tags = this.tags;
        Body[] bodies = this.bodies;
        int row = slot * ROW;
        if (slot >= tags.length || slot >= bodies.length || row >= rows.length) {
            return; // read in the middle of a write, which the next round looks at
        }
        Body body = bodies[slot];
        if (body != null && body != except) {
            boolean touches = rows[row] < box.maxX && rows[row + 3] > box.minX
                && rows[row + 2] < box.maxZ && rows[row + 5] > box.minZ
                && rows[row + 1] < box.maxY && rows[row + 4] > box.minY;
            hits.add(body, touches ? tags[slot] : tags[slot] | GONE, rows[row + 6], rows[row + 7]);
        }
    }

    private void scan(Body except, AABB box, Hits hits) {
        double minX = box.minX;
        double minY = box.minY;
        double minZ = box.minZ;
        double maxX = box.maxX;
        double maxY = box.maxY;
        double maxZ = box.maxZ;
        double[] rows = this.rows;
        int[] tags = this.tags;
        Body[] bodies = this.bodies;
        // The arrays only differ in length while another thread replaces them. That thread then adds a body,
        // and its row is read afterwards.
        int size = Math.min(Math.min(this.size, bodies.length), Math.min(tags.length, rows.length / ROW));
        hits.ensureRoom(size);
        int found = hits.count();
        int[] foundTags = hits.tags;
        double[] foundXs = hits.xs;
        double[] foundZs = hits.zs;
        Body[] foundBodies = hits.bodies;
        for (int i = 0, row = 0; i < size; i++, row += ROW) {
            if (rows[row] < maxX && rows[row + 3] > minX && rows[row + 2] < maxZ && rows[row + 5] > minZ
                && rows[row + 1] < maxY && rows[row + 4] > minY) {
                Body body = bodies[i];
                if (body != null && body != except) {
                    foundTags[found] = tags[i];
                    foundXs[found] = rows[row + 6];
                    foundZs[found] = rows[row + 7];
                    foundBodies[found++] = body;
                }
            }
        }
        hits.setCount(found);
    }
}
