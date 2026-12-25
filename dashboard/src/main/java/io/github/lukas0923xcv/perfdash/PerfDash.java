package io.github.lukas0923xcv.perfdash;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * perfdash: server-side, per-player performance dashboard.
 *
 * Any player toggles the live panel with Sneak + Swap-offhand (Shift+F), /dashboard or the
 * button in the Quick Actions menu (G; data/perfdash/dialog/quick_actions.json). The same menu
 * and /dashboard menu open the pages ({@link Pages}, {@link LagFinder}, {@link SettingsPages}).
 * The panel shows load per CPU core and CPU time per workload type (main tick,
 * Async entities, C2ME chunks + lighting, vanilla workers, network, GC/JIT).
 * Vanilla clients need nothing: the panel is drawn with scoreboard-sidebar packets, the pages are vanilla dialogs.
 */
public final class PerfDash implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("perfdash");

    private static final Map<UUID, Integer> VIEWERS = new ConcurrentHashMap<>(); // player -> lines currently shown
    /** Players with the "Measuring" page open; they get the result as soon as it is there. */
    private static final Map<UUID, Boolean> WAITING = new ConcurrentHashMap<>();
    private static LagTimer.Result lastMeasurement;
    private static final History HISTORY = new History();
    private static Sampler sampler;
    private static Recorder recorder;
    private static Thread samplerThread;
    private static String packVersion = "";

    private static long lastTickCount = -1;
    private static long lastTickWall;
    private static double tps = 20.0;

    @Override
    public void onInitialize() {
        Settings.load();
        packVersion = readPackVersion();
        LoadTest.registerEvents();
        MobTest.register();
        LoadTests.register();
        Clicker.register();

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            recorder = new Recorder(server, HISTORY,
                    new HistoryFile(FabricLoader.getInstance().getGameDir().resolve("perfdash").resolve("history")));
            sampler = new Sampler(1000, recorder);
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
            WAITING.clear();
            LagTimer.cancel();
            lastMeasurement = null;
        });

        ServerTickEvents.END_SERVER_TICK.register(PerfDash::onTick);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (Settings.joinHint()) {
                handler.player.sendSystemMessage(Component.literal("[perfdash] ").withStyle(ChatFormatting.GOLD)
                        // keybind components show the player's own keys, also when they were rebound
                        .append(Component.empty().withStyle(ChatFormatting.GRAY)
                                .append(Component.keybind("key.sneak")).append(" + ")
                                .append(Component.keybind("key.swapOffhand"))
                                .append(" shows the server load. Graphs and more: ").append(Component.keybind("key.quickActions"))
                                .append(" or /dashboard menu.")));
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            VIEWERS.remove(handler.player.getUUID());
            WAITING.remove(handler.player.getUUID());
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("dashboard")
                        .executes(ctx -> {
                            toggle(ctx.getSource().getPlayerOrException());
                            return 1;
                        })
                        // For the pages: like /dashboard, but closes the page so the panel is visible.
                        .then(Commands.literal("panel").executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            toggle(player);
                            Page.close(player);
                            return 1;
                        }))
                        .then(Commands.literal("close").executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            WAITING.remove(player.getUUID());
                            Page.close(player);
                            return 1;
                        }))
                        .then(Commands.literal("menu").executes(ctx -> open(ctx.getSource(), startPage(ctx.getSource()))))
                        .then(historyCommand())
                        .then(lagCommand())
                        .then(settingsCommand())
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
                        .then(Commands.literal("selftest").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(ctx -> {
                            String result;
                            try {
                                result = SelfTest.run(ctx.getSource().getServer(), snapshotLines(ctx.getSource().getServer(), false),
                                        Sidebar.title(packVersion), List.of(startPage(ctx.getSource()),
                                                historyPage(History.Range.TEN_MINUTES, false), historyPage(History.Range.DAY, true),
                                                LagFinder.counts(pageTitle("Lag finder"), ctx.getSource().getServer(), true), lagTimePage(true),
                                                SettingsPages.list(pageTitle("Settings"), ctx.getSource().getServer())),
                                        Settings.all().stream().map(s -> SettingsPages.one(pageTitle("Settings"), ctx.getSource().getServer(), s)).toList());
                            } catch (RuntimeException e) {
                                LOGGER.error("perfdash selftest failed", e); // the game itself would hide the reason
                                return 0;
                            }
                            ctx.getSource().sendSystemMessage(Component.literal(result));
                            return 1;
                        }))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> historyCommand() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("history")
                .executes(ctx -> open(ctx.getSource(), historyPage(History.Range.TEN_MINUTES, false)));
        for (History.Range range : History.Range.values()) {
            command.then(Commands.literal(range.id).executes(ctx -> open(ctx.getSource(), historyPage(range, false)))
                    .then(Commands.literal("tests").executes(ctx -> open(ctx.getSource(), historyPage(range, true)))));
        }
        return command;
    }

    /** Everybody may open these, so that the client does not ask for a confirmation; what is for operators is checked here. */
    private static LiteralArgumentBuilder<CommandSourceStack> lagCommand() {
        return Commands.literal("lag")
                .executes(ctx -> open(ctx.getSource(),
                        LagFinder.counts(pageTitle("Lag finder"), ctx.getSource().getServer(), isOperator(ctx.getSource()))))
                .then(Commands.literal("time").executes(ctx -> open(ctx.getSource(), lagTimePage(isOperator(ctx.getSource())))))
                .then(Commands.literal("measure").executes(ctx -> measure(ctx.getSource())))
                .then(Commands.literal("tp").then(Commands.argument("dimension", DimensionArgument.dimension())
                        .then(Commands.argument("place", BlockPosArgument.blockPos()).executes(ctx -> {
                            if (!isOperator(ctx.getSource())) return operatorsOnly(ctx.getSource());
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            Page.close(player);
                            if (LagFinder.teleport(player, DimensionArgument.getDimension(ctx, "dimension"),
                                    BlockPosArgument.getBlockPos(ctx, "place"))) return 1;
                            ctx.getSource().sendFailure(Component.literal("There is no safe place to stand near there."));
                            return 0;
                        }))));
    }

    private static Page lagTimePage(boolean operator) {
        return LagFinder.measured(pageTitle("Lag finder"), lastMeasurement, operator);
    }

    private static int measure(CommandSourceStack source) {
        if (!isOperator(source)) return operatorsOnly(source);
        ServerPlayer player = source.getPlayer();
        UUID id = player == null ? null : player.getUUID();
        MinecraftServer server = source.getServer();
        LagTimer.start(LagFinder.SECONDS, result -> {
            lastMeasurement = result;
            WAITING.forEach((uuid, ignored) -> {
                ServerPlayer waiting = server.getPlayerList().getPlayer(uuid);
                if (waiting != null) lagTimePage(true).show(waiting);
            });
            WAITING.clear();
            if (id == null) lagTimePage(true).toText().forEach(line -> source.sendSystemMessage(Component.literal(line)));
        });
        open(source, lagTimePage(true));
        if (id != null) WAITING.put(id, true); // after open(), which stops the waiting for another page
        return 1;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> settingsCommand() {
        return Commands.literal("settings")
                .executes(ctx -> mayChangeSettings(ctx.getSource()) ? open(ctx.getSource(), settingsPage(ctx.getSource())) : operatorsOnly(ctx.getSource()))
                .then(Commands.argument("setting", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(Settings.all().stream().map(Settings.Setting::id), builder))
                        .executes(ctx -> setting(ctx.getSource(), StringArgumentType.getString(ctx, "setting"), null))
                        .then(Commands.argument("value", StringArgumentType.word())
                                .executes(ctx -> setting(ctx.getSource(), StringArgumentType.getString(ctx, "setting"),
                                        StringArgumentType.getString(ctx, "value")))));
    }

    /** value: null to only show the page. */
    private static int setting(CommandSourceStack source, String id, String value) {
        if (!mayChangeSettings(source)) return operatorsOnly(source);
        Settings.Setting setting = Settings.byId(id);
        if (setting == null) {
            source.sendFailure(Component.literal("There is no setting " + id + "."));
            return 0;
        }
        MinecraftServer server = source.getServer();
        if (value != null) {
            Integer wanted = SettingsPages.parse(setting, value);
            if (wanted == null) {
                source.sendFailure(Component.literal(setting.name() + " must be " + SettingsPages.allowed(setting) + "."));
                return 0;
            }
            int before = setting.get().apply(server);
            setting.set().accept(server, wanted);
            int now = setting.get().apply(server);
            if (now != wanted) {
                source.sendFailure(Component.literal(setting.name() + " could not be changed, it is still " + setting.text(now) + "."));
                return 0;
            }
            // Like vanilla commands: other operators and the log see it too.
            if (now != before) source.sendSuccess(() -> Component.literal(setting.name() + ": " + setting.text(before) + " -> " + setting.text(now)), true);
        }
        return open(source, SettingsPages.one(pageTitle("Settings"), server, setting));
    }

    private static Page settingsPage(CommandSourceStack source) {
        return SettingsPages.list(pageTitle("Settings"), source.getServer());
    }

    /** The same level that Async asks for in its own config command. */
    private static boolean mayChangeSettings(CommandSourceStack source) {
        return Commands.<CommandSourceStack>hasPermission(Commands.LEVEL_OWNERS).test(source);
    }

    private static boolean isOperator(CommandSourceStack source) {
        return Commands.<CommandSourceStack>hasPermission(Commands.LEVEL_GAMEMASTERS).test(source);
    }

    private static int operatorsOnly(CommandSourceStack source) {
        source.sendFailure(Component.literal("Only operators can do that."));
        return 0;
    }

    private static Page startPage(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        return Pages.start(Sidebar.title(packVersion), now(source.getServer()), HISTORY,
                player != null && VIEWERS.containsKey(player.getUUID()), mayChangeSettings(source));
    }

    private static Page historyPage(History.Range range, boolean tests) {
        return Pages.history(pageTitle("History"), HISTORY, range, tests);
    }

    private static Component pageTitle(String name) {
        return Component.literal(name).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
    }

    /** Players get the page on screen, the console as text. */
    private static int open(CommandSourceStack source, Page page) {
        ServerPlayer player = source.getPlayer();
        if (player != null) {
            WAITING.remove(player.getUUID());
            page.show(player);
        } else page.toText().forEach(line -> source.sendSystemMessage(Component.literal(line)));
        return 1;
    }

    /** Version tag of the installed pack, such as v1.7.0. Empty if unknown. */
    static String packVersion() {
        return packVersion;
    }

    /** True while a load test runs, from any thread. The history marks these times, so nobody takes them for real lag. */
    static boolean testRunning() {
        return LoadTest.current() != null;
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

    private static Pages.Now now(MinecraftServer server) {
        Recorder.Counts counts = Recorder.count(server);
        return new Pages.Now(tps, server.getAverageTickTimeNanos() / 1e6, sampler == null ? Sampler.Snapshot.EMPTY : sampler.latest(),
                counts.mobs(), counts.entities(), counts.chunks(), server.getPlayerCount(), server.getMaxPlayers());
    }

    private static List<Sidebar.Line> snapshotLines(MinecraftServer server, boolean corePercent) {
        Pages.Now now = now(server);
        return Sidebar.render(now.load(), now.tps(), now.mspt(), now.entities(), now.chunks(), now.players(), corePercent);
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
        if (recorder != null) recorder.onTick();
        LagTimer.onTick(server.getTickTimesNanos()[(server.getTickCount() + 99) % 100]);
        if (server.getTickCount() % Settings.refreshTicks() != 0) return;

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
}
