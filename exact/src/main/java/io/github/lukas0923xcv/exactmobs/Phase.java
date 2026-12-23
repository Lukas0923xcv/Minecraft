package io.github.lukas0923xcv.exactmobs;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReferenceArray;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The entity phase of one level in one tick, or the part of it since the last {@link Engine#restart}.
 *
 * <p>Time is counted in events. An event is one mob reaching {@code pushEntities}. The server thread ticks all
 * mobs in vanilla's order and only writes the events down. What they add to the motions is calculated
 * when a motion is needed, or before that by a worker thread. Every mob's additions are done in vanilla's
 * order, and additions to different mobs don't depend on each other.
 */
final class Phase {
    /** So few events are compared one by one, without the grid. */
    static final int SHORT = 96;
    /** Half a block, like the columns of mobcrowd. */
    private static final double CELLS_PER_BLOCK = 2.0;
    /** Anything wider would make every search look at many cells. Whoever touches it uses vanilla's code. */
    private static final double MAX_WIDTH = 3.0;
    private static final int SPARE_RANKS = 64;

    final ServerLevel level;
    /** In the order of vanilla's tick list as far as they are in it, then the others. */
    Rec[] recs;
    int recCount;
    /** Recs up to here have a turn in this phase. */
    int turns;
    final Rows events;
    final int[] eventRecs;
    int ranks;
    /** Larger than any box of a regular mob. They only grow, and a larger one never gives a wrong answer. */
    double widthX;
    double widthZ;
    private final AtomicReferenceArray<Cell> cells;
    private final int cellMask;
    private int cellCount;

    /** The number of events so far. Everything the calculation of an earlier event reads was written before. */
    volatile int now;
    /** The mob that ticks now, for the workers to know which ones come next. */
    volatile int turn;

    // shared by the workers
    final AtomicInteger nextTurn = new AtomicInteger();
    final AtomicInteger nextOwn = new AtomicInteger();
    final AtomicInteger nextSweep = new AtomicInteger();
    final AtomicInteger nextFinish = new AtomicInteger();
    final AtomicInteger finished = new AtomicInteger();
    volatile boolean finishing;
    volatile Throwable failure;

    // only used by the server thread
    private final Scratch scratch;
    private final List<Rec> held = new ArrayList<>();
    private final List<Rec> dirty = new ArrayList<>();
    private final List<Rec> odd = new ArrayList<>();
    private final List<Rec> eager = new ArrayList<>();
    private final Long2ObjectOpenHashMap<int[]> sectionRanks = new Long2ObjectOpenHashMap<>();
    private final boolean nobodyInTeam;
    private long knownChunk = Long.MIN_VALUE;
    private boolean knownTicking;
    boolean restart;
    /** A boat or something else that others bump into is in the level. */
    private boolean solidEntities;
    private final Collisions collisions;
    private static int phases;

    private Phase(ServerLevel level, int room, Scratch scratch) {
        this.level = level;
        this.scratch = scratch;
        this.collisions = new Collisions(level, ++phases);
        this.recs = new Rec[room];
        this.events = new Rows(room * 2);
        this.eventRecs = new int[room * 2];
        int cells = Integer.highestOneBit(room * 4) * 2;
        this.cells = new AtomicReferenceArray<>(cells);
        this.cellMask = cells - 1;
        this.nobodyInTeam = level.getScoreboard().getPlayerTeams().stream().allMatch(team -> team.getPlayers().isEmpty());
    }

    /** @return null if there is no crowd that would be worth it, or something the engine doesn't know */
    static Phase begin(ServerLevel level, EntitySectionStorage<Entity> sections, Iterable<Entity> tickOrder, Scratch scratch) {
        if (!level.dragonParts().isEmpty()) {
            return null;
        }
        Long2ObjectOpenHashMap<List<Entity>> bySection = new Long2ObjectOpenHashMap<>();
        int count = 0;
        boolean[] solids = new boolean[1];
        LongIterator all = sections.getAllChunksWithExistingSections().iterator();
        while (all.hasNext()) {
            LongIterator keys = sectionKeys(sections, all.nextLong());
            while (keys.hasNext()) {
                long key = keys.nextLong();
                EntitySection<Entity> section = sections.getSection(key);
                if (section != null && section.getStatus().isAccessible()) {
                    List<Entity> entities = new ArrayList<>();
                    section.getEntities().forEach(e -> {
                        if (Kinds.canBeHit(e.getClass())) {
                            solids[0] = true;
                        }
                        if (Kinds.canBePushed(e.getClass())) {
                            entities.add(e);
                        }
                    });
                    if (!entities.isEmpty()) {
                        bySection.put(key, entities);
                        count += entities.size();
                    }
                }
            }
        }
        if (count < Engine.MIN_MOBS) {
            return null;
        }
        Phase phase = new Phase(level, count + count / 8 + 64, scratch);
        phase.solidEntities = solids[0];
        phase.fill(bySection, tickOrder);
        if (phase.recCount - phase.odd.size() < Engine.MIN_MOBS || phase.odd.size() > Engine.MAX_ODD) {
            phase.detach();
            return null;
        }
        phase.releaseHeld(null);
        return phase;
    }

    private static LongIterator sectionKeys(EntitySectionStorage<Entity> sections, long chunk) {
        return LongArrayList.wrap(sections.getExistingSectionPositionsInChunk(chunk).toArray()).iterator();
    }

    private void fill(Long2ObjectOpenHashMap<List<Entity>> bySection, Iterable<Entity> tickOrder) {
        // Vanilla goes through the sections in the order of their keys, and through each in the order of its list.
        // A mob that changes its section goes to the end of the new list, so every list gets spare ranks.
        LongAVLTreeSet keys = new LongAVLTreeSet();
        for (long key : bySection.keySet()) {
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        keys.add(SectionPos.offset(key, x, y, z));
                    }
                }
            }
        }
        for (long key : keys) {
            List<Entity> entities = bySection.get(key);
            int size = entities == null ? 0 : entities.size();
            int first = this.ranks;
            this.ranks += size + size / 4 + SPARE_RANKS;
            this.sectionRanks.put(key, new int[] {first + size, this.ranks});
            for (int i = 0; i < size; i++) {
                Rec rec = new Rec(this, entities.get(i), -1);
                rec.rank = first + i;
                rec.state.exact$setRec(rec);
            }
        }
        for (Entity entity : tickOrder) {
            Rec rec = ((EntityState) entity).exact$rec();
            if (rec != null) {
                rec.id = this.recCount;
                this.recs[this.recCount++] = rec;
            }
        }
        this.turns = this.recCount;
        for (List<Entity> entities : bySection.values()) {
            for (Entity entity : entities) {
                Rec rec = ((EntityState) entity).exact$rec();
                if (rec.id < 0) {
                    rec.id = this.recCount;
                    this.recs[this.recCount++] = rec;
                }
            }
        }
        for (int i = 0; i < this.recCount; i++) {
            this.update(this.recs[i]);
        }
    }

    // ---- grid ----

    static int cellOf(double coordinate) {
        return Mth.floor(coordinate * CELLS_PER_BLOCK);
    }

    int firstCellX(Rec rec) {
        return cellOf(rec.minX - this.widthX);
    }

    int lastCellX(Rec rec) {
        return cellOf(rec.maxX);
    }

    int firstCellZ(Rec rec) {
        return cellOf(rec.minZ - this.widthZ);
    }

    int lastCellZ(Rec rec) {
        return cellOf(rec.maxZ);
    }

    private static int hash(int x, int z) {
        int h = x * 0x9E3779B1 + z * 0x85EBCA77;
        return h ^ h >>> 15;
    }

    Cell cell(int x, int z) {
        int slot = hash(x, z) & this.cellMask;
        while (true) {
            Cell cell = this.cells.getAcquire(slot);
            if (cell == null || cell.cellX == x && cell.cellZ == z) {
                return cell;
            }
            slot = slot + 1 & this.cellMask;
        }
    }

    private Cell cellOf(Rec rec) {
        int x = cellOf(rec.minX);
        int z = cellOf(rec.minZ);
        int slot = hash(x, z) & this.cellMask;
        while (true) {
            Cell cell = this.cells.getPlain(slot);
            if (cell == null) {
                cell = new Cell(x, z);
                this.cells.setRelease(slot, cell);
                if (++this.cellCount > this.cellMask / 2) {
                    this.restart = true;
                }
                return cell;
            }
            if (cell.cellX == x && cell.cellZ == z) {
                return cell;
            }
            slot = slot + 1 & this.cellMask;
        }
    }

    // ---- what the hooks report, all on the server thread ----

    void markDirty(Rec rec) {
        if (!rec.dirty) {
            rec.dirty = true;
            this.dirty.add(rec);
        }
    }

    /** Vanilla forgot the block at the feet of the mob, so an answer the engine has is out of date too. */
    void forgetFeet(Rec rec) {
        this.hold(rec); // whoever asked until now saw the old one
        rec.feet = null;
        this.markDirty(rec);
    }

    void enteredSection(Entity entity) {
        if (entity.level() != this.level) {
            return;
        }
        this.solidEntities |= Kinds.canBeHit(entity.getClass());
        if (!Kinds.canBePushed(entity.getClass())) {
            return;
        }
        Rec rec = ((EntityState) entity).exact$rec();
        if (rec == null) {
            if (this.recCount == this.recs.length) {
                this.restart = true;
                return;
            }
            rec = new Rec(this, entity, this.recCount);
            this.recs[this.recCount++] = rec;
            rec.state.exact$setRec(rec);
        }
        int[] ranks = this.sectionRanks.get(SectionPos.asLong(entity.blockPosition()));
        if (ranks == null || ranks[0] == ranks[1]) {
            this.restart = true;
        } else {
            rec.nextRank = ranks[0]++;
        }
        this.markDirty(rec);
    }

    /** A block changed. If vanilla hasn't looked it up for a mob yet, it would see the new one from now on. */
    void blockChanged(BlockPos pos) {
        this.collisions.blockChanged();
        for (int i = this.eager.size() - 1; i >= 0; i--) {
            Rec rec = this.eager.get(i);
            if (rec.feet != null && rec.entity.blockPosition().equals(pos)) {
                if (rec.kind == Rec.REGULAR) {
                    this.hold(rec); // gives the entity the old block if somebody asked for it
                }
                rec.feet = null;
                this.markDirty(rec);
            }
        }
    }

    // ---- changes ----

    private void flush() {
        for (int i = 0; i < this.dirty.size(); i++) {
            Rec rec = this.dirty.get(i);
            rec.dirty = false;
            this.update(rec);
        }
        this.dirty.clear();
    }

    /** Brings what the engine knows about a mob up to date. It holds from the next event on. */
    private void update(Rec rec) {
        if (rec.nextRank >= 0) {
            this.hold(rec);
            if (rec.kind == Rec.REGULAR) {
                this.retire(rec);
            }
            rec.rank = rec.nextRank;
            rec.nextRank = -1;
        }
        int kind = this.kindOf(rec);
        if (rec.kind == Rec.REGULAR) {
            if (kind == Rec.REGULAR && rec.rows != null && this.hasSameBox(rec)) {
                return;
            }
            this.hold(rec);
            this.retire(rec);
        }
        if (kind != rec.kind) {
            if (rec.kind == Rec.ODD) {
                Rec last = this.odd.removeLast();
                if (last != rec) {
                    this.odd.set(rec.oddIndex, last);
                    last.oddIndex = rec.oddIndex;
                }
            } else if (rec.kind == Rec.REGULAR) {
                this.held.remove(rec); // stays locked, so that no worker touches it
            }
            if (kind == Rec.ODD) {
                rec.oddIndex = this.odd.size();
                this.odd.add(rec);
            } else if (kind == Rec.REGULAR) {
                this.held.add(rec);
            }
            rec.kind = kind;
        }
        if (kind == Rec.REGULAR) {
            this.copyBox(rec);
            Cell cell = this.cellOf(rec);
            if (cell.mobs.isFull()) {
                cell.mobs = cell.mobs.grown();
            }
            rec.cell = cell;
            rec.rows = cell.mobs;
            rec.row = cell.mobs.add(rec, this.now);
        }
    }

    private void retire(Rec rec) {
        if (rec.rows != null) {
            rec.cell.mobs.to[rec.row] = this.now;
            rec.rows = null;
        }
    }

    private boolean hasSameBox(Rec rec) {
        AABB box = rec.entity.getBoundingBox();
        Vec3 position = rec.entity.position();
        return box.minX == rec.minX && box.minY == rec.minY && box.minZ == rec.minZ
            && box.maxX == rec.maxX && box.maxY == rec.maxY && box.maxZ == rec.maxZ
            && position.x == rec.x && position.z == rec.z;
    }

    private void copyBox(Rec rec) {
        AABB box = rec.entity.getBoundingBox();
        Vec3 position = rec.entity.position();
        rec.minX = box.minX;
        rec.minY = box.minY;
        rec.minZ = box.minZ;
        rec.maxX = box.maxX;
        rec.maxY = box.maxY;
        rec.maxZ = box.maxZ;
        rec.x = position.x;
        rec.z = position.z;
        this.widthX = Math.max(this.widthX, box.maxX - box.minX + 1.0E-3);
        this.widthZ = Math.max(this.widthZ, box.maxZ - box.minZ + 1.0E-3);
    }

    private int kindOf(Rec rec) {
        Entity entity = rec.entity;
        if (entity.isRemoved() || entity.level() != this.level) {
            return Rec.INERT;
        }
        if (!Kinds.isPlain(entity.getClass())) {
            return Rec.ODD;
        }
        LivingEntity living = (LivingEntity) entity;
        if (!living.isAlive()) {
            return Rec.INERT;
        }
        AABB box = entity.getBoundingBox();
        double sizeX = box.maxX - box.minX;
        double sizeZ = box.maxZ - box.minZ;
        // written so that anything that isn't a number is odd too
        boolean small = sizeX <= MAX_WIDTH && sizeZ <= MAX_WIDTH && Math.abs(box.minX) < 1.0E8 && Math.abs(box.minZ) < 1.0E8
            && Double.isFinite(entity.getX()) && Double.isFinite(entity.getZ());
        if (!small || entity.isPassenger() || entity.isVehicle() || entity.noPhysics || living.isSleeping()
            || !this.isTicking(entity) || !this.nobodyInTeam && entity.getTeam() != null) {
            return Rec.ODD;
        }
        BlockState feet = rec.state.exact$feet();
        if (feet == null) {
            feet = rec.feet;
            if (feet == null) {
                feet = this.level.getBlockState(entity.blockPosition());
                rec.feet = feet;
                this.eager.add(rec);
            }
        }
        return feet.is(BlockTags.CLIMBABLE) || feet.getBlock() instanceof TrapDoorBlock ? Rec.ODD : Rec.REGULAR;
    }

    private boolean isTicking(Entity entity) {
        long chunk = ChunkPos.pack(entity.blockPosition());
        if (chunk != this.knownChunk) {
            this.knownTicking = this.level.isPositionEntityTicking(entity.blockPosition());
            this.knownChunk = chunk;
        }
        return this.knownTicking;
    }

    // ---- motions ----

    /** The server thread takes the mob over: all pushes so far are added, and the entity has the result. */
    void hold(Rec rec) {
        if (rec.held) {
            return;
        }
        long begin = Engine.STATS ? System.nanoTime() : 0L;
        rec.lock();
        int now = this.now;
        if (Engine.STATS) {
            Engine.count(rec, now);
        }
        this.scratch.advance(rec, now);
        this.store(rec);
        if (Engine.STATS) {
            Engine.holdNanos += System.nanoTime() - begin;
        }
        rec.held = true;
        this.held.add(rec);
    }

    /** The lock is held by the caller. */
    void store(Rec rec) {
        if (rec.asked) {
            rec.asked = false;
            if (rec.feet != null && rec.state.exact$feet() == null) {
                rec.state.exact$setFeet(rec.feet);
            }
        }
        if (rec.pushed) {
            rec.pushed = false;
            rec.state.exact$storeMotion(new Vec3(rec.mx, rec.my, rec.mz));
            rec.entity.needsSync = true;
        }
    }

    /** From now on the engine keeps their motions again. {@code pusher} has the event that is about to happen. */
    private void releaseHeld(Rec pusher) {
        int now = this.now;
        List<Rec> held = this.held;
        for (int i = 0; i < held.size(); i++) {
            Rec rec = held.get(i);
            Vec3 motion = rec.entity.getDeltaMovement();
            rec.mx = motion.x;
            rec.my = motion.y;
            rec.mz = motion.z;
            rec.epoch = now;
            if (rec == pusher) {
                rec.ownTime = now;
            }
            rec.held = false;
            rec.unlock();
        }
        held.clear();
    }

    // ---- movement ----

    /** {@code Entity.collide}. @return null if vanilla has to do it */
    Vec3 collide(Entity entity, Vec3 movement) {
        if (this.solidEntities || this.restart || !Kinds.movesPlainly(entity.getClass())) {
            return null;
        }
        return this.collisions.collide(entity, movement);
    }

    Collisions collisions() {
        return this.collisions;
    }

    // ---- events ----

    /** @return false if vanilla has to do it. Every motion it can touch is in the entities then. */
    boolean push(LivingEntity pusher) {
        Rec rec = ((EntityState) pusher).exact$rec();
        this.flush();
        if (this.restart) {
            return false;
        }
        AABB box = pusher.getBoundingBox();
        if (rec == null || rec.kind != Rec.REGULAR || this.touchesOdd(box) || this.events.isFull()) {
            this.restart |= this.events.isFull();
            this.holdNeighbours(box);
            return false;
        }
        int maxCramming = this.level.getGameRules().get(GameRules.MAX_ENTITY_CRAMMING);
        if (maxCramming > 0 && this.hasNeighbours(rec, maxCramming) && pusher.getRandom().nextInt(4) == 0
            && !Engine.cramming(this, pusher)) {
            return true;
        }
        this.hold(rec);
        int now = this.now;
        this.events.add(rec, now);
        this.eventRecs[now] = rec.id;
        Cell cell = rec.cell;
        if (cell.events.isFull()) {
            cell.events = cell.events.grown();
        }
        cell.events.add(rec, now);
        this.releaseHeld(rec);
        this.turn = rec.id;
        this.now = now + 1;
        return true;
    }

    private boolean touchesOdd(AABB box) {
        List<Rec> odd = this.odd;
        for (int i = 0, size = odd.size(); i < size; i++) {
            if (odd.get(i).entity.getBoundingBox().intersects(box)) {
                return true;
            }
        }
        return false;
    }

    /** For vanilla's code, which reads and writes the motion of everybody it finds. */
    void holdNeighbours(AABB box) {
        double time = this.now;
        for (int cx = cellOf(box.minX - this.widthX), lastX = cellOf(box.maxX); cx <= lastX; cx++) {
            for (int cz = cellOf(box.minZ - this.widthZ), lastZ = cellOf(box.maxZ); cz <= lastZ; cz++) {
                Cell cell = this.cell(cx, cz);
                if (cell != null) {
                    Rows rows = cell.mobs;
                    for (int i = 0, size = rows.size(); i < size; i++) {
                        if (rows.to[i] > time) {
                            this.hold(this.recs[rows.id[i]]);
                        }
                    }
                }
            }
        }
    }

    private boolean hasNeighbours(Rec rec, int wanted) {
        double time = this.now;
        int found = 0;
        for (int cx = this.firstCellX(rec), lastX = this.lastCellX(rec); cx <= lastX; cx++) {
            for (int cz = this.firstCellZ(rec), lastZ = this.lastCellZ(rec); cz <= lastZ; cz++) {
                Cell cell = this.cell(cx, cz);
                if (cell != null) {
                    Rows rows = cell.mobs;
                    for (int i = 0, size = rows.size(); i < size; i++) {
                        if (rows.to[i] > time && rows.id[i] != rec.id && rows.touches(i, rec) && ++found == wanted) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    // ---- the end ----

    /** Adds every push that is still missing, on all threads. */
    void finish(Workers workers) {
        this.releaseHeld(null);
        this.finishing = true;
        workers.wake();
        this.finishSome(this.scratch);
        while (this.finished.get() < this.recCount && this.failure == null) {
            Thread.onSpinWait();
        }
        workers.leave();
        this.detach();
        Throwable failure = this.failure;
        if (failure != null) {
            throw new IllegalStateException("Calculating the pushes of mobs failed", failure);
        }
    }

    void finishSome(Scratch scratch) {
        int count = this.recCount;
        int now = this.now;
        int first;
        while ((first = this.nextFinish.getAndAdd(16)) < count) {
            int last = Math.min(count, first + 16);
            for (int i = first; i < last; i++) {
                Rec rec = this.recs[i];
                if (rec.kind == Rec.REGULAR) {
                    rec.lock();
                    scratch.advance(rec, now);
                    this.store(rec);
                    rec.unlock();
                }
            }
            this.finished.addAndGet(last - first);
        }
    }

    private void detach() {
        for (int i = 0; i < this.recCount; i++) {
            this.recs[i].state.exact$setRec(null);
        }
    }
}
