package io.github.lukas0923xcv.perfdash;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import io.github.lukas0923xcv.perfdash.mixin.MinecraftServerAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * The search that /mobtest and every /loadtest share: how much of something can the server
 * take before TPS falls to a target?
 *
 * It adds load in steps, measures each step and narrows the limit down between the last count
 * that held the target and the first that did not. That is only an upper bound, because some
 * loads get slower after a while. So the second part builds the count again and holds it for
 * HOLD_WINDOWS; if it fails, a smaller one follows.
 *
 * The cost of a crowd grows with the square of the count, in bad cases with its cube. A step
 * therefore grows the count by at most the square root of the room left and never more than
 * MAX_GROWTH: even a cubic cost then stays within MAX_GROWTH times the target. Steps far under or
 * far over the target are cut short. The second part never is, unless it fails, so its results
 * stay comparable between versions.
 *
 * Only one test runs at a time. Subclasses say what the load is and how to add and remove it.
 */
abstract class LoadTest {
    static final int HOLD_WINDOWS = 18; // of MEASURE_TICKS each: 90 s at 20 TPS
    static final int MEASURE_TICKS = 100;
    static final int MIN_Y = 150; // above terrain and the Nether roof
    private static final int SETTLE_TICKS = 60;
    private static final int QUICK_SETTLE_TICKS = 20;  // while far under the target
    private static final int QUICK_MEASURE_TICKS = 40;
    private static final double QUICK_SHARE = 1.0 / 3; // of the target tick time
    private static final double MAX_GROWTH = 3;
    private static final int GUARD_TICKS = 10;
    private static final double GUARD_FACTOR = 3;
    private static final int PREPARE_TICKS = 2400;
    private static final long MAX_BACKLOG_NANOS = 20_000_000_000L;

    private enum Phase { PREPARE, FILL, SETTLE, MEASURE, HOLD }

    record Sample(int count, double mspt, double tps) {
    }

    private static volatile LoadTest current; // PerfDash.testRunning() is also called from the sampler thread
    private static long tickStart;

    static LoadTest current() {
        return current;
    }

    /** One set of listeners for all tests. */
    static void registerEvents() {
        ServerTickEvents.START_SERVER_TICK.register(server -> {
            tickStart = System.nanoTime();
            if (current != null) current.guarded(current::beforeTick);
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long nanos = System.nanoTime() - tickStart;
            if (current != null) current.guarded(() -> current.tick(nanos));
            if (current != null) dropBacklog(server);
        });
        ServerLifecycleEvents.SERVER_STARTED.register(TestSite::clearAfterCrash);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (current != null) current.end("Server is stopping.");
        });
        // Runs before the player is saved, so nobody logs back in at cage height. Not the
        // networking DISCONNECT event: that one can fire on a Netty thread.
        ServerPlayerEvents.LEAVE.register(player -> {
            if (current != null && player.getUUID().equals(current.playerId)) {
                current.end("Player left.");
            }
        });
        // Entities saved by a crash in the middle of a test must not come back with the world.
        ServerEntityEvents.ALLOW_LOAD.register((entity, level, reason, fromDisk) -> {
            LoadTest test = current;
            if (test == null) return !isTagged(entity);
            return fromDisk || level != test.level || test.entityAdded(entity, reason);
        });
    }

    /**
     * The watchdog kills the server when it is 60 seconds behind its schedule, even if every single
     * tick is short. Minecraft itself forgets the missed ticks only every 300 ticks, which is too
     * late when a test with a low target keeps ticks above 250 ms.
     */
    private static void dropBacklog(MinecraftServer server) {
        long now = Util.getNanos();
        if (now - server.getNextTickTime() > MAX_BACKLOG_NANOS) ((MinecraftServerAccessor) server).perfdash$setNextTickTimeNanos(now);
    }

    private static boolean isTagged(Entity entity) {
        return entity.entityTags().contains(MobTest.TAG) || entity.entityTags().contains(AreaTest.TAG);
    }

    /** What stops any test from starting here, or null. */
    static String startProblem(MinecraftServer server) {
        if (current != null) {
            return "A " + current.title() + " is already running. Stop it with: " + current.command() + " stop";
        }
        if (!server.tickRateManager().runsNormally() || server.tickRateManager().tickrate() != 20) {
            return "The tick rate was changed. Run first: tick unfreeze, tick rate 20";
        }
        return null;
    }

    static int start(CommandSourceStack source, LoadTest test) {
        current = test;
        test.guarded(() -> {
            if (test.ready()) test.begin();
            else test.enter(Phase.PREPARE);
        });
        return current == test ? 1 : 0;
    }

    final MinecraftServer server;
    final ServerLevel level;
    final UUID playerId; // who started it, null for the console
    final int targetTps;
    final int max;
    final RandomSource random = RandomSource.create();
    private final double targetMspt;
    private final long[] recent = new long[GUARD_TICKS];

    private Phase phase = Phase.SETTLE;
    private int goal;       // wanted in this step; 0 = the idle measurement
    private int phaseTicks;
    private long measuredNanos;
    private long measureStart;
    private Sample good;    // highest count that held the target
    private Sample bad;     // lowest count that did not
    private Sample spreadGood; // result of the search, before the long hold
    private boolean holding;
    private int windows;    // measured in this hold
    private int slowWindows; // below the target in a row
    private Sample slowest; // slowest window of this hold

    LoadTest(MinecraftServer server, ServerLevel level, ServerPlayer player, int targetTps, int max) {
        this.server = server;
        this.level = level;
        this.playerId = player == null ? null : player.getUUID();
        this.targetTps = targetTps;
        this.targetMspt = 1000.0 / targetTps;
        this.max = max / step() * step();
    }

    // ---- what a test has to provide

    /** Lower case, for messages: "mob test". */
    abstract String title();

    /** Command and message prefix. */
    abstract String command();

    /** Name in the result file. */
    abstract String scenario();

    /** What is counted, in plural. */
    abstract String unit();

    /** The same in singular. */
    abstract String singular();

    /** Middle of the test, for the check that it is still loaded. */
    abstract BlockPos center();

    abstract void build();

    abstract String startMessage();

    /** How much load there is now. */
    abstract int count();

    /** Adds load up to goal, at most one tick's worth. Returns false if the server refused. */
    abstract boolean add(int goal);

    /** Called when count() is above goal. */
    abstract void trim(int goal);

    abstract void removeLoad();

    /** Removes everything the test made. */
    abstract void removeAll();

    abstract void reportResult(Sample held, Sample search);

    /** Why the load is no longer what was asked for, or null. */
    String broken(int goal) {
        return null;
    }

    /** False while chunks are still loading. */
    boolean ready() {
        return true;
    }

    String refusedMessage() {
        return "The server refused to add more " + unit() + ".";
    }

    String unloadedMessage() {
        return "The test area is no longer loaded.";
    }

    /** Work that belongs to the load itself, so it is measured too. */
    void beforeTick() {
    }

    /** Sees every new entity in the test's dimension. False keeps it out of the world. Can run on any mob thread. */
    boolean entityAdded(Entity entity, EntitySpawnReason reason) {
        return true;
    }

    /** The load can only grow by multiples of this. */
    int step() {
        return 1;
    }

    int firstStep() {
        return 100;
    }

    int settleTicks() {
        return SETTLE_TICKS;
    }

    /** Whether small counts may be measured only briefly. */
    boolean quickSteps() {
        return true;
    }

    String holdMessage(int count) {
        return String.format(Locale.ROOT, "Checking if %d %s hold %d TPS for %d seconds...", count, unit(), targetTps,
                HOLD_WINDOWS * MEASURE_TICKS / 20);
    }

    /** Added to the highest count when a test ends early during the search. */
    String searchNote() {
        return ", only measured for a few seconds";
    }

    boolean withPlayer() {
        return playerId != null;
    }

    final boolean holding() {
        return holding;
    }

    // ---- the search

    private void begin() {
        enter(Phase.SETTLE);
        build();
        say(ChatFormatting.GOLD, "%s", startMessage());
    }

    /** A bug in a test must end the test, not the server. */
    private void guarded(Runnable work) {
        try {
            work.run();
        } catch (RuntimeException e) {
            PerfDash.LOGGER.warn("[{}] failed", command(), e);
            if (current == this) end("Internal error: " + e);
        }
    }

    private void tick(long nanos) {
        phaseTicks++;
        if (phase == Phase.PREPARE) {
            if (ready()) begin();
            else if (phaseTicks > PREPARE_TICKS) end("The chunks around the test area did not load in time.");
            return;
        }
        if (phaseTicks > GUARD_TICKS && !level.isPositionEntityTicking(center())) {
            end(unloadedMessage());
            return;
        }
        if (phase == Phase.FILL) {
            fill();
            return;
        }

        recent[phaseTicks % GUARD_TICKS] = nanos;
        double median = Double.MAX_VALUE;
        if (phaseTicks > GUARD_TICKS && goal > 0) {
            long[] sorted = recent.clone();
            Arrays.sort(sorted);
            median = sorted[GUARD_TICKS / 2] / 1e6;
            if (median > GUARD_FACTOR * targetMspt) {
                Sample sample = new Sample(goal, median, 1000 / median);
                if (holding) holdFailed(sample);
                else evaluate(sample);
                return;
            }
        }

        if (phase == Phase.SETTLE) {
            boolean quick = !holding && quickSteps() && phaseTicks >= QUICK_SETTLE_TICKS && median < QUICK_SHARE * targetMspt;
            if (quick || phaseTicks >= settleTicks()) {
                enter(holding ? Phase.HOLD : Phase.MEASURE);
                startWindow();
            }
            return;
        }
        measuredNanos += nanos;
        boolean early = phase == Phase.MEASURE && phaseTicks == QUICK_MEASURE_TICKS;
        if (!early && phaseTicks % MEASURE_TICKS != 0) return;
        int ticks = early ? QUICK_MEASURE_TICKS : MEASURE_TICKS;
        double mspt = measuredNanos / 1e6 / ticks;
        double wallTps = ticks / ((System.nanoTime() - measureStart) / 1e9);
        // After a slow step the server catches up with faster ticks, so wall time alone can read too high.
        Sample sample = new Sample(goal, mspt, Math.min(20, Math.min(wallTps, 1000 / mspt)));
        if (early && (mspt >= QUICK_SHARE * targetMspt || sample.tps < targetTps)) return;
        if (phase == Phase.MEASURE) {
            evaluate(sample);
        } else {
            startWindow();
            hold(sample);
        }
    }

    private void startWindow() {
        measuredNanos = 0;
        measureStart = System.nanoTime();
    }

    private void enter(Phase next) {
        phase = next;
        phaseTicks = 0;
        Arrays.fill(recent, 0);
    }

    private void fill() {
        if (!add(goal)) {
            end(refusedMessage());
            return;
        }
        if (count() > goal) trim(goal);
        if (count() == goal) enter(Phase.SETTLE);
    }

    /** Search: up in steps until one misses the target, then halve the gap. */
    private void evaluate(Sample sample) {
        if (endIfBroken()) return;
        say(ChatFormatting.GRAY, "%d %s: %.1f TPS, %.1f ms per tick", sample.count, unit(), sample.tps, sample.mspt);

        if (goal == 0) {
            if (sample.tps < targetTps) {
                end("The server is already below the target without test " + unit() + ".");
                return;
            }
            good = sample;
            goal = Math.min(roundUp(firstStep()), max);
        } else {
            if (sample.tps >= targetTps) good = sample;
            else bad = sample;

            if (bad == null && goal < max) {
                double factor = Math.clamp(Math.sqrt(targetMspt / sample.mspt), 1.1, MAX_GROWTH);
                goal = Math.min(max, roundUp((int) Math.ceil(goal * factor / 10) * 10));
            } else if (bad == null || closeEnough()) {
                if (good.count == 0) {
                    end("Not even " + bad.count + " " + unit() + " hold the target.");
                    return;
                }
                spreadGood = good;
                good = null;
                startHold(spreadGood.count);
                return;
            } else {
                goal = roundDown((good.count + bad.count) / 2);
            }
        }
        // Mobs that already bunched up stay that way, so a smaller count starts with new ones.
        if (goal < count()) removeLoad();
        enter(Phase.FILL);
    }

    private boolean closeEnough() {
        return bad.count - good.count <= Math.max(Math.max(10, step()), bad.count / 10);
    }

    private int roundUp(int count) {
        return (count + step() - 1) / step() * step();
    }

    private int roundDown(int count) {
        return count / step() * step();
    }

    private void startHold(int count) {
        holding = true;
        windows = 0;
        slowWindows = 0;
        slowest = null;
        goal = count;
        say(ChatFormatting.GRAY, "%s", holdMessage(count));
        removeLoad();
        enter(Phase.FILL);
    }

    private void hold(Sample window) {
        if (endIfBroken()) return;
        if (slowest == null || window.mspt > slowest.mspt) slowest = window;
        // One slow window can be a world save or a GC pause, so only two in a row count.
        slowWindows = window.tps < targetTps ? slowWindows + 1 : 0;
        if (slowWindows >= 2) {
            holdFailed(window);
        } else if (++windows >= HOLD_WINDOWS && slowWindows == 0) {
            good = slowest;
            say(ChatFormatting.GRAY, "%d %s held. Slowest 5 seconds: %.1f TPS, %.1f ms per tick", good.count, unit(), good.tps, good.mspt);
            nextHold(good.count);
        }
    }

    private void holdFailed(Sample sample) {
        bad = sample;
        say(ChatFormatting.GRAY, "%d %s did not hold: down to %.1f TPS, %.1f ms per tick", sample.count, unit(), sample.tps, sample.mspt);
        // The cost grows roughly with the square of the count, and a bunch gets slower while it settles.
        nextHold(roundDown((int) (goal * Math.clamp(0.93 * Math.sqrt(targetMspt / sample.mspt), 0.6, 0.93))));
    }

    /** Once one count held, halves the gap to the lowest that did not until it is within 10%. */
    private void nextHold(int lower) {
        if (good == null) {
            if (lower < 1) end("No " + singular() + " count held the target.");
            else startHold(lower);
        } else if (good.count == spreadGood.count || closeEnough()) {
            finish();
        } else {
            startHold(roundDown((good.count + bad.count) / 2));
        }
    }

    private boolean endIfBroken() {
        String reason = broken(goal);
        if (reason != null) end(reason);
        return reason != null;
    }

    // ---- the end

    private void finish() {
        cleanUp();
        reportResult(good, spreadGood);
        TestResults.add(this, good.count >= max ? "held the maximum" : "held", good, spreadGood);
    }

    final void end(String reason) {
        cleanUp();
        String title = title();
        say(ChatFormatting.RED, "%s ended early: %s", Character.toUpperCase(title.charAt(0)) + title.substring(1), reason);
        if (good != null && good.count > 0) {
            say(ChatFormatting.RED, "Highest count above %d TPS so far: %d%s.", targetTps, good.count, holding ? "" : searchNote());
        }
        TestResults.add(this, "ended early: " + reason, holding ? good : null, spreadGood != null ? spreadGood : good);
    }

    private void cleanUp() {
        current = null;
        removeLoad();
        removeAll();
        TestSite.forget(server);
    }

    /** Also finds what is no longer in a list, such as a mob that turned into another one: the tag stays. */
    final void discardTagged(String tag) {
        List<Entity> found = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity.entityTags().contains(tag)) found.add(entity);
        }
        found.forEach(Entity::discard);
    }

    final ServerPlayer player() {
        return playerId == null ? null : server.getPlayerList().getPlayer(playerId);
    }

    /** To the server console and to the player who started the test. */
    final void say(ChatFormatting color, String format, Object... args) {
        String text = String.format(Locale.ROOT, format, args);
        PerfDash.LOGGER.info("[{}] {}", command(), text);
        ServerPlayer player = player();
        if (player != null) {
            player.sendSystemMessage(Component.literal("[" + command() + "] " + text).withStyle(color));
        }
    }
}
