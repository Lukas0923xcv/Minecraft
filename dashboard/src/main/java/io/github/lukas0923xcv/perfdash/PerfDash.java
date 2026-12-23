package io.github.lukas0923xcv.perfdash;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * perfdash: server-side, per-player performance dashboard.
 *
 * Any player toggles it with Sneak + Swap-offhand (Shift+F), /dashboard or the
 * button in the Quick Actions menu (G; data/perfdash/dialog/quick_actions.json).
 * It shows load per CPU core and CPU time per workload type (main tick,
 * Async entities, C2ME chunks + lighting, vanilla workers, network, GC/JIT).
 * Vanilla clients need nothing: it is drawn with scoreboard-sidebar packets.
 */
public final class PerfDash implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("perfdash");

    private static final Map<UUID, Integer> VIEWERS = new ConcurrentHashMap<>(); // player -> lines currently shown
    private static Sampler sampler;
    private static Thread samplerThread;
    private static int refreshTicks = 20;
    private static boolean joinHint = true;
    private static String packVersion = "";

    private static long lastTickCount = -1;
    private static long lastTickWall;
    private static double tps = 20.0;

    @Override
    public void onInitialize() {
        loadConfig();
        packVersion = readPackVersion();
        LoadTest.registerEvents();
        MobTest.register();
        LoadTests.register();

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            sampler = new Sampler(1000);
            samplerThread = new Thread(sampler, "perfdash-sampler");
            samplerThread.setDaemon(true);
            samplerThread.setPriority(Thread.MIN_PRIORITY);
            samplerThread.start();
            LOGGER.info("perfdash ready: players toggle the dashboard with Sneak + Swap-offhand (Shift+F) or /dashboard");
            // Load the packet listener now (normally loaded on first join) so a broken
            // key-combo hook shows up at startup instead of when a player connects.
            try {
                Class<?> listener = Class.forName("net.minecraft.server.network.ServerGamePacketListenerImpl");
                boolean hooked = java.util.Arrays.stream(listener.getDeclaredMethods())
                        .anyMatch(m -> m.getName().contains("toggleOnSneakSwap"));
                if (hooked) {
                    LOGGER.info("perfdash key combo hook active (Sneak + Swap-offhand)");
                } else {
                    LOGGER.error("perfdash key combo hook NOT applied; only /dashboard will work");
                }
            } catch (ClassNotFoundException e) {
                LOGGER.error("perfdash: packet listener class not found", e);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (sampler != null) sampler.stop();
            if (samplerThread != null) samplerThread.interrupt();
            VIEWERS.clear();
        });

        ServerTickEvents.END_SERVER_TICK.register(PerfDash::onTick);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (joinHint) {
                handler.player.sendSystemMessage(Component.literal("[perfdash] ").withStyle(ChatFormatting.GOLD)
                        // keybind components show the player's own keys, also when they were rebound
                        .append(Component.empty().withStyle(ChatFormatting.GRAY)
                                .append(Component.keybind("key.sneak")).append(" + ")
                                .append(Component.keybind("key.swapOffhand"))
                                .append(", the button under ").append(Component.keybind("key.quickActions"))
                                .append(" or /dashboard toggles the server load dashboard.")));
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> VIEWERS.remove(handler.player.getUUID()));

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("dashboard")
                        .executes(ctx -> {
                            toggle(ctx.getSource().getPlayerOrException());
                            return 1;
                        })
                        // Same panel as chat/console text (works from Crafty's console, used by CI).
                        .then(Commands.literal("print").executes(ctx -> {
                            ctx.getSource().sendSystemMessage(Sidebar.title(packVersion));
                            for (Sidebar.Line line : snapshotLines(ctx.getSource().getServer(), true)) {
                                ctx.getSource().sendSystemMessage(line.asText());
                            }
                            return 1;
                        }))
                        .then(Commands.literal("profile")
                                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                .executes(ctx -> profile(ctx.getSource(), 20))
                                .then(Commands.argument("seconds", IntegerArgumentType.integer(5, 120))
                                        .executes(ctx -> profile(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "seconds")))))
                        .then(Commands.literal("selftest").executes(ctx -> {
                            String result = SelfTest.run(ctx.getSource().getServer(), snapshotLines(ctx.getSource().getServer(), false),
                                    Sidebar.title(packVersion));
                            ctx.getSource().sendSystemMessage(Component.literal(result));
                            return 1;
                        }))));
    }

    private static int profile(CommandSourceStack source, int seconds) {
        MinecraftServer server = source.getServer();
        if (!Profile.start(seconds, result -> server.execute(() -> source.sendSystemMessage(Component.literal(result))))) {
            source.sendFailure(Component.literal("A profile is being recorded already."));
            return 0;
        }
        source.sendSystemMessage(Component.literal("Recording a profile for " + seconds + " seconds."));
        return 1;
    }

    private static List<Sidebar.Line> snapshotLines(MinecraftServer server, boolean corePercent) {
        double mspt = server.getAverageTickTimeNanos() / 1e6;
        int entities = 0;
        int chunks = 0;
        for (ServerLevel level : server.getAllLevels()) {
            for (var ignored : level.getAllEntities()) entities++;
            chunks += level.getChunkSource().getLoadedChunksCount();
        }
        return Sidebar.render(sampler == null ? Sampler.Snapshot.EMPTY : sampler.latest(), tps, mspt,
                entities, chunks, server.getPlayerList().getPlayerCount(), corePercent);
    }

    /** Called on the server thread. */
    public static void toggle(ServerPlayer player) {
        if (VIEWERS.remove(player.getUUID()) != null) {
            Sidebar.hide(player);
        } else {
            VIEWERS.put(player.getUUID(), 0);
            List<Sidebar.Line> lines = snapshotLines(player.level().getServer(), false);
            Sidebar.show(player, lines, Sidebar.title(packVersion));
            VIEWERS.put(player.getUUID(), Math.min(lines.size(), Sidebar.MAX_LINES));
        }
    }

    private static void onTick(MinecraftServer server) {
        if (server.getTickCount() % refreshTicks != 0) return;

        long now = System.nanoTime();
        long ticks = server.getTickCount();
        float tickRate = server.tickRateManager().tickrate();
        if (lastTickCount >= 0 && now > lastTickWall) {
            double measured = (ticks - lastTickCount) / ((now - lastTickWall) / 1e9);
            tps = Math.min(tickRate, measured);
        }
        lastTickCount = ticks;
        lastTickWall = now;

        if (VIEWERS.isEmpty() || sampler == null) return;

        List<Sidebar.Line> lines = snapshotLines(server, false);
        Component title = Sidebar.title(packVersion);

        for (Map.Entry<UUID, Integer> e : VIEWERS.entrySet()) {
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
            if (p == null) {
                VIEWERS.remove(e.getKey());
                continue;
            }
            e.setValue(Sidebar.update(p, lines, e.getValue(), title));
        }
    }

    /** Such as "v1.7.0", or empty if the server was started without the pack launcher. */
    static String packVersion() {
        return packVersion;
    }

    /** The pack launcher (server.jar) writes "# v1.2.3" as the first line before the server starts. */
    private static String readPackVersion() {
        Path path = FabricLoader.getInstance().getGameDir().resolve("pack").resolve("installed.txt");
        if (!Files.isRegularFile(path)) return ""; // started without the pack launcher
        try (BufferedReader in = Files.newBufferedReader(path)) {
            String line = in.readLine();
            return line != null && line.startsWith("# ") ? line.substring(2).trim() : "";
        } catch (IOException e) {
            LOGGER.warn("perfdash: could not read the pack version from {} ({})", path, e.toString());
            return "";
        }
    }

    private static void loadConfig() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("perfdash.properties");
        Properties p = new Properties();
        try {
            if (Files.isRegularFile(path)) {
                try (InputStream in = Files.newInputStream(path)) {
                    p.load(in);
                }
            }
            refreshTicks = Math.max(5, Integer.parseInt(p.getProperty("refreshTicks", "20").trim()));
            joinHint = Boolean.parseBoolean(p.getProperty("joinHint", "true").trim());
            if (!Files.isRegularFile(path)) {
                p.setProperty("refreshTicks", String.valueOf(refreshTicks));
                p.setProperty("joinHint", String.valueOf(joinHint));
                try (OutputStream out = Files.newOutputStream(path)) {
                    p.store(out, "perfdash: refreshTicks = dashboard update interval in ticks (min 5); joinHint = tell players the key combo on join");
                }
            }
        } catch (Exception e) {
            LOGGER.warn("perfdash: could not read {}, using defaults ({})", path, e.toString());
        }
    }
}
