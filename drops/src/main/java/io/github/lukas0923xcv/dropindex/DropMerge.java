package io.github.lukas0923xcv.dropindex;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import net.fabricmc.api.ModInitializer;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dropped items and XP orbs regularly look for others to merge with, and vanilla tests every one of them in the
 * chunk section for that. {@link DropIndex} only hands out those that could merge.
 */
public final class DropMerge implements ModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("dropindex");
    /** {@code -Ddropindex.enabled=false} gives the unmodified behaviour back, to compare or to rule this mod out. */
    public static final boolean ENABLED = !"false".equals(System.getProperty("dropindex.enabled"));
    /** {@code -Ddropindex.verify=true} also runs vanilla's search every time and compares. Only exact without Async. */
    public static final boolean VERIFY = Boolean.getBoolean("dropindex.verify");

    private static final AtomicLong CHECKED = new AtomicLong();
    private static final AtomicLong PARTNERS = new AtomicLong();
    private static final AtomicLong WRONG = new AtomicLong();

    @Override
    public void onInitialize() {
        LOG.info("dropindex ready (enabled={}, verify={})", ENABLED, VERIFY);
        if (VERIFY) {
            Runtime.getRuntime().addShutdownHook(new Thread(() ->
                // System.out goes through the logger, which is already shut down by then
                new PrintStream(new FileOutputStream(FileDescriptor.out), true).println("dropindex verify: " + CHECKED
                    + " searches, " + PARTNERS + " partners, " + WRONG + " mismatches")));
        }
    }

    static void verify(Object searching, List<? extends Entity> indexed, List<? extends Entity> scanned) {
        CHECKED.incrementAndGet();
        PARTNERS.addAndGet(scanned.size());
        // Entities are equal if their ids are
        if (!indexed.equals(scanned) && WRONG.incrementAndGet() <= 10) {
            LOG.error("dropindex mismatch for {}: index {} vs scan {}", searching, indexed, scanned);
        }
    }
}
