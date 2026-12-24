package io.github.lukas0923xcv.dropindex;

import java.util.concurrent.ConcurrentMap;
import java.util.function.BooleanSupplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * With Async, mobs tick on several threads while the server thread ticks players, items and minecarts. What vanilla
 * does in one go can then happen twice or half. The guards here make one of the two come first, as in vanilla.
 *
 * <p>Order of the locks, from the outside: {@link #CONTAINERS}, a mob, an item or orb, a chunk section. Nothing here
 * may change blocks or cause an explosion while it holds one of the last three, because Async locks the whole level
 * for that and then a mob.
 */
public final class ManyCores {
    /**
     * Without Async everything stays exactly vanilla. {@code -Ddropindex.guards=false} is for the test, to show that
     * things do get lost without the guards.
     */
    public static final boolean ACTIVE = FabricLoader.getInstance().isModLoaded("async")
        && !"false".equals(System.getProperty("dropindex.guards"));

    /**
     * For copper golems and hopper minecarts at a container. A double chest is a new object for everyone who looks at
     * it, so it can't be locked itself.
     */
    public static final Object CONTAINERS = new Object();

    private ManyCores() {}

    /** Runs the action unless another thread is just breaking or placing this block. Never waits. */
    public static boolean atBlock(Level level, BlockPos pos, BooleanSupplier action) {
        if (!ACTIVE || level.isClientSide()) {
            return action.getAsBoolean();
        }
        var busy = ((BusyBlocks) level).dropindex$busyBlocks();
        BlockPos key = pos.immutable();
        Thread self = Thread.currentThread();
        Thread other = busy.putIfAbsent(key, self);
        if (other != null) {
            return other == self && action.getAsBoolean();
        }
        try {
            return action.getAsBoolean();
        } finally {
            busy.remove(key);
        }
    }

    public interface BusyBlocks {
        ConcurrentMap<BlockPos, Thread> dropindex$busyBlocks();
    }
}
