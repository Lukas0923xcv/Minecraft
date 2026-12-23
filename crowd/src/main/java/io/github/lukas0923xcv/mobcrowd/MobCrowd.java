package io.github.lukas0923xcv.mobcrowd;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicLong;
import net.fabricmc.api.ModInitializer;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Vanilla asks every mob, every tick, "who touches me?" and answers by testing the bounding box of
 * every entity in the chunk section. For n mobs in one section that is n * n tests per tick.
 * {@link CrowdIndex} answers the same question from the few cells around the mob.
 */
public final class MobCrowd implements ModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("mobcrowd");
    /** {@code -Dmobcrowd.enabled=false} gives the unmodified behaviour back, to compare or to rule this mod out. */
    public static final boolean ENABLED = !"false".equals(System.getProperty("mobcrowd.enabled"));
    /** {@code -Dmobcrowd.verify=true} also runs the full scan for every query and compares. Only exact without Async. */
    public static final boolean VERIFY = Boolean.getBoolean("mobcrowd.verify");

    private static final AtomicLong CHECKED = new AtomicLong();
    private static final AtomicLong NEIGHBOURS = new AtomicLong();
    private static final AtomicLong WRONG = new AtomicLong();

    @Override
    public void onInitialize() {
        LOG.info("mobcrowd ready (enabled={}, verify={})", ENABLED, VERIFY);
        if (VERIFY) {
            Runtime.getRuntime().addShutdownHook(new Thread(() ->
                // System.out goes through the logger, which is already shut down by then
                new PrintStream(new FileOutputStream(FileDescriptor.out), true).println("mobcrowd verify: " + CHECKED
                    + " indexed queries, " + NEIGHBOURS + " neighbours, " + WRONG + " mismatches")));
        }
    }

    /** For the shortcuts of {@link PushScope}: whether one gave the same answer as vanilla. */
    public static void verify(Entity neighbour, boolean same) {
        if (!same && WRONG.incrementAndGet() <= 10) {
            LOG.error("mobcrowd mismatch: wrong shortcut for {}", neighbour);
        }
    }

    public static void verify(Entity pusher, ArrayList<Entity> indexed, int from, ArrayList<Entity> scanned) {
        CHECKED.incrementAndGet();
        NEIGHBOURS.addAndGet(scanned.size());
        boolean same = indexed.size() - from == scanned.size();
        for (int i = 0; same && i < scanned.size(); i++) {
            same = indexed.get(from + i) == scanned.get(i);
        }
        if (!same && WRONG.incrementAndGet() <= 10) {
            LOG.error("mobcrowd mismatch for {}: index {} vs scan {}", pusher, indexed.subList(from, indexed.size()), scanned);
        }
    }
}
