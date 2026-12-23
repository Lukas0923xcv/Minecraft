package io.github.lukas0923xcv.perfdash;

import net.minecraft.server.level.ServerPlayer;

/** What the mixins may ask. Public because they are merged into Minecraft's classes. */
public final class LoadTestHooks {
    private LoadTestHooks() {
    }

    /** True while a simulated player joins or leaves. */
    public static boolean quiet() {
        return Bot.isQuiet();
    }

    public static boolean isSimulated(ServerPlayer player) {
        return Bot.isBot(player);
    }

    public static boolean running() {
        return LoadTest.current() != null;
    }
}
