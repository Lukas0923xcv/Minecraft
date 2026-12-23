package io.github.lukas0923xcv.labtool;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Loads for the lab that commands alone can't make. Only for local test servers.
 *
 * /lab bots <total> <radius> <speed>   simulated players around this position; above speed 1 they fly straight on
 * /lab kill <per tick> <width>         spawns piglins over this square and kills them at once, as the first bot
 * /lab portal <per tick> <width>       spawns piglins in a row here, inside a portal; arrivals in the overworld are removed
 * /lab discard <on>                    removes every mob that appears in the overworld at the end of its tick
 * /lab stats <ticks>                   time per tick: average, median, 95th percentile, worst
 */
public final class LabTool implements ModInitializer {
    private static final List<Bot> BOTS = new ArrayList<>();
    private static final AtomicLong BYTES = new AtomicLong();
    private static final List<Entity> ARRIVED = new ArrayList<>();
    private static boolean discard;
    private static int perTick, width;
    private static boolean kill;
    private static ServerLevel level;
    private static Vec3 at;
    private static long arrivals;
    private static CommandSourceStack statsFor;
    private static double[] times = new double[0];
    private static int next;
    private static long tickStart, bytesBefore, arrivalsBefore, nanosBefore;

    @Override
    public void onInitialize() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, in) -> {
            if (!(entity instanceof Mob) || in.dimension() != Level.OVERWORLD || kill) return;
            if (discard || perTick > 0) {
                synchronized (ARRIVED) {
                    ARRIVED.add(entity);
                }
            }
        });
        ServerTickEvents.START_SERVER_TICK.register(server -> {
            tickStart = System.nanoTime();
            BOTS.forEach(Bot::tick);
            for (int i = 0; i < perTick; i++) spawn(i);
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            synchronized (ARRIVED) {
                arrivals += ARRIVED.size();
                ARRIVED.forEach(Entity::discard);
                ARRIVED.clear();
            }
            if (next < times.length) {
                times[next++] = (System.nanoTime() - tickStart) / 1e6;
                if (next == times.length) report();
            }
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> dispatcher.register(Commands.literal("lab")
                .then(Commands.literal("bots").then(number("total").then(number("radius").then(Commands.argument("speed", DoubleArgumentType.doubleArg(0)).executes(c -> {
                    Vec3 centre = c.getSource().getPosition();
                    int total = IntegerArgumentType.getInteger(c, "total"), radius = IntegerArgumentType.getInteger(c, "radius");
                    var random = c.getSource().getLevel().getRandom();
                    while (BOTS.size() > total) BOTS.removeLast().leave();
                    while (BOTS.size() < total) {
                        Vec3 start = centre.add((random.nextDouble() * 2 - 1) * radius, 0, (random.nextDouble() * 2 - 1) * radius);
                        BOTS.add(new Bot(c.getSource().getLevel(), BOTS.size() + 1, start, centre, radius, DoubleArgumentType.getDouble(c, "speed"), BYTES));
                    }
                    return say(c.getSource(), "labbots " + BOTS.size());
                })))))
                .then(Commands.literal("connected").executes(c -> say(c.getSource(), "labconnected " + BOTS.stream().filter(Bot::isConnected).count())))
                .then(load("kill", true)).then(load("portal", false))
                .then(Commands.literal("discard").then(Commands.argument("on", BoolArgumentType.bool()).executes(c -> {
                    discard = BoolArgumentType.getBool(c, "on");
                    return say(c.getSource(), "labdiscard " + discard);
                })))
                .then(Commands.literal("stats").then(number("ticks").executes(c -> {
                    statsFor = c.getSource();
                    times = new double[IntegerArgumentType.getInteger(c, "ticks")];
                    next = 0;
                    Bot.flown = 0;
                    bytesBefore = BYTES.get();
                    arrivalsBefore = arrivals;
                    nanosBefore = System.nanoTime();
                    return 1;
                })))));
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, Integer> number(String name) {
        return Commands.argument(name, IntegerArgumentType.integer(0));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> load(String name, boolean kills) {
        return Commands.literal(name).then(number("rate").then(number("width").executes(c -> {
            perTick = IntegerArgumentType.getInteger(c, "rate");
            width = IntegerArgumentType.getInteger(c, "width");
            kill = kills;
            level = c.getSource().getLevel();
            at = c.getSource().getPosition();
            return say(c.getSource(), "lab" + name + " " + perTick);
        })));
    }

    private static void spawn(int i) {
        var random = level.getRandom();
        Mob mob = EntityTypes.ZOMBIFIED_PIGLIN.create(level, EntitySpawnReason.STRUCTURE);
        double z = kill ? at.z + random.nextDouble() * width : at.z;
        mob.snapTo(at.x + random.nextDouble() * width, at.y, z, random.nextFloat() * 360, 0);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.STRUCTURE, null);
        level.addFreshEntity(mob);
        if (kill) ((LivingEntity) mob).hurtServer(level, level.damageSources().playerAttack(BOTS.getFirst().player()), 1000);
    }

    private static void report() {
        double[] sorted = times.clone();
        Arrays.sort(sorted);
        double seconds = (System.nanoTime() - nanosBefore) / 1e9;
        say(statsFor, String.format(Locale.ROOT, "labstats avg %.1f median %.1f p95 %.1f max %.1f ms, over50 %d of %d, arrived %.1f per tick, sent %.2f MB/s, each moved %.2f blocks per tick",
                Arrays.stream(sorted).average().orElse(0), sorted[sorted.length / 2], sorted[sorted.length * 95 / 100], sorted[sorted.length - 1],
                Arrays.stream(sorted).filter(t -> t > 50).count(), sorted.length, (double) (arrivals - arrivalsBefore) / sorted.length,
                (BYTES.get() - bytesBefore) / 1e6 / seconds, Bot.flown / Math.max(1, BOTS.size()) / sorted.length));
        times = new double[0];
        next = 0;
    }

    private static int say(CommandSourceStack to, String text) {
        to.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }
}
