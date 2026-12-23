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
 * if they may have read a half-written row, and then they read the cell again.
 */
final class Cell {
    /** minX, minY, minZ, maxX, maxY, maxZ of the bounding box, then x and z of the position */
    static final int ROW = 8;
    /** The lowest bits of {@link #tags} hold the flags of {@link Body}, the others the order. */
    static final int FLAG_BITS = 4;
    private static final int READ_TRIES = 16;

    private int version;
    private int size;
    private double[] rows = new double[8 * ROW];
    private int[] tags = new int[8];
    private Body[] bodies = new Body[8];

    synchronized void add(Body body) {
        int slot = this.size;
        this.version++;
        VarHandle.storeStoreFence();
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

    synchronized void remove(Body body) {
        int slot = body.slot;
        int last = this.size - 1;
        this.version++;
        VarHandle.storeStoreFence();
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
        this.version++;
        VarHandle.storeStoreFence();
        if (what == Body.BOX) {
            this.copyBox(body);
        } else {
            this.copyPosition(body);
        }
        VarHandle.storeStoreFence();
        this.version++;
        return true;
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

    /** Adds every body whose box touches {@code box}; the test is the one of {@code AABB.intersects}. */
    void find(Body except, AABB box, Hits hits) {
        int before = hits.count();
        for (int i = 0; i < READ_TRIES; i++) {
            int version = this.version;
            VarHandle.loadLoadFence();
            if ((version & 1) == 0) {
                this.scan(except, box, hits);
                VarHandle.loadLoadFence();
                if (this.version == version) {
                    return;
                }
                hits.setCount(before);
            }
            Thread.onSpinWait();
        }
        synchronized (this) {
            this.scan(except, box, hits);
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
        // the arrays only differ in length while another thread replaces them; the cell is then read again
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
