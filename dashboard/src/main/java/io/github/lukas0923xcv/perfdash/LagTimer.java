package io.github.lukas0923xcv.perfdash;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

/**
 * Measures for a few seconds how long each entity and block entity takes to tick, per chunk and type.
 *
 * Only one measurement runs at a time, and only while one runs do the mixins do more than read {@link #active()}.
 * Async ticks mobs on several threads, so each thread adds up its own numbers. They are put together at the end of a
 * server tick, when no mob is ticking. A mob's passengers count towards the mob they ride.
 */
public final class LagTimer {
    /** what: an EntityType, or the id of a block entity. */
    record Key(ServerLevel level, long chunk, Object what) {
    }

    static final class Cell {
        long nanos;
        long ticks;
        /** Where the slowest one was. */
        BlockPos at = BlockPos.ZERO;
        private long slowest = -1;

        private void add(long n, long t, long slow, BlockPos pos) {
            nanos += n;
            ticks += t;
            if (slow > slowest) {
                slowest = slow;
                at = pos.immutable();
            }
        }
    }

    /** ticks: number of server ticks measured. mspt: average time of one of them. */
    record Result(Map<Key, Cell> cells, int ticks, double mspt, long endMillis) {
    }

    private static final class PerThread {
        final Map<Key, Cell> cells = new HashMap<>();
        long start = -1;
    }

    private static volatile LagTimer active;
    /** Waits for the end of the current tick, so that only whole ticks are measured. */
    private static LagTimer next;

    private final Queue<PerThread> threads = new ConcurrentLinkedQueue<>();
    private final ThreadLocal<PerThread> own = ThreadLocal.withInitial(() -> {
        PerThread t = new PerThread();
        threads.add(t);
        return t;
    });
    private final int seconds;
    private long endNanos;
    private final Consumer<Result> whenDone;
    private int ticks;
    private long tickNanos;

    private LagTimer(int seconds, Consumer<Result> whenDone) {
        this.seconds = seconds;
        this.whenDone = whenDone;
    }

    /** The running measurement, null most of the time. */
    public static LagTimer active() {
        return active;
    }

    /** Server thread. False if a measurement is running already. */
    static boolean start(int seconds, Consumer<Result> whenDone) {
        if (isRunning()) return false;
        next = new LagTimer(seconds, whenDone);
        return true;
    }

    /** Server thread. */
    static boolean isRunning() {
        return active != null || next != null;
    }

    static void cancel() {
        next = null;
        active = null;
    }

    public void entityStarts() {
        own.get().start = System.nanoTime();
    }

    public void entityEnds(ServerLevel level, Entity entity) {
        long now = System.nanoTime();
        PerThread t = own.get();
        if (t.start < 0) return;
        add(t, level, entity.getType(), entity.blockPosition(), now - t.start);
        t.start = -1;
    }

    public void add(ServerLevel level, Object what, BlockPos pos, long nanos) {
        add(own.get(), level, what, pos, nanos);
    }

    private static void add(PerThread t, ServerLevel level, Object what, BlockPos pos, long nanos) {
        t.cells.computeIfAbsent(new Key(level, chunk(pos), what), k -> new Cell()).add(nanos, 1, nanos, pos);
    }

    static long chunk(BlockPos pos) {
        return (long) SectionPos.blockToSectionCoord(pos.getX()) << 32 | SectionPos.blockToSectionCoord(pos.getZ()) & 0xFFFFFFFFL;
    }

    /** End of a server tick, on the server thread. nanos: time of the last finished tick. */
    static void onTick(long nanos) {
        LagTimer timer = active;
        if (timer == null) {
            if (next == null) return;
            next.endNanos = System.nanoTime() + next.seconds * 1_000_000_000L;
            active = next;
            next = null;
            return;
        }
        timer.ticks++;
        timer.tickNanos += nanos;
        if (System.nanoTime() - timer.endNanos < 0) return;
        active = null;
        Map<Key, Cell> all = new HashMap<>();
        for (PerThread t : timer.threads) {
            t.cells.forEach((key, cell) ->
                    all.computeIfAbsent(key, k -> new Cell()).add(cell.nanos, cell.ticks, cell.slowest, cell.at));
        }
        timer.whenDone.accept(new Result(all, timer.ticks, timer.tickNanos / 1e6 / timer.ticks, System.currentTimeMillis()));
    }

    /** Short name without "minecraft:", such as "zombified piglin". */
    static String name(Object what) {
        String id = what instanceof EntityType<?> type ? EntityType.getKey(type).toString() : what.toString();
        return id.substring(id.indexOf(':') + 1).replace('_', ' ');
    }
}
