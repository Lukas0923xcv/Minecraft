package io.github.lukas0923xcv.perfdash;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntSupplier;

/**
 * The settings that can be changed in game, and the mod's own config file, config/perfdash.properties.
 *
 * All of them apply at once and are saved by whoever owns them: server.properties by the game, config/async.toml by
 * Async, the rest here. Async is reached by reflection, so it is not needed to compile.
 */
final class Settings {
    /** Switches are stored as 0 and 1. */
    static final int OFF = 0;
    static final int ON = 1;
    private static final int NO_VANILLA = Integer.MIN_VALUE;

    /**
     * @param effect   what it does, in lines that fit on a page
     * @param step     1 for a switch
     * @param vanilla  value of an unmodified server, NO_VANILLA for settings of the dashboard
     * @param gameplay whether a value other than vanilla's changes how the game plays
     */
    record Setting(String id, String name, List<String> effect, int min, int max, int step, int packDefault, int vanilla,
                   boolean gameplay, Function<MinecraftServer, Integer> get, BiConsumer<MinecraftServer, Integer> set) {
        boolean isSwitch() {
            return min == OFF && max == ON;
        }

        boolean hasVanilla() {
            return vanilla != NO_VANILLA;
        }

        /** True if this value makes the game play differently from vanilla. */
        boolean changesGameplay(int value) {
            return gameplay && value != vanilla;
        }

        String text(int value) {
            if (isSwitch()) return value == ON ? "on" : "off";
            if (id.equals("pause-when-empty") && value <= 0) return "never";
            return String.valueOf(value);
        }
    }

    // config/perfdash.properties
    private static volatile int refreshTicks = 20;
    private static volatile int joinHint = ON;
    private static volatile int mobTestTps = 15;
    private static volatile int mobTestMaximum = 20_000;

    private static List<Setting> all;

    private Settings() {
    }

    static int refreshTicks() {
        return refreshTicks;
    }

    static boolean joinHint() {
        return joinHint == ON;
    }

    static int mobTestTps() {
        return mobTestTps;
    }

    static int mobTestMaximum() {
        return mobTestMaximum;
    }

    static List<Setting> all() {
        if (all == null) all = create();
        return all;
    }

    /** Null if there is none with this id. */
    static Setting byId(String id) {
        return all().stream().filter(s -> s.id().equals(id)).findFirst().orElse(null);
    }

    private static List<Setting> create() {
        List<Setting> out = new ArrayList<>();
        out.add(new Setting("simulation-distance", "Simulation distance", List.of(
                "Mobs, crops and redstone run up to this many chunks",
                "from a player. More of it costs much more tick time."),
                3, 32, 1, 10, 10, true, s -> dedicated(s).simulationDistance(), (s, v) -> dedicated(s).setSimulationDistance(v)));
        out.add(new Setting("view-distance", "View distance", List.of(
                "Players see this many chunks far. More of it costs memory",
                "and network, but hardly any tick time."),
                3, 32, 1, 10, 10, false, s -> dedicated(s).viewDistance(), (s, v) -> dedicated(s).setViewDistance(v)));
        out.add(new Setting("mob-visibility", "Mob visibility in %", List.of(
                "How far away players see mobs, items and other players.",
                "Less of it saves network. Shows once somebody moves."),
                10, 500, 10, 100, 100, false, s -> dedicated(s).entityBroadcastRangePercentage(),
                (s, v) -> dedicated(s).setEntityBroadcastRangePercentage(v)));
        out.add(new Setting("pause-when-empty", "Pause when empty", List.of(
                "The server stands still this many seconds after the last",
                "player left. 0 means never: farms then keep running."),
                0, 600, 10, 60, 60, true, s -> Math.max(0, dedicated(s).pauseWhenEmptySeconds()),
                (s, v) -> dedicated(s).setPauseWhenEmptySeconds(v)));
        if (FabricLoader.getInstance().isModLoaded("async")) {
            out.add(new Setting("async-mobs", "Mobs on several cores", List.of(
                    "The Async mod ticks mobs in parallel. The order in which",
                    "they tick varies then, and two pushes at the same time",
                    "can count as one. Off is exactly vanilla, but much slower."),
                    OFF, ON, 1, ON, OFF, true, s -> 1 - async("disabled"), (s, v) -> setAsync("disabled", v == OFF)));
            out.add(new Setting("async-spawning", "Spawning on several cores", List.of(
                    "Async also looks for places to spawn mobs in parallel."),
                    OFF, ON, 1, OFF, OFF, true, s -> async("enableAsyncSpawn"),
                    (s, v) -> setAsync("enableAsyncSpawn", v == ON)));
            out.add(new Setting("async-random-ticks", "Plants on several cores", List.of(
                    "Async also runs plant growth, leaf decay and so on in",
                    "parallel. Experimental: make a backup first."),
                    OFF, ON, 1, OFF, OFF, true, s -> async("enableAsyncRandomTicks"),
                    (s, v) -> setAsync("enableAsyncRandomTicks", v == ON)));
        }
        out.add(own("panel-refresh", "Live panel refresh", List.of("Ticks between two updates of the live panel."),
                5, 100, 5, 20, () -> refreshTicks, v -> refreshTicks = v));
        out.add(own("join-hint", "Hint when joining", List.of("Tell players how to open the dashboard when they join."),
                OFF, ON, 1, ON, () -> joinHint, v -> joinHint = v));
        out.add(own("mobtest-tps", "Mob test: TPS", List.of("/mobtest without a number adds mobs until the TPS drop", "below this."),
                2, 19, 1, 15, () -> mobTestTps, v -> mobTestTps = v));
        out.add(own("mobtest-maximum", "Mob test: most mobs", List.of("/mobtest never spawns more mobs than this, unless you", "type another maximum."),
                1000, 100_000, 1000, 20_000, () -> mobTestMaximum, v -> mobTestMaximum = v));
        return List.copyOf(out);
    }

    private static Setting own(String id, String name, List<String> effect, int min, int max, int step, int packDefault,
                               IntSupplier get, Consumer<Integer> set) {
        return new Setting(id, name, effect, min, max, step, packDefault, NO_VANILLA, false, s -> get.getAsInt(), (s, v) -> {
            set.accept(v);
            save();
        });
    }

    private static DedicatedServer dedicated(MinecraftServer server) {
        return (DedicatedServer) server; // fabric.mod.json: this mod runs on dedicated servers only
    }

    private static int async(String field) {
        try {
            return Class.forName("com.axalotl.async.common.config.AsyncConfig").getField(field).getBoolean(null) ? ON : OFF;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("this version of Async has no setting " + field, e);
        }
    }

    /** Does what Async's own config commands do. Those can't be used: a command inside a command runs only after it. */
    private static void setAsync(String field, boolean value) {
        try {
            Class.forName("com.axalotl.async.common.config.AsyncConfig").getField(field).setBoolean(null, value);
            Class.forName("com.axalotl.async.common.platform.PlatformUtils").getMethod("saveConfig").invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("could not change " + field + " of Async", e);
        }
    }

    // ------------------------------------------------------------------ config/perfdash.properties

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("perfdash.properties");
    }

    static void load() {
        Properties p = new Properties();
        if (Files.isRegularFile(path())) {
            try (InputStream in = Files.newInputStream(path())) {
                p.load(in);
            } catch (IOException | IllegalArgumentException e) {
                PerfDash.LOGGER.warn("perfdash: could not read {}, using defaults ({})", path(), e.toString());
                return;
            }
        }
        refreshTicks = number(p, "refreshTicks", 20, 5, 1200);
        joinHint = Boolean.parseBoolean(p.getProperty("joinHint", "true").trim()) ? ON : OFF;
        mobTestTps = number(p, "mobTestTps", 15, 2, 19);
        mobTestMaximum = number(p, "mobTestMaximum", 20_000, 10, 100_000);
        if (!p.containsKey("mobTestMaximum")) save(); // a new file, or one from an older version
    }

    private static int number(Properties p, String key, int fallback, int min, int max) {
        String text = p.getProperty(key);
        if (text == null) return fallback;
        try {
            return Math.clamp(Integer.parseInt(text.trim()), min, max);
        } catch (NumberFormatException e) {
            PerfDash.LOGGER.warn("perfdash: {} in {} is not a number, using {}", key, path(), fallback);
            return fallback;
        }
    }

    private static void save() {
        Properties p = new Properties();
        p.setProperty("refreshTicks", String.valueOf(refreshTicks));
        p.setProperty("joinHint", String.valueOf(joinHint == ON));
        p.setProperty("mobTestTps", String.valueOf(mobTestTps));
        p.setProperty("mobTestMaximum", String.valueOf(mobTestMaximum));
        try (OutputStream out = Files.newOutputStream(path())) {
            p.store(out, "perfdash: refreshTicks = ticks between two updates of the live panel (min 5); joinHint = tell players"
                    + " the key combo on join; mobTestTps and mobTestMaximum = what /mobtest uses without numbers");
        } catch (IOException e) {
            PerfDash.LOGGER.warn("perfdash: could not write {} ({})", path(), e.toString());
        }
    }
}
