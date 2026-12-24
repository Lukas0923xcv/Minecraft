package io.github.lukas0923xcv.crowdtest;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.Vec3;

/**
 * {@code crowdtest spawn <count> <size> <mob>[,<mob>...]} fills a size x size cage at 0/-59/0.
 * {@code crowdtest corners ...} does the same with all mobs squeezed into the four corners.
 * {@code crowdtest hash} prints a hash over the exact position, motion, health and random state of all of them.
 * {@code crowdtest race} searches while other threads move mobs, see {@link Race}.
 * {@code crowdtest watch} puts a listening player at the position of the command, or moves it there, and
 * {@code crowdtest watched} compares what that player knows with what there is, see {@link Watcher}.
 */
public final class CrowdTest implements ModInitializer {
    private static final int FIRST_ID = 1_000_000;
    private static final List<Entity> SPAWNED = new ArrayList<>();
    private static SplittableRandom seeds = new SplittableRandom(1);
    private static Thread serverThread;

    public static boolean isServerThread() {
        return Thread.currentThread() == serverThread;
    }

    public static long nextSeed() {
        return seeds.nextLong();
    }

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> dispatcher.register(
            Commands.literal("crowdtest")
                .then(Commands.literal("hash").executes(CrowdTest::hash))
                .then(Commands.literal("race").executes(CrowdTest::race))
                .then(Commands.literal("watch").executes(c -> say(c, Watcher.start(c.getSource().getLevel(), c.getSource().getPosition()))))
                .then(Commands.literal("watched").executes(c -> say(c, Watcher.compare(c.getSource().getLevel()))))
                .then(Commands.literal("spawn")
                    .then(Commands.argument("count", IntegerArgumentType.integer(1))
                        .then(Commands.argument("size", IntegerArgumentType.integer(1))
                            .then(Commands.argument("mobs", StringArgumentType.greedyString()).executes(c -> spawn(c, false))))))
                .then(Commands.literal("corners")
                    .then(Commands.argument("count", IntegerArgumentType.integer(1))
                        .then(Commands.argument("size", IntegerArgumentType.integer(1))
                            .then(Commands.argument("mobs", StringArgumentType.greedyString()).executes(c -> spawn(c, true))))))));
    }

    private static int spawn(CommandContext<CommandSourceStack> context, boolean corners) {
        int count = IntegerArgumentType.getInteger(context, "count");
        int size = IntegerArgumentType.getInteger(context, "size");
        String[] mobs = StringArgumentType.getString(context, "mobs").split(",");
        ServerLevel level = context.getSource().getLevel();
        serverThread = Thread.currentThread();
        seeds = new SplittableRandom(1);
        level.getRandom().setSeed(2);
        ((ServerLevelData) level.getLevelData()).setGameTime(100_000); // anger and mob memories store it
        SplittableRandom places = new SplittableRandom(3);
        // Dropped items move every fourth tick by id, and how many ids are gone by now depends on the start.
        while (level.getNextEntityId() < FIRST_ID / 2) {
        }
        SPAWNED.clear();
        for (int i = 0; i < count; i++) {
            Entity mob = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(mobs[i % mobs.length]))
                .create(level, EntitySpawnReason.COMMAND);
            mob.setId(FIRST_ID + i); // some AI runs only every second tick, by id
            double x = 0.5 + place(places, corners) * (size - 1);
            double z = 0.5 + place(places, corners) * (size - 1);
            mob.snapTo(x, -59, z, (float) places.nextDouble() * 360, 0);
            if (mob instanceof Mob m) {
                m.setPersistenceRequired();
            }
            level.addFreshEntity(mob);
            SPAWNED.add(mob);
        }
        context.getSource().sendSuccess(() -> Component.literal("crowdtest spawned " + count), false);
        return count;
    }

    /** Between 0 and 1. In the corners is where a crowd ends up by itself after a few minutes. */
    private static double place(SplittableRandom places, boolean corners) {
        double place = places.nextDouble();
        return !corners ? place : place < 0.5 ? place * 0.1 : 1 - (1 - place) * 0.1;
    }

    private static int say(CommandContext<CommandSourceStack> context, String line) {
        context.getSource().sendSuccess(() -> Component.literal(line), false);
        return 1;
    }

    private static int race(CommandContext<CommandSourceStack> context) {
        try {
            String line = Race.run(context.getSource().getLevel());
            context.getSource().sendSuccess(() -> Component.literal(line), false);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return 1;
    }

    private static int hash(CommandContext<CommandSourceStack> context) {
        long hash = 7;
        int alive = 0;
        double touching = 0;
        for (Entity mob : SPAWNED) {
            Vec3 pos = mob.position();
            Vec3 motion = mob.getDeltaMovement();
            for (double d : new double[] {pos.x, pos.y, pos.z, motion.x, motion.y, motion.z, mob.getYRot(),
                mob instanceof LivingEntity living ? living.getHealth() : 0}) {
                hash = hash * 1099511628211L ^ Double.doubleToRawLongBits(d);
            }
            hash = hash * 31 + mob.getRandom().nextLong();
            if (!mob.isRemoved()) {
                alive++;
                touching += mob.level().getEntities(mob, mob.getBoundingBox()).size();
            }
        }
        String line = String.format("crowdtest hash %016x alive %d touching %.1f", hash, alive, touching / Math.max(1, alive));
        context.getSource().sendSuccess(() -> Component.literal(line), false);
        return alive;
    }
}
