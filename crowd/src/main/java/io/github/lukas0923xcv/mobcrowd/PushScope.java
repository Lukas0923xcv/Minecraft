package io.github.lukas0923xcv.mobcrowd;

import java.lang.reflect.Method;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;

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
                && declaredIn(type, "isPushable") == LivingEntity.class;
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

    public static PushScope get() {
        return CURRENT.get();
    }

    public void begin(Entity pusher) {
        this.forgetChunks();
        this.active = true;
        this.pusher = pusher;
        this.pusherKnown = false;
        this.trusted = false;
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
