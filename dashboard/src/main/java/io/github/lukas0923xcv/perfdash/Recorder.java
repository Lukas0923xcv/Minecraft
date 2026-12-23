package io.github.lukas0923xcv.perfdash;

import io.github.lukas0923xcv.perfdash.mixin.MinecraftServerAccessor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Collects the samples for {@link History}. The server thread only adds up tick times and counts the mobs every
 * {@link History#SAMPLE_SECONDS}; everything else, including the file, happens on the sampler thread.
 */
final class Recorder {
    /** Loaded mobs, all loaded entities and loaded chunks, in all dimensions. */
    record Counts(int mobs, int entities, int chunks) {
    }

    private final MinecraftServer server;
    private final History history;
    private final HistoryFile file;

    // written by the server thread
    private volatile long tickNanos;
    private volatile long ticks;
    private volatile Counts counts = new Counts(0, 0, 0);
    private long nextCount;
    private final AtomicLong slowestTick = new AtomicLong();

    // sampler thread only: the sample being collected
    private long sampleId = -1;
    private long previousWall;
    private long previousTicks;
    private long previousTickNanos;
    private boolean previousPaused;
    private double runningSeconds;
    private long sampleTicks;
    private long sampleTickNanos;
    private long sampleSlowest;
    private double cpuSum;
    private double hostSum;
    private double heapSum;
    private int points;
    private int players;
    private boolean test;

    Recorder(MinecraftServer server, History history, HistoryFile file) {
        this.server = server;
        this.history = history;
        this.file = file;
    }

    /** End of every server tick. The time of a tick is known only after this event, so this adds the one before. */
    void onTick() {
        long nanos = server.getTickTimesNanos()[(server.getTickCount() + 99) % 100];
        tickNanos += nanos; // single writer
        ticks++;
        if (nanos > slowestTick.get()) slowestTick.accumulateAndGet(nanos, Math::max);

        long now = System.nanoTime();
        if (now - nextCount >= 0) {
            nextCount = now + History.SAMPLE_SECONDS * 1_000_000_000L;
            counts = count(server);
        }
    }

    static Counts count(MinecraftServer server) {
        int mobs = 0;
        int entities = 0;
        int chunks = 0;
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                entities++;
                if (entity instanceof Mob) mobs++;
            }
            chunks += level.getChunkSource().getLoadedChunksCount();
        }
        return new Counts(mobs, entities, chunks);
    }

    /** Sampler thread, before the first {@link #onSample}: brings back the graphs from before the restart. */
    void load() {
        history.addAll(file.read(System.currentTimeMillis() / 1000));
    }

    /** Sampler thread, about once a second. */
    void onSample(Sampler.Snapshot s) {
        long wall = System.nanoTime();
        long id = System.currentTimeMillis() / 1000 / History.SAMPLE_SECONDS;
        if (sampleId < 0) {
            start(id);
        } else if (id != sampleId) {
            finish();
            start(id);
        }

        long nowTicks = ticks;
        long slowest = slowestTick.getAndSet(0);
        long nowTickNanos = tickNanos;
        boolean paused = isPaused();
        // The seconds in which a pause begins or ends are left out, or they would look like low TPS.
        if (previousWall != 0 && !paused && !previousPaused) {
            runningSeconds += (wall - previousWall) / 1e9;
            sampleTicks += nowTicks - previousTicks;
            sampleTickNanos += nowTickNanos - previousTickNanos;
            sampleSlowest = Math.max(sampleSlowest, slowest);
        }
        previousWall = wall;
        previousTicks = nowTicks;
        previousTickNanos = nowTickNanos;
        previousPaused = paused;

        Runtime runtime = Runtime.getRuntime();
        cpuSum += s.processPct();
        hostSum += s.systemPct();
        heapSum += runtime.totalMemory() - runtime.freeMemory();
        points++;
        players = Math.max(players, server.getPlayerCount());
        test |= PerfDash.testRunning();
    }

    private boolean isPaused() {
        int seconds = server instanceof DedicatedServer dedicated ? dedicated.pauseWhenEmptySeconds() : 0;
        return seconds > 0 && ((MinecraftServerAccessor) server).perfdash$emptyTicks() >= seconds * 20;
    }

    private void start(long id) {
        sampleId = id;
        runningSeconds = 0;
        sampleTicks = 0;
        sampleTickNanos = 0;
        sampleSlowest = 0;
        cpuSum = 0;
        hostSum = 0;
        heapSum = 0;
        points = 0;
        players = 0;
        test = false;
    }

    private void finish() {
        boolean known = runningSeconds > 0;
        // Started just before the sample ended: there is nothing to tell yet, and an empty TPS would look like a pause.
        if (!known && !previousPaused) return;
        double tps = known ? Math.min(server.tickRateManager().tickrate(), sampleTicks / runningSeconds) : Double.NaN;
        boolean ticked = known && sampleTicks > 0;
        Counts c = counts;
        History.Sample sample = new History.Sample(sampleId * History.SAMPLE_SECONDS, tps,
                ticked ? sampleTickNanos / 1e6 / sampleTicks : Double.NaN, ticked ? sampleSlowest / 1e6 : Double.NaN,
                cpuSum / points, hostSum / points, heapSum / points / (1 << 20),
                Runtime.getRuntime().maxMemory() / (double) (1 << 20), c.mobs(), c.entities(), c.chunks(), players, test);
        history.add(sample);
        file.append(sample);
    }
}
