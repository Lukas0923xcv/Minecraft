package io.github.lukas0923xcv.mobcrowd;

import com.google.common.base.Predicates;
import io.github.lukas0923xcv.mobcrowd.mixin.PersistentEntitySectionManagerAccessor;
import io.github.lukas0923xcv.mobcrowd.mixin.ServerLevelAccessor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Continuation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Remembers answers that cannot change while one mob pushes its neighbours. Vanilla asks
 * "is it pushable?" three times per neighbour, and each time looks up whether the chunk ticks.
 *
 * <p>One scope covers one call of {@code LivingEntity.pushEntities} on one thread. If anything runs
 * in between that is more than a plain push (cramming damage, a slime that hurts a player, a mob class
 * with its own push code), the scope stops trusting its answers and vanilla asks again.
 */
public final class PushScope {
    private static final ThreadLocal<PushScope> CURRENT = ThreadLocal.withInitial(PushScope::new);

    /** Mobs that switch their physics on and off. The flags of {@link Body} would not notice that. */
    private static final List<Class<?>> NO_PHYSICS = List.of(Vex.class, ArmorStand.class, Player.class, EnderDragon.class);

    /** True for classes that use the push code of LivingEntity and Entity unchanged. */
    private static final ClassValue<Boolean> PLAIN = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return LivingEntity.class.isAssignableFrom(type)
                && (declaredIn(type, "push", Entity.class) == LivingEntity.class
                    // Slimes and magma cubes: the same, and then they hurt an iron golem. Golems have their own
                    // doPush, so they never use the shortcuts.
                    || declaredIn(type, "push", Entity.class) == AbstractCubeMob.class)
                && declaredIn(type, "push", double.class, double.class, double.class) == Entity.class
                && declaredIn(type, "doPush", Entity.class) == LivingEntity.class
                && declaredIn(type, "isPushable") == LivingEntity.class
                && declaredIn(type, "setDeltaMovement", Vec3.class) == Entity.class
                && declaredIn(type, "getDeltaMovement") == Entity.class
                && !NO_PHYSICS.stream().anyMatch(c -> c.isAssignableFrom(type))
                && declaredIn(type, "isVehicle") == Entity.class
                && declaredIn(type, "isSleeping") == LivingEntity.class;
        }
    };

    /** True for classes whose answer to "is it pushable by a mob without a team?" is known too. */
    private static final ClassValue<Boolean> PLAIN_TARGET = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return PLAIN.get(type)
                && declaredIn(type, "isAlwaysTicking") == Entity.class
                && declaredIn(type, "isAlive") == LivingEntity.class
                && declaredIn(type, "getHealth") == LivingEntity.class
                && declaredIn(type, "isSpectator") == Entity.class
                && declaredIn(type, "onClimbable") == LivingEntity.class
                && declaredIn(type, "getTeam") == Entity.class;
        }
    };

    /** True for boats that use the push code of AbstractBoat and Entity unchanged. */
    private static final ClassValue<Boolean> BOAT = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return AbstractBoat.class.isAssignableFrom(type)
                && declaredIn(type, "push", Entity.class) == AbstractBoat.class
                && declaredIn(type, "push", double.class, double.class, double.class) == Entity.class
                && declaredIn(type, "isPushable") == AbstractBoat.class
                && declaredIn(type, "setDeltaMovement", Vec3.class) == Entity.class
                && declaredIn(type, "getDeltaMovement") == Entity.class
                && declaredIn(type, "isVehicle") == Entity.class
                && declaredIn(type, "isSpectator") == Entity.class
                && declaredIn(type, "getTeam") == Entity.class;
        }
    };

    /** True for items, orbs, projectiles and everything else that keeps {@code isPushable} of Entity. */
    private static final ClassValue<Boolean> NEVER_PUSHABLE = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return declaredIn(type, "isPushable") == Entity.class;
        }
    };

    // A mob and its neighbours are in at most 2 x 2 chunks, unless one of them is very large.
    private final long[] chunks = new long[4];
    private final boolean[] known = new boolean[4];
    private final boolean[] ticking = new boolean[4];
    private boolean active;

    private boolean trusted;
    private Entity pusher;
    private boolean pusherKnown;
    private boolean pusherPushable;

    final Hits hits = new Hits();
    private Neighbours neighbours;

    /** What {@link #accepts} asks, unless the flags of {@link Body} already have the answer. */
    private Predicate<Entity> filter;
    private boolean quick;
    private ServerLevel level;
    /** The last trapdoor of this search, and whether there is a ladder below it. */
    private BlockPos trapdoor;
    private boolean aboveLadder;
    /** A chunk that is known to tick. Crowds are mostly inside one, which makes this the only question. */
    double tickingMinX;
    double tickingMaxX;
    double tickingMinZ;
    double tickingMaxZ;

    private double[] pushX = new double[64];
    private double[] pushZ = new double[64];
    private double[] distance = new double[64];

    public static PushScope get() {
        return CURRENT.get();
    }

    public void begin(Entity pusher) {
        this.release();
        this.forgetChunks();
        this.active = true;
        this.pusher = pusher;
        this.pusherKnown = false;
        this.trusted = false;
    }

    /**
     * Starts a search. The answers are the same as those of {@code filter}, but quicker for ordinary mobs
     * while nobody is in a team.
     */
    public void search(Entity pusher, Predicate<Entity> filter) {
        this.release();
        this.filter = filter;
        this.quick = this.active && this.pusher == pusher && (isPlainTarget(pusher.getClass()) || isBoat(pusher.getClass()))
            && ((TeamLookup) pusher.level().getScoreboard()).mobcrowd$nobodyInTeam();
        this.level = this.quick ? (ServerLevel) pusher.level() : null;
        this.trapdoor = null;
        this.hits.withHeights = pusher instanceof AbstractBoat;
    }

    /**
     * All entities that touch the box and that {@code filter} accepts, in vanilla's order. The ender dragon and
     * its parts are left out, as Lithium does: they have no physics, so a push does nothing to them.
     */
    public List<Entity> findPushable(ServerLevelAccessor level, Entity pusher, AABB box, Predicate<Entity> filter) {
        this.search(pusher, filter);
        if (filter != Predicates.<Entity>alwaysFalse()) {
            @SuppressWarnings("unchecked")
            EntitySectionStorage<Entity> sections =
                ((PersistentEntitySectionManagerAccessor<Entity>) level.mobcrowd$entityManager()).mobcrowd$sectionStorage();
            sections.forEachAccessibleNonEmptySection(box, section -> {
                ((IndexedSection) section).mobcrowd$collect(pusher, box, this);
                return Continuation.CONTINUE;
            });
        }
        return this.finish();
    }

    /** The same as if {@link CrowdIndex} had found the entity. */
    public void offer(Entity entity) {
        Body body = Body.of(entity);
        int flags = body.readFlags();
        if (this.accepts(body, flags, entity.getX(), entity.getZ())) {
            this.hits.addAccepted(body, flags, entity.getX(), entity.getZ(), entity.getBoundingBox().minY);
        }
    }

    /** Whether every mob with the flag {@link Body#TARGET} in the known ticking chunk is accepted. */
    boolean isQuick() {
        return this.quick && !MobCrowd.VERIFY;
    }

    /**
     * Whether vanilla's search would return this neighbour, given that the boxes touch.
     *
     * @param x its position, like the flags as they were when the boxes were compared
     */
    boolean accepts(Body body, int flags, double x, double z) {
        Entity neighbour = body.entity;
        if ((flags & Body.NEVER) != 0) {
            if (MobCrowd.VERIFY) {
                MobCrowd.verify(neighbour, neighbour.isSpectator() || !this.filter.test(neighbour));
            }
            return false;
        }
        if (this.quick && ((flags & Body.TARGET) != 0 || (flags & Body.IN_TRAPDOOR) != 0 && !this.isAboveLadder(neighbour))) {
            boolean accepted = this.isTicking(neighbour, x, z);
            if (MobCrowd.VERIFY) {
                MobCrowd.verify(neighbour, accepted == (!neighbour.isSpectator() && this.filter.test(neighbour)));
            }
            return accepted;
        }
        if (this.quick && (flags & Body.BOAT) != 0) {
            if (MobCrowd.VERIFY) {
                MobCrowd.verify(neighbour, !neighbour.isSpectator() && this.filter.test(neighbour));
            }
            return true;
        }
        return !neighbour.isSpectator() && !(neighbour instanceof EnderDragon) && this.filter.test(neighbour);
    }

    /** A crowd that is squeezed together mostly stands in the same block. */
    private boolean isAboveLadder(Entity neighbour) {
        BlockPos pos = neighbour.blockPosition();
        if (!pos.equals(this.trapdoor)) {
            this.trapdoor = pos;
            this.aboveLadder = this.level.getBlockState(pos.below()).is(Blocks.LADDER);
        }
        return this.aboveLadder;
    }

    public int found() {
        return this.hits.accepted;
    }

    /** For the check: the neighbours found since {@code from}. */
    public List<Entity> foundSince(int from) {
        return List.copyOf(new Neighbours(this.hits).subList(from, this.hits.accepted));
    }

    /** Takes back what a second, checking search added. */
    public void forgetSince(int from) {
        this.hits.accepted = from;
    }

    /** The search is over, and every neighbour just answered "pushable". */
    public List<Entity> finish() {
        this.forgetChunks();
        this.filter = null;
        this.level = null;
        this.trusted = this.active && PLAIN.get(this.pusher.getClass());
        this.neighbours = new Neighbours(this.hits);
        List<Entity> found = this.neighbours;
        if (!this.active) {
            this.release();
        }
        return found;
    }

    /** Lets the last list go its own way before the memory behind it is used again. */
    private void release() {
        if (this.neighbours != null) {
            this.neighbours.detach();
            this.neighbours = null;
        }
        this.hits.clear();
    }

    boolean isTicking(Entity neighbour, double x, double z) {
        int chunkX = Mth.floor(x) >> 4;
        int chunkZ = Mth.floor(z) >> 4;
        int slot = chunkX & 1 | (chunkZ & 1) << 1;
        long chunk = ChunkPos.pack(chunkX, chunkZ);
        boolean ticking = this.knowsChunk(slot, chunk)
            ? this.ticking[slot]
            : this.rememberChunk(slot, chunk, this.level.isPositionEntityTicking(neighbour.blockPosition()));
        if (ticking) {
            this.tickingMinX = chunkX * 16.0;
            this.tickingMaxX = this.tickingMinX + 16.0;
            this.tickingMinZ = chunkZ * 16.0;
            this.tickingMaxZ = this.tickingMinZ + 16.0;
        }
        return ticking;
    }

    /**
     * {@code Entity.push(Entity)} for each neighbour in turn, with the same arithmetic in the same order.
     * The motion of the pusher is only stored once at the end, so that threads that push it at the same
     * time do not have to wait for its memory at every neighbour.
     *
     * @return the neighbours that are left for vanilla, from the first one with its own push code on
     */
    public Iterator<Entity> pushAll(List<Entity> neighbours) {
        Entity pusher = this.pusher;
        if (neighbours != this.neighbours || this.neighbours.isDetached() || pusher.noPhysics) {
            return neighbours.iterator();
        }
        Hits hits = this.hits;
        int size = hits.accepted;
        int plain = (hits.commonFlags & Body.PLAIN) != 0 ? size : 0;
        while (plain < size && (hits.tags[hits.sequence[plain]] & Body.PLAIN) != 0) {
            plain++;
        }
        if (MobCrowd.VERIFY) {
            this.verifyPlain(plain);
        }
        this.calculatePushes(pusher.getX(), pusher.getZ());
        this.leaveOutFellowRiders();
        double height = pusher.getBoundingBox().minY;
        double[] heights = hits.heights;
        Vec3 before = pusher.getDeltaMovement();
        double motionX = before.x;
        double motionY = before.y;
        double motionZ = before.z;
        boolean pushed = false;
        boolean movable = !pusher.isVehicle() && this.isPusherPushable();
        // local copies, because the compiler reads fields again after every push
        double[] pushX = this.pushX;
        double[] pushZ = this.pushZ;
        double[] distance = this.distance;
        int[] sequence = hits.sequence;
        int[] tags = hits.tags;
        Body[] bodies = hits.bodies;
        for (int i = 0; i < plain; i++) {
            int hit = sequence[i];
            double xa = pushX[hit];
            double za = pushZ[hit];
            if (!(distance[hit] >= 0.01F) || !Double.isFinite(xa) || !Double.isFinite(za)
                || (tags[hit] & Body.BOAT) != 0 && !(height <= heights[hit])) {
                continue;
            }
            if ((tags[hit] & Body.UNRIDDEN) != 0) {
                bodies[hit].push(-xa, -za);
            }
            if (movable) {
                double sumX = motionX + xa;
                double sumY = motionY + 0.0;
                double sumZ = motionZ + za;
                if (Double.isFinite(sumX) && Double.isFinite(sumY) && Double.isFinite(sumZ)) {
                    motionX = sumX;
                    motionY = sumY;
                    motionZ = sumZ;
                }
                pushed = true;
            }
        }
        if (pushed) {
            Vec3 now = pusher.getDeltaMovement();
            pusher.setDeltaMovement(now == before
                ? new Vec3(motionX, motionY, motionZ)
                // Async: another thread pushed this mob meanwhile, so keep both
                : now.add(motionX - before.x, motionY - before.y, motionZ - before.z));
            pusher.needsSync = true;
        }
        return plain == size ? Collections.emptyIterator() : neighbours.listIterator(plain);
    }

    /**
     * {@code AbstractBoat.push(Entity)} for each neighbour of a boat in turn.
     *
     * @param boards whether the boat takes the next mob that isn't riding as a passenger, instead of pushing it
     * @return the neighbours that are left for vanilla, from the first one on that may get in or has its own
     *     push code
     */
    public List<Entity> pushAllByBoat(boolean boards) {
        Entity boat = this.pusher;
        Hits hits = this.hits;
        int size = hits.accepted;
        if (!isBoat(boat.getClass()) || boat.isPassenger() || boat.noPhysics) {
            return this.copyFrom(0);
        }
        int[] sequence = hits.sequence;
        int[] tags = hits.tags;
        Body[] bodies = hits.bodies;
        int plain = 0;
        while (plain < size) {
            int tag = tags[sequence[plain]];
            if ((tag & Body.PLAIN) == 0
                || boards && (tag & Body.BOAT) == 0 && !bodies[sequence[plain]].entity.isPassenger()) {
                break;
            }
            plain++;
        }
        if (MobCrowd.VERIFY) {
            this.verifyPlain(plain);
        }
        // Here the pusher is subtracted from the neighbour. The other way round, a difference of zero would
        // get the wrong sign in the end.
        double[] xs = hits.xs;
        double[] zs = hits.zs;
        int count = hits.count();
        for (int i = 0; i < count; i++) {
            xs[i] = -xs[i];
            zs[i] = -zs[i];
        }
        this.calculatePushes(-boat.getX(), -boat.getZ());
        this.leaveOutFellowRiders();
        double bottom = boat.getBoundingBox().minY;
        double top = boat.getBoundingBox().maxY;
        boolean movable = !boat.isVehicle() && this.isPusherPushable();
        Body self = Body.of(boat);
        double[] heights = hits.heights;
        for (int i = 0; i < plain; i++) {
            int hit = sequence[i];
            double height = heights[hit];
            double xa = this.pushX[hit];
            double za = this.pushZ[hit];
            if (!((tags[hit] & Body.BOAT) != 0 ? height < top : height <= bottom) || !(this.distance[hit] >= 0.01F)
                || !Double.isFinite(xa) || !Double.isFinite(za)) {
                continue;
            }
            if (movable) {
                self.push(-xa, -za);
            }
            if ((tags[hit] & Body.UNRIDDEN) != 0) {
                bodies[hit].push(xa, za);
            }
        }
        return this.copyFrom(plain);
    }

    private List<Entity> copyFrom(int first) {
        return first == this.hits.accepted ? List.of() : List.copyOf(this.neighbours.subList(first, this.hits.accepted));
    }

    /** Two entities with the same root vehicle don't push each other. */
    private void leaveOutFellowRiders() {
        if (this.pusher.isPassenger() || this.pusher.isVehicle()) {
            this.leaveOut(this.pusher.getRootVehicle());
        }
    }

    private void leaveOut(Entity entity) {
        Body body = ((IndexedEntity) entity).mobcrowd$body();
        Body[] bodies = this.hits.bodies;
        int count = this.hits.count();
        for (int i = 0; body != null && i < count; i++) {
            if (bodies[i] == body) {
                this.distance[i] = 0.0;
            }
        }
        for (Entity passenger : entity.getPassengers()) {
            this.leaveOut(passenger);
        }
    }

    /**
     * The arithmetic of {@code Entity.push(Entity)} for every hit, in the order they were found. The loop
     * has no branches, so that the compiler can do four neighbours at once; the results are the same as one
     * by one.
     */
    private void calculatePushes(double x, double z) {
        int count = this.hits.count();
        if (count > this.distance.length) {
            int length = Math.max(count, this.distance.length * 2);
            this.pushX = new double[length];
            this.pushZ = new double[length];
            this.distance = new double[length];
        }
        double[] pushX = this.pushX;
        double[] pushZ = this.pushZ;
        double[] distance = this.distance;
        double[] xs = this.hits.xs;
        double[] zs = this.hits.zs;
        for (int i = 0; i < count; i++) {
            double xa = x - xs[i];
            double za = z - zs[i];
            double dd = Math.max(Math.abs(xa), Math.abs(za));
            distance[i] = dd;
            dd = Math.sqrt(dd);
            xa /= dd;
            za /= dd;
            double pow = Math.min(1.0 / dd, 1.0);
            xa *= pow;
            za *= pow;
            pushX[i] = xa * 0.05F;
            pushZ[i] = za * 0.05F;
        }
    }

    private void verifyPlain(int count) {
        for (int i = 0; i < count; i++) {
            int hit = this.hits.sequence[i];
            Entity neighbour = this.hits.bodies[hit].entity;
            MobCrowd.verify(neighbour, this.hits.xs[hit] == neighbour.getX() && this.hits.zs[hit] == neighbour.getZ()
                && !(neighbour instanceof LivingEntity living && living.isSleeping()) && !neighbour.noPhysics
                && ((this.hits.tags[hit] & Body.BOAT) != 0) == neighbour instanceof AbstractBoat
                && (!this.hits.withHeights && !(neighbour instanceof AbstractBoat)
                    || this.hits.heights[hit] == neighbour.getBoundingBox().minY)
                && neighbour.isVehicle() == ((this.hits.tags[hit] & Body.UNRIDDEN) == 0));
        }
    }

    static boolean isPlain(Class<?> type) {
        return PLAIN.get(type);
    }

    static boolean isBoat(Class<?> type) {
        return BOAT.get(type);
    }

    static boolean isNeverPushable(Class<?> type) {
        return NEVER_PUSHABLE.get(type);
    }

    static boolean isPlainTarget(Class<?> type) {
        return PLAIN_TARGET.get(type);
    }

    public void beforePush(Entity neighbour) {
        if (this.trusted && !PLAIN.get(neighbour.getClass())) {
            this.trusted = false;
        }
    }

    public void distrust() {
        if (this.neighbours != null) {
            this.neighbours.detach();
        }
        this.trusted = false;
        this.forgetChunks();
    }

    public void end() {
        this.active = false;
        this.trusted = false;
        this.pusher = null;
        this.neighbours = null;
        this.hits.clear();
    }

    /** Whether {@code pusher} is the mob of this scope and all answers are still valid. */
    public boolean covers(Entity pusher) {
        return this.trusted && this.pusher == pusher;
    }

    public boolean isPusherPushable() {
        if (!this.pusherKnown) {
            this.pusherPushable = this.pusher.isPushable();
            this.pusherKnown = true;
        }
        return this.pusherPushable;
    }

    public boolean isActive() {
        return this.active;
    }

    public static int slot(BlockPos pos) {
        return pos.getX() >> 4 & 1 | (pos.getZ() >> 4 & 1) << 1;
    }

    public static long chunk(BlockPos pos) {
        return ChunkPos.pack(pos);
    }

    public boolean knowsChunk(int slot, long chunk) {
        return this.known[slot] && this.chunks[slot] == chunk;
    }

    public boolean isChunkTicking(int slot) {
        return this.ticking[slot];
    }

    public boolean rememberChunk(int slot, long chunk, boolean value) {
        this.chunks[slot] = chunk;
        this.ticking[slot] = value;
        this.known[slot] = true;
        return value;
    }

    private void forgetChunks() {
        this.tickingMinX = Double.POSITIVE_INFINITY;
        for (int i = 0; i < this.known.length; i++) {
            this.known[i] = false;
        }
    }

    private static Class<?> declaredIn(Class<?> type, String name, Class<?>... parameters) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(name) && Arrays.equals(m.getParameterTypes(), parameters)) {
                    return c;
                }
            }
        }
        return null;
    }
}
