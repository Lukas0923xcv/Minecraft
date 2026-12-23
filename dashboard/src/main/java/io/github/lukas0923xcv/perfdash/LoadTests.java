package io.github.lukas0923xcv.perfdash;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.List;

/** /loadtest: the search of /mobtest for other kinds of load. */
final class LoadTests {
    private static final int DEFAULT_TPS = 15;

    private interface Factory {
        AreaTest create(CommandSourceStack source, int targetTps, int max);
    }

    /** The highest maximum is what still fits between y=150 and the build limit, or what a server can surely take. */
    private enum Scenario {
        VILLAGERS("villagers", 10, 2000, 5000, EntityTest.Villagers::new),
        ITEMS("items", 100, 20000, 50000, EntityTest.LyingItems::new),
        DROPS("drops", 200, 10000, 20000, EntityTest.Drops::new),
        HOPPERS("hoppers", 160, 100000, 190000, BlockTest.Hoppers::new),
        REDSTONE("redstone", 10, 5000, 15000, BlockTest.Clocks::new),
        ORBS("orbs", 100, 5000, 20000, EntityTest.Orbs::new),
        GOLDFARM("goldfarm", 40, 1000, 2000, FarmTest::new),
        PLAYERS("players", 1, 200, 500, PlayerTest::new);

        final String name;
        final int lowestMax;
        final int defaultMax;
        final int highestMax;
        final Factory factory;

        Scenario(String name, int lowestMax, int defaultMax, int highestMax, Factory factory) {
            this.name = name;
            this.lowestMax = lowestMax;
            this.defaultMax = defaultMax;
            this.highestMax = highestMax;
            this.factory = factory;
        }
    }

    private LoadTests() {
    }

    static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("loadtest")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("stop").executes(ctx -> stop(ctx.getSource())))
                    .then(Commands.literal("results").executes(ctx -> results(ctx.getSource())));
            for (Scenario scenario : Scenario.values()) {
                root.then(Commands.literal(scenario.name)
                        .executes(ctx -> start(ctx.getSource(), scenario, DEFAULT_TPS, scenario.defaultMax))
                        .then(Commands.argument("tps", IntegerArgumentType.integer(2, 19))
                                .executes(ctx -> start(ctx.getSource(), scenario, IntegerArgumentType.getInteger(ctx, "tps"), scenario.defaultMax))
                                .then(Commands.argument("max", IntegerArgumentType.integer(scenario.lowestMax, scenario.highestMax))
                                        .executes(ctx -> start(ctx.getSource(), scenario, IntegerArgumentType.getInteger(ctx, "tps"),
                                                IntegerArgumentType.getInteger(ctx, "max"))))));
            }
            dispatcher.register(root);
        });
    }

    private static int start(CommandSourceStack source, Scenario scenario, int targetTps, int max) {
        String problem = LoadTest.startProblem(source.getServer());
        if (problem == null) {
            AreaTest test = scenario.factory.create(source, targetTps, max);
            test.site = test.findSite();
            if (test.site != null) return LoadTest.start(source, test);
            problem = "Blocks or players are in the way: the test needs free air of 48x48 blocks above y=" + LoadTest.MIN_Y
                    + ". Go somewhere else, or give a lower maximum.";
        }
        source.sendFailure(Component.literal(problem));
        return 0;
    }

    private static int stop(CommandSourceStack source) {
        if (!(LoadTest.current() instanceof AreaTest test)) {
            source.sendFailure(Component.literal("No load test is running."));
            return 0;
        }
        test.end("Stopped.");
        return 1;
    }

    private static int results(CommandSourceStack source) {
        try {
            List<String> lines = TestResults.last(10);
            source.sendSystemMessage(Component.literal(lines.isEmpty() ? "No results yet."
                    : "Last results from config/" + TestResults.file().getFileName() + ":"));
            for (String line : lines) source.sendSystemMessage(Component.literal(TestResults.readable(line)));
            return lines.size();
        } catch (IOException e) {
            source.sendFailure(Component.literal("Could not read the results: " + e.getMessage()));
            return 0;
        }
    }
}
