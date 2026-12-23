package io.github.lukas0923xcv.mobcrowd;

import java.lang.invoke.VarHandle;
import java.util.concurrent.locks.StampedLock;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/**
 * The entities of one chunk section that can be pushed, sorted into half-block columns by the min corner of their
 * bounding box.
 *
 * <p>A query returns exactly what a scan of the section's entity list returns: the same entities, by
 * their current bounding box, in the same order. The order matters because pushes are floating-point
 * additions. Every entity therefore has a place in {@link #ordered}, which keeps the order of the
 * section list, and {@link Hits} sorts by it.
 *
 * <p>Async ticks entities on several threads. Changes from one cell to another take the write lock and are
 * written down; queries take no lock and look again at the entities that changed meanwhile, so one that is
 * just moving to another cell is never missed. Entities that stay in their cell only lock that cell for an
 * instant.
 */
public final class CrowdIndex {
    private static final int GRID = 32;
    private static final int MASK = GRID - 1;
    private static final double CELLS_PER_BLOCK = 2.0;
    /** Entities wider than this, or with an unusual box, are kept in one extra cell that every query reads. */
    private static final double MAX_WIDTH = 1.0;
    private static final int WIDE = GRID * GRID;
    /** Covers the rounding of maxX - minX, also at the world border. */
    private static final double SLACK = 1.0e-4;
    private static final int READ_TRIES = 4;
    private static final int REMEMBERED = 64;
    private static final int EVERYTHING = -1;

    /**
     * Held for every change. Searches only take it when they can't keep up with the changes; normally
     * they look at {@link #version} the same way as in {@link Cell}.
     */
    private final StampedLock lock = new StampedLock();
    private int version;
    private final int[] writtenOrders = new int[REMEMBERED];
    private final Body[] writtenBodies = new Body[REMEMBERED];
    /** Created when first used, and kept: crowds come back to the same places. */
    private final Cell[] cells = new Cell[WIDE + 1];
    private double maxWidth;
    /** All entities in the order of the section list, with gaps where one has left. */
    private Body[] ordered = new Body[64];
    private int nextOrder;
    private int count;
    private boolean disposed;

    public void add(Entity entity) {
        if (PushScope.isNeverPushable(entity.getClass())) {
            return; // no search is for them, and a farm has hundreds of items and orbs next to its mobs
        }
        Body body = Body.of(entity);
        long stamp = this.lock.writeLock();
        try {
            if (this.nextOrder == this.ordered.length) {
                this.startWrite(EVERYTHING, null);
                this.closeGaps();
                this.endWrite();
            }
            double maxWidth = this.maxWidth;
            this.startWrite(this.nextOrder, body);
            this.ordered[this.nextOrder] = body;
            body.order = this.nextOrder++;
            this.count++;
            body.index = this;
            // Cell.add has a fence between showing the cell and reading the mob. If the mob has moved on
            // before that, on another thread that did not see the index yet, the column has to follow.
            this.insert(body, this.columnOf(entity));
            this.settle(body);
            this.endWrite(maxWidth);
        } finally {
            this.lock.unlockWrite(stamp);
        }
    }

    public void remove(Entity entity) {
        if (PushScope.isNeverPushable(entity.getClass())) {
            return;
        }
        Body body = Body.of(entity);
        long stamp = this.lock.writeLock();
        try {
            if (body.index == this) {
                this.startWrite(body.order, null);
                body.cell.remove(body);
                this.ordered[body.order] = null;
                this.count--;
                body.index = null;
                this.endWrite();
            }
        } finally {
            this.lock.unlockWrite(stamp);
        }
    }

    /** Called after the entity's bounding box or position changed. */
    void moved(Body body) {
        AABB box = body.entity.getBoundingBox();
        if (width(box) <= this.maxWidth && column(body.entity, box) == body.column) {
            body.updateBox();
            return;
        }
        long stamp = this.lock.writeLock();
        try {
            if (body.index == this) {
                double maxWidth = this.maxWidth;
                this.startWrite(body.order, body);
                body.cell.updateBox(body);
                this.settle(body);
                this.endWrite(maxWidth);
            }
        } finally {
            this.lock.unlockWrite(stamp);
        }
    }

    /**
     * Lets go of all entities, for when the section goes back to plain scans. A query on another thread
     * may still have this index in hand, and {@link #collect} tells it that the index is out of use.
     */
    public void dispose() {
        long stamp = this.lock.writeLock();
        try {
            this.startWrite(EVERYTHING, null);
            for (Body body : this.ordered) {
                if (body != null) {
                    body.cell.remove(body);
                    body.index = null;
                }
            }
            this.disposed = true;
            this.endWrite();
        } finally {
            this.lock.unlockWrite(stamp);
        }
    }

    /** @return false if this index is out of use; nothing was collected then */
    public boolean collect(Entity pusher, AABB box, PushScope scope) {
        Body except = Body.of(pusher);
        Hits hits = scope.hits;
        int from = hits.count();
        boolean done = false;
        for (int i = 0; i < READ_TRIES && !done; i++) {
            hits.setCount(from);
            int writes = this.version >>> 1;
            VarHandle.loadLoadFence();
            this.find(box, hits);
            VarHandle.loadLoadFence();
            done = this.version == writes << 1 || this.catchUp(writes, box, hits);
        }
        boolean usable = !this.disposed;
        if (!done) {
            long stamp = this.lock.readLock();
            try {
                hits.setCount(from);
                this.find(box, hits);
                usable = !this.disposed;
            } finally {
                this.lock.unlockRead(stamp);
            }
        }
        if (usable) {
            hits.accept(from, except, scope);
        } else {
            hits.setCount(from);
        }
        return usable;
    }

    /**
     * Looks again at the mobs that came, left or changed their cell after the first {@code seen} writes.
     * The search may have missed them, or found them in both cells; the last hit of a mob counts.
     *
     * @return false if everything has to be read again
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
            for (int write = seen; write != writes; write++) {
                int order = this.writtenOrders[write & REMEMBERED - 1];
                Body body = this.writtenBodies[write & REMEMBERED - 1];
                if (order == EVERYTHING) {
                    return false;
                }
                if (body == null) {
                    hits.addGone(order);
                } else {
                    Entity entity = body.entity;
                    if (entity.getBoundingBox().intersects(box)) {
                        hits.ensureRoom(1);
                        hits.add(body, order << Cell.FLAG_BITS | body.readFlags(), entity.getX(), entity.getZ(),
                            entity.getBoundingBox().minY);
                    } else {
                        hits.addGone(order);
                    }
                }
            }
            VarHandle.loadLoadFence();
            // a write that has started since may have replaced the oldest entry
            if ((this.version >>> 1) - seen >= REMEMBERED) {
                return false;
            }
            seen = writes;
        }
        return false;
    }

    /**
     * Before every change, with the write lock held.
     *
     * @param order of the mob that changes, or {@link #EVERYTHING}
     * @param body null if it leaves
     */
    private void startWrite(int order, Body body) {
        int write = this.version >>> 1 & REMEMBERED - 1;
        this.writtenOrders[write] = order;
        this.writtenBodies[write] = body;
        VarHandle.storeStoreFence();
        this.version++;
        VarHandle.storeStoreFence();
    }

    private void endWrite() {
        VarHandle.storeStoreFence();
        this.version++;
    }

    /** A wider mob than all before makes searches look further, so running ones have to start again. */
    private void endWrite(double maxWidthBefore) {
        this.endWrite();
        if (this.maxWidth != maxWidthBefore) {
            this.startWrite(EVERYTHING, null);
            this.endWrite();
        }
    }

    private void closeGaps() {
        Body[] old = this.ordered;
        Body[] packed = new Body[this.count > old.length / 2 ? old.length * 2 : old.length];
        int next = 0;
        for (Body body : old) {
            if (body != null) {
                packed[next] = body;
                body.cell.setOrder(body, next++);
            }
        }
        this.ordered = packed;
        this.nextOrder = next;
    }

    private void find(AABB box, Hits hits) {
        this.findIn(WIDE, box, hits);
        long minX = gridLine(box.minX - this.maxWidth - SLACK);
        long minZ = gridLine(box.minZ - this.maxWidth - SLACK);
        long maxX = Math.min(gridLine(box.maxX), minX + MASK);
        long maxZ = Math.min(gridLine(box.maxZ), minZ + MASK);
        for (long x = minX; x <= maxX; x++) {
            for (long z = minZ; z <= maxZ; z++) {
                this.findIn(cell(x, z), box, hits);
            }
        }
    }

    private void findIn(int column, AABB box, Hits hits) {
        Cell cell = this.cells[column];
        if (cell != null) {
            cell.find(box, hits);
        }
    }

    /** Brings the body into the cell of its current box. */
    private void settle(Body body) {
        for (int column; (column = this.columnOf(body.entity)) != body.column; ) {
            body.cell.remove(body);
            this.insert(body, column);
        }
    }

    private void insert(Body body, int column) {
        Cell cell = this.cells[column];
        if (cell == null) {
            cell = new Cell(column == WIDE);
            VarHandle.storeStoreFence(); // searches read it without a lock
            this.cells[column] = cell;
        }
        body.column = column;
        cell.add(body);
    }

    private int columnOf(Entity entity) {
        AABB box = entity.getBoundingBox();
        double width = width(box);
        if (width <= MAX_WIDTH) {
            this.maxWidth = Math.max(this.maxWidth, width);
        }
        return column(entity, box);
    }

    private static double width(AABB box) {
        return Math.max(box.maxX - box.minX, box.maxZ - box.minZ);
    }

    private static int column(Entity entity, AABB box) {
        // written so that NaN counts as wide
        return width(box) <= MAX_WIDTH && Cell.isOrdinary(entity, box) ? cell(gridLine(box.minX), gridLine(box.minZ)) : WIDE;
    }

    /** The grid repeats every 16 blocks, so boxes that reach out of the section need no special case. */
    private static int cell(long x, long z) {
        return (int) (x & MASK) * GRID + (int) (z & MASK);
    }

    private static long gridLine(double coordinate) {
        return (long) Math.floor(coordinate * CELLS_PER_BLOCK);
    }
}
