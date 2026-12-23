package io.github.lukas0923xcv.mobcrowd;

import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.locks.StampedLock;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.AABB;

/**
 * The entities of one chunk section, sorted into half-block columns by the min corner of their
 * bounding box.
 *
 * <p>A query returns exactly what a scan of the section's entity list returns: the same entities, by
 * their current bounding box, in the same order. The order matters because pushes are floating-point
 * additions. Every entity therefore has a place in {@link #ordered}, which keeps the order of the
 * section list, and a query marks its hits there and reads them back from front to back.
 *
 * <p>Async ticks entities on several threads. Changes of a cell take the write lock; queries read
 * optimistically and repeat if a change came in between, so an entity that is just moving from one
 * cell to another is never missed. Entities that stay in their cell cost no lock at all.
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

    private static final ThreadLocal<Hits> HITS = ThreadLocal.withInitial(Hits::new);

    private final StampedLock lock = new StampedLock();
    private final Entity[][] cells = new Entity[WIDE + 1][];
    private final int[] sizes = new int[WIDE + 1];
    private double maxWidth;
    /** All entities in the order of the section list, with gaps where one has left. */
    private Entity[] ordered = new Entity[64];
    private int nextOrder;
    private int count;
    private boolean disposed;

    public void add(Entity entity) {
        long stamp = this.lock.writeLock();
        try {
            IndexedEntity e = (IndexedEntity) entity;
            if (this.nextOrder == this.ordered.length) {
                this.closeGaps();
            }
            this.ordered[this.nextOrder] = entity;
            e.mobcrowd$setOrder(this.nextOrder++);
            this.count++;
            this.insert(entity, this.cellOf(entity.getBoundingBox()));
            e.mobcrowd$setIndex(this);
            // The mob may move on another thread right now. Either that thread sees the index (see
            // EntityMixin), or this one sees the new box.
            VarHandle.fullFence();
            int cell = this.cellOf(entity.getBoundingBox());
            if (cell != e.mobcrowd$cell()) {
                this.takeOut(e);
                this.insert(entity, cell);
            }
        } finally {
            this.lock.unlockWrite(stamp);
        }
    }

    public void remove(Entity entity) {
        long stamp = this.lock.writeLock();
        try {
            IndexedEntity e = (IndexedEntity) entity;
            if (e.mobcrowd$index() == this) {
                this.takeOut(e);
                this.ordered[e.mobcrowd$order()] = null;
                this.count--;
                e.mobcrowd$setIndex(null);
            }
        } finally {
            this.lock.unlockWrite(stamp);
        }
    }

    /** Called after the entity's bounding box changed. */
    public void moved(Entity entity) {
        IndexedEntity e = (IndexedEntity) entity;
        AABB box = entity.getBoundingBox();
        if (width(box) <= this.maxWidth && column(box) == e.mobcrowd$cell()) {
            return;
        }
        long stamp = this.lock.writeLock();
        try {
            if (e.mobcrowd$index() == this) {
                int cell = this.cellOf(entity.getBoundingBox());
                if (cell != e.mobcrowd$cell()) {
                    this.takeOut(e);
                    this.insert(entity, cell);
                }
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
            for (int cell = 0; cell <= WIDE; cell++) {
                for (int i = 0; i < this.sizes[cell]; i++) {
                    ((IndexedEntity) this.cells[cell][i]).mobcrowd$setIndex(null);
                }
            }
            this.disposed = true;
        } finally {
            this.lock.unlockWrite(stamp);
        }
    }

    /** @return false if this index is out of use; nothing was collected then */
    public boolean collect(Entity except, AABB box, Predicate<? super Entity> filter, ArrayList<Entity> out) {
        Hits hits = HITS.get();
        boolean done = false;
        boolean usable = false;
        for (int i = 0; i < OPTIMISTIC_TRIES && !done; i++) {
            long stamp = this.lock.tryOptimisticRead();
            if (stamp != 0L) {
                this.find(except, box, hits);
                usable = !this.disposed;
                done = this.lock.validate(stamp);
            } else {
                Thread.onSpinWait();
            }
        }
        if (!done) {
            long stamp = this.lock.readLock();
            try {
                this.find(except, box, hits);
                usable = !this.disposed;
            } finally {
                this.lock.unlockRead(stamp);
            }
        }
        if (usable) {
            hits.drainTo(filter, out);
        }
        return usable;
    }

    private void closeGaps() {
        Entity[] old = this.ordered;
        Entity[] packed = new Entity[this.count > old.length / 2 ? old.length * 2 : old.length];
        int next = 0;
        for (Entity entity : old) {
            if (entity != null) {
                packed[next] = entity;
                ((IndexedEntity) entity).mobcrowd$setOrder(next++);
            }
        }
        this.ordered = packed;
        this.nextOrder = next;
    }

    private void find(Entity except, AABB box, Hits hits) {
        hits.begin(this.ordered);
        this.scanCell(WIDE, except, box, hits);
        long minX = gridLine(box.minX - this.maxWidth - SLACK);
        long minZ = gridLine(box.minZ - this.maxWidth - SLACK);
        long maxX = Math.min(gridLine(box.maxX), minX + MASK);
        long maxZ = Math.min(gridLine(box.maxZ), minZ + MASK);
        for (long x = minX; x <= maxX; x++) {
            for (long z = minZ; z <= maxZ; z++) {
                this.scanCell(cell(x, z), except, box, hits);
            }
        }
        hits.putInOrder();
    }

    private void scanCell(int cell, Entity except, AABB box, Hits hits) {
        Entity[] entities = this.cells[cell];
        if (entities == null) {
            return;
        }
        int size = Math.min(this.sizes[cell], entities.length);
        for (int i = 0; i < size; i++) {
            Entity entity = entities[i];
            // null only while another thread changes the cell; the lock check then repeats the query
            if (entity != null && entity != except && entity.getBoundingBox().intersects(box)) {
                hits.add(entity);
            }
        }
    }

    private int cellOf(AABB box) {
        double width = width(box);
        if (width <= MAX_WIDTH) {
            this.maxWidth = Math.max(this.maxWidth, width);
        }
        return column(box);
    }

    private void insert(Entity entity, int cell) {
        int slot = this.sizes[cell];
        Entity[] entities = this.cells[cell];
        if (entities == null) {
            this.cells[cell] = entities = new Entity[8];
        } else if (slot == entities.length) {
            this.cells[cell] = entities = Arrays.copyOf(entities, slot * 2);
        }
        entities[slot] = entity;
        this.sizes[cell] = slot + 1;
        ((IndexedEntity) entity).mobcrowd$setPlace(cell, slot);
    }

    private void takeOut(IndexedEntity e) {
        int cell = e.mobcrowd$cell();
        int slot = e.mobcrowd$slot();
        int last = --this.sizes[cell];
        Entity[] entities = this.cells[cell];
        Entity moved = entities[last];
        entities[slot] = moved;
        entities[last] = null;
        ((IndexedEntity) moved).mobcrowd$setPlace(cell, slot);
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

    private static final class Hits {
        private Entity[] ordered;
        private long[] marks = new long[1];
        private int firstWord;
        private int lastWord;
        private Entity[] found = new Entity[64];
        private int size;

        void begin(Entity[] ordered) {
            this.ordered = ordered;
            if (this.marks.length < ordered.length >> 6) {
                this.marks = new long[ordered.length >> 6]; // all marks are cleared at this point
            }
            this.firstWord = Integer.MAX_VALUE;
            this.lastWord = -1;
        }

        void add(Entity entity) {
            int order = ((IndexedEntity) entity).mobcrowd$order();
            if (order >= this.ordered.length) {
                return; // another thread is closing the gaps; the lock check then repeats the query
            }
            int word = order >> 6;
            this.marks[word] |= 1L << order;
            this.firstWord = Math.min(this.firstWord, word);
            this.lastWord = Math.max(this.lastWord, word);
        }

        /** Has to run before the lock check, because the places can change after it. */
        void putInOrder() {
            this.size = 0;
            for (int word = this.firstWord; word <= this.lastWord; word++) {
                long marked = this.marks[word];
                this.marks[word] = 0L;
                if (this.size + Long.SIZE > this.found.length) {
                    this.found = Arrays.copyOf(this.found, this.found.length * 2);
                }
                for (; marked != 0L; marked &= marked - 1) {
                    this.found[this.size++] = this.ordered[(word << 6) + Long.numberOfTrailingZeros(marked)];
                }
            }
            this.ordered = null;
        }

        void drainTo(Predicate<? super Entity> filter, ArrayList<Entity> out) {
            out.ensureCapacity(out.size() + this.size);
            for (int i = 0; i < this.size; i++) {
                Entity entity = this.found[i];
                if (!entity.isSpectator() && !(entity instanceof EnderDragon) && filter.test(entity)) {
                    out.add(entity);
                }
            }
            Arrays.fill(this.found, 0, this.size, null);
        }
    }
}
