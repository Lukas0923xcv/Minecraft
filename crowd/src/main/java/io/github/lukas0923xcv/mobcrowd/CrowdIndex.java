package io.github.lukas0923xcv.mobcrowd;

import java.util.concurrent.locks.StampedLock;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/**
 * The entities of one chunk section, sorted into half-block columns by the min corner of their
 * bounding box.
 *
 * <p>A query returns exactly what a scan of the section's entity list returns: the same entities, by
 * their current bounding box, in the same order. The order matters because pushes are floating-point
 * additions. Every entity therefore has a place in {@link #ordered}, which keeps the order of the
 * section list, and {@link Hits} sorts by it.
 *
 * <p>Async ticks entities on several threads. Changes from one cell to another take the write lock; queries
 * read optimistically and repeat if such a change came in between, so an entity that is just moving from
 * one cell to another is never missed. Entities that stay in their cell only lock that cell for an instant.
 */
public final class CrowdIndex {
    private static final int GRID = 32;
    private static final int MASK = GRID - 1;
    private static final double CELLS_PER_BLOCK = 2.0;
    /** Entities wider than this are kept in one extra cell that every query reads. */
    private static final double MAX_WIDTH = 1.0;
    private static final int WIDE = GRID * GRID;
    /** Covers the rounding of maxX - minX, also at the world border. */
    private static final double SLACK = 1.0e-4;
    private static final int OPTIMISTIC_TRIES = 4;

    private final StampedLock lock = new StampedLock();
    /** Created when first used, and kept: crowds come back to the same places. */
    private final Cell[] cells = new Cell[WIDE + 1];
    private double maxWidth;
    /** All entities in the order of the section list, with gaps where one has left. */
    private Body[] ordered = new Body[64];
    private int nextOrder;
    private int count;
    private boolean disposed;

    public void add(Entity entity) {
        Body body = Body.of(entity);
        long stamp = this.lock.writeLock();
        try {
            if (this.nextOrder == this.ordered.length) {
                this.closeGaps();
            }
            this.ordered[this.nextOrder] = body;
            body.order = this.nextOrder++;
            this.count++;
            body.index = this;
            // Cell.add has a fence between showing the cell and reading the mob. If the mob has moved on
            // before that, on another thread that did not see the index yet, the column has to follow.
            this.insert(body, this.columnOf(entity.getBoundingBox()));
            this.settle(body);
        } finally {
            this.lock.unlockWrite(stamp);
        }
    }

    public void remove(Entity entity) {
        Body body = Body.of(entity);
        long stamp = this.lock.writeLock();
        try {
            if (body.index == this) {
                body.cell.remove(body);
                this.ordered[body.order] = null;
                this.count--;
                body.index = null;
            }
        } finally {
            this.lock.unlockWrite(stamp);
        }
    }

    /** Called after the entity's bounding box changed. */
    void moved(Body body) {
        AABB box = body.entity.getBoundingBox();
        if (width(box) <= this.maxWidth && column(box) == body.column) {
            body.update(Body.BOX);
            return;
        }
        long stamp = this.lock.writeLock();
        try {
            if (body.index == this) {
                body.cell.update(body, Body.BOX);
                this.settle(body);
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
            for (Body body : this.ordered) {
                if (body != null) {
                    body.cell.remove(body);
                    body.index = null;
                }
            }
            this.disposed = true;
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
        boolean usable = false;
        int orders = 0;
        for (int i = 0; i < OPTIMISTIC_TRIES && !done; i++) {
            long stamp = this.lock.tryOptimisticRead();
            if (stamp != 0L) {
                hits.setCount(from);
                this.find(except, box, hits);
                usable = !this.disposed;
                orders = this.nextOrder;
                done = this.lock.validate(stamp);
            } else {
                Thread.onSpinWait();
            }
        }
        if (!done) {
            long stamp = this.lock.readLock();
            try {
                hits.setCount(from);
                this.find(except, box, hits);
                usable = !this.disposed;
                orders = this.nextOrder;
            } finally {
                this.lock.unlockRead(stamp);
            }
        }
        if (usable) {
            hits.accept(from, orders, scope);
        } else {
            hits.setCount(from);
        }
        return usable;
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

    private void find(Body except, AABB box, Hits hits) {
        this.findIn(WIDE, except, box, hits);
        long minX = gridLine(box.minX - this.maxWidth - SLACK);
        long minZ = gridLine(box.minZ - this.maxWidth - SLACK);
        long maxX = Math.min(gridLine(box.maxX), minX + MASK);
        long maxZ = Math.min(gridLine(box.maxZ), minZ + MASK);
        for (long x = minX; x <= maxX; x++) {
            for (long z = minZ; z <= maxZ; z++) {
                this.findIn(cell(x, z), except, box, hits);
            }
        }
    }

    private void findIn(int column, Body except, AABB box, Hits hits) {
        Cell cell = this.cells[column];
        if (cell != null) {
            cell.find(except, box, hits);
        }
    }

    /** Brings the body into the cell of its current box. */
    private void settle(Body body) {
        for (int column; (column = this.columnOf(body.entity.getBoundingBox())) != body.column; ) {
            body.cell.remove(body);
            this.insert(body, column);
        }
    }

    private void insert(Body body, int column) {
        Cell cell = this.cells[column];
        if (cell == null) {
            this.cells[column] = cell = new Cell();
        }
        body.column = column;
        cell.add(body);
    }

    private int columnOf(AABB box) {
        double width = width(box);
        if (width <= MAX_WIDTH) {
            this.maxWidth = Math.max(this.maxWidth, width);
        }
        return column(box);
    }

    private static double width(AABB box) {
        return Math.max(box.maxX - box.minX, box.maxZ - box.minZ);
    }

    private static int column(AABB box) {
        // written so that NaN counts as wide
        return width(box) <= MAX_WIDTH ? cell(gridLine(box.minX), gridLine(box.minZ)) : WIDE;
    }

    /** The grid repeats every 16 blocks, so boxes that reach out of the section need no special case. */
    private static int cell(long x, long z) {
        return (int) (x & MASK) * GRID + (int) (z & MASK);
    }

    private static long gridLine(double coordinate) {
        return (long) Math.floor(coordinate * CELLS_PER_BLOCK);
    }
}
