package io.github.lukas0923xcv.mobcrowd;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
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

    /** True for classes that use the push code of LivingEntity and Entity unchanged. */
    private static final ClassValue<Boolean> PLAIN = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return LivingEntity.class.isAssignableFrom(type)
                && declaredIn(type, "push", Entity.class) == LivingEntity.class
                && declaredIn(type, "push", double.class, double.class, double.class) == Entity.class
                && declaredIn(type, "doPush", Entity.class) == LivingEntity.class
                && declaredIn(type, "isPushable") == LivingEntity.class
                && declaredIn(type, "setDeltaMovement", Vec3.class) == Entity.class
                && declaredIn(type, "getDeltaMovement") == Entity.class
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

    // A mob and its neighbours are in at most 2 x 2 chunks, unless one of them is very large.
    private final long[] chunks = new long[4];
    private final boolean[] known = new boolean[4];
    private final boolean[] ticking = new boolean[4];
    private boolean active;

    private boolean trusted;
    private Entity pusher;
    private boolean pusherKnown;
    private boolean pusherPushable;

    // The class seen last. Crowds are mostly one kind of mob, and this saves the ClassValue lookup.
    private Class<?> lastClass;
    private boolean lastPlain;
    private boolean lastPlainTarget;
    /** A block state seen in this scope that is neither climbable nor a trapdoor. */
    private BlockState notClimbable;

    public static PushScope get() {
        return CURRENT.get();
    }

    public void begin(Entity pusher) {
        this.forgetChunks();
        this.active = true;
        this.pusher = pusher;
        this.pusherKnown = false;
        this.trusted = false;
        this.notClimbable = null; // block tags can change with /reload
    }

    /** The same answers as {@code original}, but quicker for ordinary mobs while nobody is in a team. */
    public Predicate<Entity> fastFilter(Entity pusher, Predicate<Entity> original) {
        if (!this.active || this.pusher != pusher || !this.isPlainTarget(pusher)
            || !((TeamLookup) pusher.level().getScoreboard()).mobcrowd$nobodyInTeam()) {
            return original;
        }
        ServerLevel level = (ServerLevel) pusher.level();
        Predicate<Entity> fast = neighbour ->
            this.isPlainTarget(neighbour) ? this.isPushable(level, (LivingEntity) neighbour) : original.test(neighbour);
        return !MobCrowd.VERIFY ? fast : neighbour -> {
            boolean expected = original.test(neighbour);
            MobCrowd.verify(neighbour, fast.test(neighbour) == expected);
            return expected;
        };
    }

    /** {@code LivingEntity.isPushable} for PLAIN_TARGET classes. */
    private boolean isPushable(ServerLevel level, LivingEntity mob) {
        int chunkX = Mth.floor(mob.getX()) >> 4;
        int chunkZ = Mth.floor(mob.getZ()) >> 4;
        int slot = chunkX & 1 | (chunkZ & 1) << 1;
        long chunk = ChunkPos.pack(chunkX, chunkZ);
        boolean ticking = this.knowsChunk(slot, chunk)
            ? this.ticking[slot]
            : this.rememberChunk(slot, chunk, level.isPositionEntityTicking(mob.blockPosition()));
        if (!ticking || mob.isRemoved() || !((LivingState) mob).mobcrowd$hasHealth()) {
            return false;
        }
        BlockState state = mob.getInBlockState();
        if (state == this.notClimbable) {
            return true;
        }
        if (state.is(BlockTags.CLIMBABLE) || state.getBlock() instanceof TrapDoorBlock) {
            return !mob.onClimbable();
        }
        this.notClimbable = state;
        return true;
    }

    /**
     * {@code Entity.push(Entity)} for each neighbour in turn, with the same arithmetic in the same order.
     * The motion of the pusher is only stored once at the end, so that threads that push it at the same
     * time do not have to wait for its memory at every neighbour.
     *
     * @return the neighbours that are left for vanilla, from the first one with its own push code on
     */
    public Iterator<Entity> pushAll(List<Entity> neighbours) {
        LivingEntity pusher = (LivingEntity) this.pusher;
        if (pusher.isPassenger() || pusher.noPhysics) {
            return neighbours.iterator();
        }
        Vec3 before = pusher.getDeltaMovement();
        double motionX = before.x;
        double motionY = before.y;
        double motionZ = before.z;
        boolean pushed = false;
        boolean movable = !pusher.isVehicle() && this.isPusherPushable();
        int size = neighbours.size();
        int i = 0;
        for (; i < size; i++) {
            Entity neighbour = neighbours.get(i);
            if (!this.isPlain(neighbour) || neighbour.isPassenger()) {
                break;
            }
            boolean sleeping = ((LivingState) neighbour).mobcrowd$isSleeping();
            if (MobCrowd.VERIFY) {
                MobCrowd.verify(neighbour, sleeping == ((LivingEntity) neighbour).isSleeping());
            }
            if (sleeping || neighbour.noPhysics) {
                continue;
            }
            double xa = pusher.getX() - neighbour.getX();
            double za = pusher.getZ() - neighbour.getZ();
            double dd = Mth.absMax(xa, za);
            if (!(dd >= 0.01F)) {
                continue;
            }
            dd = Math.sqrt(dd);
            xa /= dd;
            za /= dd;
            double pow = 1.0 / dd;
            if (pow > 1.0) {
                pow = 1.0;
            }
            xa *= pow;
            za *= pow;
            xa *= 0.05F;
            za *= 0.05F;
            if (!Double.isFinite(xa) || !Double.isFinite(za)) {
                continue;
            }
            if (!neighbour.isVehicle()) {
                neighbour.push(-xa, 0.0, -za);
            }
            if (movable) {
                double x = motionX + xa;
                double y = motionY + 0.0;
                double z = motionZ + za;
                if (Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)) {
                    motionX = x;
                    motionY = y;
                    motionZ = z;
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
        return i == size ? Collections.emptyIterator() : neighbours.listIterator(i);
    }

    private boolean isPlain(Entity entity) {
        this.lookUp(entity.getClass());
        return this.lastPlain;
    }

    private boolean isPlainTarget(Entity entity) {
        this.lookUp(entity.getClass());
        return this.lastPlainTarget;
    }

    private void lookUp(Class<?> type) {
        if (type != this.lastClass) {
            this.lastClass = type;
            this.lastPlain = PLAIN.get(type);
            this.lastPlainTarget = PLAIN_TARGET.get(type);
        }
    }

    /** The neighbours are found, and every one of them just answered "pushable". */
    public void neighboursFound() {
        this.forgetChunks();
        this.trusted = this.active && PLAIN.get(this.pusher.getClass());
    }

    public void beforePush(Entity neighbour) {
        if (this.trusted && !PLAIN.get(neighbour.getClass())) {
            this.trusted = false;
        }
    }

    public void distrust() {
        this.trusted = false;
        this.forgetChunks();
    }

    public void end() {
        this.active = false;
        this.trusted = false;
        this.pusher = null;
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
