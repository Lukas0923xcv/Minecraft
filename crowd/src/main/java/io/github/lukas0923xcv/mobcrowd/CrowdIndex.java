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
 * additions. Every entity therefore carries its position in the section list as a sequence number,
 * and the hits are sorted by it.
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
    private static final int INDEX_BITS = 20;

    private static final ThreadLocal<Hits> HITS = ThreadLocal.withInitial(Hits::new);

    private final StampedLock lock = new StampedLock();
    private final Entity[][] cells = new Entity[WIDE + 1][];
    private final int[] sizes = new int[WIDE + 1];
    private double maxWidth;
    private long nextOrder;

    public void add(Entity entity) {
        long stamp = this.lock.writeLock();
        try {
            IndexedEntity e = (IndexedEntity) entity;
            e.mobcrowd$setOrder(this.nextOrder++);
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
     * Lets go of all entities, for when the section goes back to plain scans. The cells stay filled,
     * because a query on another thread may still be reading them.
     */
    public void dispose() {
        long stamp = this.lock.writeLock();
        try {
            for (int cell = 0; cell <= WIDE; cell++) {
                for (int i = 0; i < this.sizes[cell]; i++) {
                    ((IndexedEntity) this.cells[cell][i]).mobcrowd$setIndex(null);
                }
            }
        } finally {
            this.lock.unlockWrite(stamp);
        }
    }

    public void collect(Entity except, AABB box, Predicate<? super Entity> filter, ArrayList<Entity> out) {
        Hits hits = HITS.get();
        boolean done = false;
        for (int i = 0; i < OPTIMISTIC_TRIES && !done; i++) {
            long stamp = this.lock.tryOptimisticRead();
            if (stamp != 0L) {
                this.find(except, box, hits);
                done = this.lock.validate(stamp);
            } else {
                Thread.onSpinWait();
            }
        }
        if (!done) {
            long stamp = this.lock.readLock();
            try {
                this.find(except, box, hits);
            } finally {
                this.lock.unlockRead(stamp);
            }
        }
        hits.drainTo(filter, out);
    }

    private void find(Entity except, AABB box, Hits hits) {
        hits.size = 0;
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
        private Entity[] entities = new Entity[64];
        private long[] keys = new long[64];
        private int size;

        void add(Entity entity) {
            if (this.size == this.entities.length) {
                this.entities = Arrays.copyOf(this.entities, this.size * 2);
                this.keys = Arrays.copyOf(this.keys, this.size * 2);
            }
            this.entities[this.size] = entity;
            this.keys[this.size] = ((IndexedEntity) entity).mobcrowd$order() << INDEX_BITS | this.size;
            this.size++;
        }

        void drainTo(Predicate<? super Entity> filter, ArrayList<Entity> out) {
            Arrays.sort(this.keys, 0, this.size);
            for (int i = 0; i < this.size; i++) {
                Entity entity = this.entities[(int) this.keys[i] & (1 << INDEX_BITS) - 1];
                if (!entity.isSpectator() && !(entity instanceof EnderDragon) && filter.test(entity)) {
                    out.add(entity);
                }
            }
            Arrays.fill(this.entities, 0, this.size, null);
            this.size = 0;
        }
    }
}
