package io.github.lukas0923xcv.exactmobs;

import io.github.lukas0923xcv.exactmobs.mixin.EntitySectionManagerAccessor;
import io.github.lukas0923xcv.exactmobs.mixin.LivingEntityAccessor;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.List;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mobs tick on the server thread in vanilla's order, and other threads calculate what their pushes add up to.
 * The results are the same as vanilla's to the last bit, see {@link Phase}.
 */
public final class Engine implements ModInitializer {
    static final Logger LOG = LoggerFactory.getLogger("exactmobs");
    /** {@code -Dexact.enabled=false} gives the unmodified behaviour back. */
    private static final boolean ENABLED = !"false".equals(System.getProperty("exact.enabled"))
        && !FabricLoader.getInstance().isModLoaded("async"); // it ticks mobs on several threads, this needs one
    /** Below this number of ordinary mobs in a level everything is left to vanilla. */
    static final int MIN_MOBS = Integer.getInteger("exact.min", 256);
    /** Every push looks at each mob that needs vanilla's code, so there must not be too many. */
    static final int MAX_ODD = Integer.getInteger("exact.max-odd", 128);
    private static final int THREADS = Integer.getInteger("exact.threads", Runtime.getRuntime().availableProcessors() - 1);
    /** For the tests: random delays in the worker threads. */
    static final boolean JITTER = Boolean.getBoolean("exact.jitter");
    /** Also does what the shortcuts leave out, and compares. */
    static final boolean VERIFY = Boolean.getBoolean("exact.verify");
    static final boolean STATS = Boolean.getBoolean("exact.stats");
    /** A phase that has to start over more often than this is left to vanilla. */
    private static final int MAX_RESTARTS = 8;

    /** Not null while the mobs of a level tick. Only the server thread uses it. */
    private static Phase current;
    private static Workers workers;
    private static final Scratch SCRATCH = new Scratch();

    private static long phases;
    private static long restarts;
    private static long pushes;
    private static long leftToVanilla;
    private static long holds;
    private static long ownOnServerThread;
    private static long eventsOnServerThread;
    private static long startNanos;
    private static long tickNanos;
    private static long finishNanos;
    static long holdNanos;

    @Override
    public void onInitialize() {
        LOG.info("exactmobs ready (enabled={}, threads={})", ENABLED, THREADS);
        if (VERIFY) {
            Runtime.getRuntime().addShutdownHook(new Thread(() ->
                new PrintStream(new FileOutputStream(FileDescriptor.out), true).println("exactmobs verify: " + Collisions.CHECKED
                    + " collisions, " + Collisions.WRONG + " wrong, " + Collisions.LEFT + " left to vanilla")));
        }
        if (STATS) {
            Runtime.getRuntime().addShutdownHook(new Thread(() ->
                new PrintStream(new FileOutputStream(FileDescriptor.out), true).println("exactmobs stats: " + phases
                    + " phases, " + restarts + " restarts, " + pushes + " mobs pushed, " + leftToVanilla
                    + " left to vanilla, " + holds + " motions needed at once, for " + ownOnServerThread
                    + " of them the own pushes and in total " + eventsOnServerThread + " events were missing; per phase in microseconds: start " + micros(startNanos)
                    + ", ticks " + micros(tickNanos) + " (of that motions " + micros(holdNanos) + "), finish " + micros(finishNanos))));
        }
    }

    private static long micros(long nanos) {
        return nanos / 1000 / Math.max(1, phases);
    }

    public static Phase current() {
        return current;
    }

    /** Runs {@code tick}, which ticks all entities of the level in vanilla's order. */
    public static void entityPhase(ServerLevel level, Iterable<Entity> tickOrder, int size,
        PersistentEntitySectionManager<Entity> manager, Runnable tick) {
        if (!ENABLED || size < MIN_MOBS || current != null) {
            tick.run();
            return;
        }
        long begin = System.nanoTime();
        start(level, tickOrder, manager);
        long started = System.nanoTime();
        int restartsLeft = MAX_RESTARTS;
        source = current == null ? null : new Source(level, tickOrder, manager, restartsLeft);
        try {
            tick.run();
        } finally {
            source = null;
            long ticked = System.nanoTime();
            stop();
            startNanos += started - begin;
            tickNanos += ticked - started;
            finishNanos += System.nanoTime() - ticked;
        }
    }

    private record Source(ServerLevel level, Iterable<Entity> tickOrder, PersistentEntitySectionManager<Entity> manager, int restartsLeft) {
    }

    private static Source source;

    private static void start(ServerLevel level, Iterable<Entity> tickOrder, PersistentEntitySectionManager<Entity> manager) {
        @SuppressWarnings("unchecked")
        EntitySectionManagerAccessor<Entity> accessor = (EntitySectionManagerAccessor<Entity>) manager;
        Phase phase = Phase.begin(level, accessor.exact$sectionStorage(), tickOrder, SCRATCH);
        if (phase == null) {
            return;
        }
        if (workers == null) {
            workers = new Workers(THREADS);
        }
        phases++;
        current = phase;
        workers.enter(phase);
    }

    private static void stop() {
        Phase phase = current;
        if (phase != null) {
            try {
                phase.finish(workers);
            } finally {
                current = null;
            }
        }
    }

    /** In place of {@code pushEntities}. @return false if vanilla has to do it */
    public static boolean push(LivingEntity pusher) {
        while (current != null) {
            if (pusher.level() != current.level) {
                return false;
            }
            if (current.push(pusher)) {
                pushes++;
                return true;
            }
            if (!current.restart) {
                break;
            }
            Source from = source;
            stop();
            if (from.restartsLeft > 0) {
                restarts++;
                source = new Source(from.level, from.tickOrder, from.manager, from.restartsLeft - 1);
                start(from.level, from.tickOrder, from.manager);
            }
        }
        leftToVanilla++;
        return false;
    }

    /**
     * What vanilla does when a mob has too many neighbours and the dice say that it gets hurt.
     *
     * @return false if the pushes are done too, because the damage may have changed anything
     */
    static boolean cramming(Phase phase, LivingEntity pusher) {
        ServerLevel level = phase.level;
        DamageSource source = pusher.damageSources().cramming();
        if (pusher.isInvulnerableTo(level, source)) {
            pusher.hurtServer(level, source, 6.0F);
            return true;
        }
        phase.holdNeighbours(pusher.getBoundingBox());
        List<Entity> neighbours = level.getPushableEntities(pusher, pusher.getBoundingBox());
        pusher.hurtServer(level, source, 6.0F);
        for (Entity neighbour : neighbours) {
            ((LivingEntityAccessor) pusher).exact$doPush(neighbour);
        }
        return false;
    }

    static void count(Rec rec, int now) {
        holds++;
        if (rec.ownTime >= 0) {
            ownOnServerThread++;
        }
        eventsOnServerThread += now - rec.epoch;
    }
}
