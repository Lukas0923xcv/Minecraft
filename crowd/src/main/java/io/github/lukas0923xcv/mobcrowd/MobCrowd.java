package io.github.lukas0923xcv.mobcrowd;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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
    /** {@code -Dmobcrowd.boats=false} leaves the pushes of boats to vanilla, for mods that keep track of them themselves. */
    public static final boolean BOATS = ENABLED && !"false".equals(System.getProperty("mobcrowd.boats"));
    /** {@code -Dmobcrowd.playersfirst=false} lets Async tick players at the same time as the mobs again. */
    public static final boolean PLAYERS_FIRST = ENABLED && !"false".equals(System.getProperty("mobcrowd.playersfirst"));
    /** {@code -Dmobcrowd.verify=true} also runs the full scan for every query and compares. Only exact without Async. */
    public static final boolean VERIFY = Boolean.getBoolean("mobcrowd.verify");

    private static final AtomicLong CHECKED = new AtomicLong();
    private static final AtomicLong NEIGHBOURS = new AtomicLong();
    private static final AtomicLong VISIBLE = new AtomicLong();
    private static final AtomicLong HIDDEN = new AtomicLong();
    private static final AtomicLong WRONG = new AtomicLong();

    @Override
    public void onInitialize() {
        LOG.info("mobcrowd ready (enabled={}, verify={})", ENABLED, VERIFY);
        // Bodies remember that a mob doesn't stand in something climbable, and a reload can change what is.
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
            for (ServerLevel level : server.getAllLevels()) {
                for (Entity entity : level.getAllEntities()) {
                    Body.onStateChanged(entity);
                }
            }
        });
        if (VERIFY) {
            Runtime.getRuntime().addShutdownHook(new Thread(() ->
                // System.out goes through the logger, which is already shut down by then
                new PrintStream(new FileOutputStream(FileDescriptor.out), true).println("mobcrowd verify: " + CHECKED
                    + " indexed queries, " + NEIGHBOURS + " neighbours, " + VISIBLE + " free and " + HIDDEN
                    + " blocked lines of sight, " + WRONG + " mismatches")));
        }
    }

    /** For the shortcuts of {@link PushScope}: whether one gave the same answer as vanilla. */
    public static void verify(Entity neighbour, boolean same) {
        if (!same && WRONG.incrementAndGet() <= 10) {
            LOG.error("mobcrowd mismatch: wrong shortcut for {}", neighbour);
        }
    }

    /**
     * For {@link SpawnCounted}, which keeps vanilla's order. Lithium goes through the mobs chunk by chunk instead, so
     * next to it only the mobs themselves can be compared.
     */
    public static void verifyCounted(List<Entity> counted, List<Entity> scanned) {
        boolean same = FabricLoader.getInstance().isModLoaded("lithium")
            ? counted.size() == scanned.size() && new HashSet<>(counted).equals(new HashSet<>(scanned))
            : counted.equals(scanned);
        if (!same && WRONG.incrementAndGet() <= 10) {
            LOG.error("mobcrowd mismatch: {} mobs count towards the mob caps, not {}", scanned.size(), counted.size());
        }
    }

    /** For {@link Nearest}. */
    public static void verifyOrder(Entity center, List<LivingEntity> mobs, List<LivingEntity> sorted) {
        boolean same = mobs.size() == sorted.size();
        for (int i = 0; same && i < sorted.size(); i++) {
            same = mobs.get(i) == sorted.get(i);
        }
        if (!same && WRONG.incrementAndGet() <= 10) {
            LOG.error("mobcrowd mismatch: wrong order of the {} mobs around {}", sorted.size(), center);
        }
    }

    /** For {@link Room}. */
    public static void verifySight(LivingEntity viewer, Entity target, int seen, boolean visible) {
        if (seen == Room.UNKNOWN) {
            return;
        }
        (visible ? VISIBLE : HIDDEN).incrementAndGet();
        if (visible != (seen == Room.VISIBLE) && WRONG.incrementAndGet() <= 10) {
            LOG.error("mobcrowd mismatch: {} {} {}", viewer, visible ? "sees" : "doesn't see", target);
        }
    }

    public static void verify(Entity pusher, List<Entity> indexed, List<Entity> scanned) {
        CHECKED.incrementAndGet();
        NEIGHBOURS.addAndGet(scanned.size());
        boolean same = indexed.size() == scanned.size();
        for (int i = 0; same && i < scanned.size(); i++) {
            same = indexed.get(i) == scanned.get(i);
        }
        if (!same && WRONG.incrementAndGet() <= 10) {
            LOG.error("mobcrowd mismatch for {}: index {} vs scan {}", pusher, indexed, scanned);
        }
    }
}
