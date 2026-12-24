package io.github.lukas0923xcv.droptest;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * {@code droptest start} makes random seeds and entity ids the same in every run.
 * {@code droptest spawn <count> <size> <kinds>} drops things into a size x size cage around 0/-59/0, where
 * sections meet. Kinds are {@code items}, {@code few}, {@code special} and {@code orbs}, with commas.
 * {@code droptest award <count> <size>} gives XP the way a dying mob does.
 * {@code droptest change} takes something from stacks or swaps them, like players and hoppers do.
 * {@code droptest hash} prints a hash over everything the drops save to disk.
 * {@code droptest total} counts all items, also those in hoppers and those that mobs have.
 * {@code droptest race} changes an index from several threads, see {@link Race}.
 * {@code droptest pickup} lets a piglin pick up gold while another thread kills it, see {@link Pickup}. Only with Async.
 * {@code droptest lost <rounds> <cases>} lets two threads meet at other items, drops and mobs, see {@link Lost}. Only with Async.
 */
public final class DropTest implements ModInitializer {
    private static final Item[] ITEMS = {Items.GOLD_NUGGET, Items.ROTTEN_FLESH, Items.ENDER_PEARL, Items.GOLDEN_SWORD, Items.COBBLESTONE};
    private static final int[] VALUES = {1, 1, 3, 7, 17};
    private static SplittableRandom seeds = new SplittableRandom(1);
    private static SplittableRandom random = new SplittableRandom(3);
    private static int id = 1_000_000;
    private static Thread serverThread;

    public static boolean isServerThread() {
        return Thread.currentThread() == serverThread;
    }

    public static long nextSeed() {
        return seeds.nextLong();
    }

    public static int nextId() {
        return id++;
    }

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> dispatcher.register(
            Commands.literal("droptest")
                .then(Commands.literal("start").executes(DropTest::start))
                .then(Commands.literal("change").executes(DropTest::change))
                .then(Commands.literal("hash").executes(DropTest::hash))
                .then(Commands.literal("total").executes(DropTest::total))
                .then(Commands.literal("race").executes(DropTest::race))
                .then(Commands.literal("pickup").executes(DropTest::pickup))
                .then(Commands.literal("lost")
                    .then(Commands.argument("rounds", IntegerArgumentType.integer(1))
                        .then(Commands.argument("cases", StringArgumentType.greedyString()).executes(DropTest::lost))))
                .then(Commands.literal("award")
                    .then(Commands.argument("count", IntegerArgumentType.integer(1))
                        .then(Commands.argument("size", IntegerArgumentType.integer(1)).executes(DropTest::award))))
                .then(Commands.literal("spawn")
                    .then(Commands.argument("count", IntegerArgumentType.integer(1))
                        .then(Commands.argument("size", IntegerArgumentType.integer(1))
                            .then(Commands.argument("kinds", StringArgumentType.greedyString()).executes(DropTest::spawn)))))));
    }

    private static int say(CommandContext<CommandSourceStack> context, String line) {
        context.getSource().sendSuccess(() -> Component.literal(line), false);
        return 1;
    }

    private static int start(CommandContext<CommandSourceStack> context) {
        ServerLevel level = context.getSource().getLevel();
        serverThread = Thread.currentThread();
        level.getRandom().setSeed(2);
        ((ServerLevelData) level.getLevelData()).setGameTime(100_000);
        return say(context, "droptest started");
    }

    private static Vec3 place(int size) {
        return new Vec3((random.nextDouble() - 0.5) * (size - 1), -59 + random.nextDouble() * 2, (random.nextDouble() - 0.5) * (size - 1));
    }

    private static int spawn(CommandContext<CommandSourceStack> context) {
        ServerLevel level = context.getSource().getLevel();
        int count = IntegerArgumentType.getInteger(context, "count");
        int size = IntegerArgumentType.getInteger(context, "size");
        String[] kinds = StringArgumentType.getString(context, "kinds").split(",");
        for (int i = 0; i < count; i++) {
            Vec3 pos = place(size);
            String kind = kinds[i % kinds.length];
            level.addFreshEntity(kind.equals("orbs")
                ? new ExperienceOrb(level, pos, Vec3.ZERO, VALUES[random.nextInt(VALUES.length)])
                : item(level, pos, kind));
        }
        return say(context, "droptest spawned " + count);
    }

    private static ItemEntity item(ServerLevel level, Vec3 pos, String kind) {
        ItemStack stack = new ItemStack(ITEMS[random.nextInt(ITEMS.length)]);
        // mostly stacks that don't fit together, so that the pile stays a pile
        int max = stack.getMaxStackSize();
        stack.setCount(kind.equals("few") || random.nextInt(8) == 0 ? 1 + random.nextInt(max) : max - random.nextInt(max / 3 + 1));
        ItemEntity entity = new ItemEntity(level, pos.x, pos.y, pos.z, stack);
        if (kind.equals("special")) {
            switch (random.nextInt(8)) {
                case 0 -> stack.set(DataComponents.CUSTOM_NAME, Component.literal("other"));
                // vanilla merges these in an odd way, see DropSearch
                case 1 -> {
                    stack.set(DataComponents.MAX_STACK_SIZE, 99);
                    stack.setCount(30 + random.nextInt(70));
                }
                case 2 -> stack.set(DataComponents.MAX_STACK_SIZE, 40);
                case 3 -> entity.setTarget(new UUID(1, random.nextInt(2)));
                case 4 -> entity.setNeverPickUp();
                case 5 -> entity.setUnlimitedLifetime();
                case 6 -> entity.setPickUpDelay(random.nextInt(200));
                default -> entity.setExtendedLifetime();
            }
        }
        return entity;
    }

    private static int award(CommandContext<CommandSourceStack> context) {
        int count = IntegerArgumentType.getInteger(context, "count");
        int size = IntegerArgumentType.getInteger(context, "size");
        // The random source of the level also runs between commands, for as long as the console takes to answer
        context.getSource().getLevel().getRandom().setSeed(random.nextLong());
        for (int i = 0; i < count; i++) {
            ExperienceOrb.award(context.getSource().getLevel(), place(size), 1 + random.nextInt(12));
        }
        return say(context, "droptest awarded " + count);
    }

    private static List<Entity> drops(ServerLevel level) {
        List<Entity> drops = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof ItemEntity || entity instanceof ExperienceOrb) {
                drops.add(entity);
            }
        }
        return drops;
    }

    private static int change(CommandContext<CommandSourceStack> context) {
        int changed = 0;
        for (Entity entity : drops(context.getSource().getLevel())) {
            if (entity instanceof ItemEntity item) {
                ItemStack stack = item.getItem();
                switch (random.nextInt(6)) {
                    case 0 -> stack.shrink(random.nextInt(stack.getCount())); // a player with little space left
                    case 1 -> item.setItem(stack.copyWithCount(1 + random.nextInt(stack.getCount()))); // a hopper
                    case 2 -> item.setItem(new ItemStack(ITEMS[random.nextInt(ITEMS.length)]));
                    default -> changed--;
                }
                changed++;
            }
        }
        return say(context, "droptest changed " + changed);
    }

    private static int hash(CommandContext<CommandSourceStack> context) {
        ServerLevel level = context.getSource().getLevel();
        long hash = 7;
        int items = 0;
        int orbs = 0;
        for (Entity entity : drops(level)) {
            TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
            entity.saveWithoutId(output);
            // Doubles are printed in full, so this is as exact as comparing their bits
            for (char c : output.buildResult().toString().toCharArray()) {
                hash = hash * 1099511628211L ^ c;
            }
            hash = hash * 31 + entity.getId();
            hash = hash * 31 + entity.getRandom().nextLong();
            if (entity instanceof ItemEntity) {
                items++;
            } else {
                orbs++;
            }
        }
        return say(context, String.format("droptest hash %016x items %d orbs %d", hash, items, orbs));
    }

    private static int total(CommandContext<CommandSourceStack> context) {
        ServerLevel level = context.getSource().getLevel();
        long lying = 0;
        long carried = 0;
        long stored = 0;
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof ItemEntity item) {
                lying += item.getItem().getCount();
            } else if (entity instanceof Mob mob) {
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    carried += mob.getItemBySlot(slot).getCount();
                }
                if (mob instanceof InventoryCarrier carrier) {
                    for (ItemStack stack : carrier.getInventory()) {
                        carried += stack.getCount();
                    }
                }
            }
        }
        for (BlockPos pos : BlockPos.betweenClosed(-8, -61, -8, 8, -55, 8)) {
            if (level.getBlockEntity(pos) instanceof Container container) {
                for (ItemStack stack : container) {
                    stored += stack.getCount();
                }
            }
        }
        return say(context, "droptest total " + (lying + carried + stored) + " lying " + lying + " carried " + carried + " stored " + stored);
    }

    private static int race(CommandContext<CommandSourceStack> context) {
        try {
            return say(context, Race.run(context.getSource().getLevel()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return 0;
        }
    }

    private static int pickup(CommandContext<CommandSourceStack> context) {
        try {
            return say(context, Pickup.run(context.getSource().getLevel()));
        } catch (ReflectiveOperationException e) {
            return say(context, "droptest pickup: needs Async, " + e);
        } catch (RuntimeException e) {
            e.printStackTrace(); // the console only says that an unexpected error occurred
            return say(context, "droptest pickup: failed with " + e);
        }
    }

    private static int lost(CommandContext<CommandSourceStack> context) {
        try {
            int rounds = IntegerArgumentType.getInteger(context, "rounds");
            for (String line : Lost.run(context.getSource().getLevel(), rounds, StringArgumentType.getString(context, "cases"))) {
                say(context, line);
            }
            return say(context, "droptest lost finished");
        } catch (ReflectiveOperationException e) {
            return say(context, "droptest lost: needs Async, " + e);
        }
    }
}
