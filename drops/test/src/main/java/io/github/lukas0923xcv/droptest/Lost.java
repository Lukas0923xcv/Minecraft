package io.github.lukas0923xcv.droptest;

import io.github.lukas0923xcv.dropindex.Touches;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import net.minecraft.world.entity.vehicle.minecart.MinecartHopper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Two things that happen to the same item, drop or mob: one on a thread of Async, the other on the server thread, as
 * in a tick. However they meet, everything has to be there exactly once afterwards. Needs Async.
 */
final class Lost {
    private static final Vec3 PLACE = new Vec3(8.5, -59, 8.5);
    private static final BlockPos BLOCK = BlockPos.containing(PLACE);

    private final ServerLevel level;
    private final ServerLevel nether;
    private final Method execute;
    private final SplittableRandom random = new SplittableRandom(7);
    private long usualNanos = 100_000;
    private volatile long stepNanos;
    private volatile Throwable failure;

    /** Prepares a round and returns what happens on the other thread and on the server thread. */
    private interface Case {
        Round prepare() throws Exception;
    }

    private interface Step {
        void run() throws Exception;
    }

    private interface Count {
        int get() throws Exception;
    }

    private record Round(Step async, Step main, Count count, int expected) {}

    Lost(ServerLevel level) throws ReflectiveOperationException {
        this.level = level;
        this.nether = level.getServer().getLevel(Level.NETHER);
        this.execute = Class.forName("com.axalotl.async.common.ParallelProcessor").getMethod("executeForeground", Runnable.class);
    }

    private Map<String, Case> cases() {
        Map<String, Case> cases = new LinkedHashMap<>();
        cases.put("section", this::section);
        cases.put("move", this::move);
        cases.put("age", this::age);
        cases.put("delay", this::delay);
        cases.put("hopper", this::hopper);
        cases.put("orbs", this::orbs);
        cases.put("awards", this::awards);
        cases.put("item-portal", this::itemPortal);
        cases.put("mob-portal", this::mobPortal);
        cases.put("conversion", this::conversion);
        cases.put("box-hurt", this::boxHurt);
        cases.put("box-pickup", this::boxPickup);
        cases.put("block", this::block);
        cases.put("explosion", this::explosion);
        cases.put("berries", this::berries);
        cases.put("fox", this::fox);
        cases.put("allay", this::allay);
        cases.put("dolphin", () -> this.holder(EntityTypes.DOLPHIN, "PlayWithItemsGoal", false));
        cases.put("panda", () -> this.holder(EntityTypes.PANDA, "PandaSitGoal", true));
        cases.put("enderman-place", this::endermanPlace);
        cases.put("enderman-take", this::endermanTake);
        cases.put("endermen", this::endermen);
        cases.put("endermen-place", this::endermenPlace);
        cases.put("golem-chest", this::golemChest);
        cases.put("golem-minecart", this::golemMinecart);
        cases.put("golem-put", this::golemPut);
        cases.put("golem-take", this::golemTake);
        cases.put("frame", this::frame);
        cases.put("armor-stand", this::armorStand);
        cases.put("chest-minecart", this::chestMinecart);
        return cases;
    }

    static List<String> run(ServerLevel level, int rounds, String only) throws ReflectiveOperationException {
        Lost lost = new Lost(level);
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, Case> entry : lost.cases().entrySet()) {
            if (only.equals("all") || List.of(only.split(",")).contains(entry.getKey())) {
                lines.add("droptest lost " + entry.getKey() + ": " + lost.repeat(entry.getValue(), rounds));
            }
        }
        return lines;
    }

    private String repeat(Case test, int rounds) {
        int less = 0;
        int more = 0;
        this.failure = null;
        this.usualNanos = 100_000;
        try {
            for (int i = 0; i < rounds; i++) {
                Round round = test.prepare();
                this.together(round);
                int found = round.count.get();
                less += found < round.expected ? 1 : 0;
                more += found > round.expected ? 1 : 0;
                this.clear();
            }
        } catch (Throwable e) {
            this.failure = e;
        }
        if (this.failure != null) {
            this.clear();
            this.failure.printStackTrace();
            return "failed with " + this.failure;
        }
        return rounds + " rounds, " + less + " lost, " + more + " copied";
    }

    private void together(Round round) throws Exception {
        this.stepNanos = 0;
        this.execute.invoke(null, (Runnable) () -> {
            long start = System.nanoTime();
            try {
                round.async.run();
            } catch (Throwable e) {
                this.failure = e;
            } finally {
                this.stepNanos = Math.max(1, System.nanoTime() - start);
            }
        });
        long until = System.nanoTime() + this.random.nextLong(this.usualNanos * 3 / 2);
        while (System.nanoTime() < until) {
            Thread.onSpinWait();
        }
        round.main.run();
        long patience = System.nanoTime() + 20_000_000_000L;
        while (this.stepNanos == 0) {
            this.level.getChunkSource().pollTask();
            if (System.nanoTime() > patience) {
                throw new IllegalStateException("the other thread hangs");
            }
        }
        this.usualNanos = (this.usualNanos * 15 + Math.min(this.stepNanos, 2_000_000)) / 16;
    }

    // Drops ------------------------------------------------------------------------------------------------------------

    /** The last entity leaves a chunk section while another one appears in it. */
    private Round section() {
        Vec3 place = new Vec3(8.5, 200, 8.5);
        ItemEntity last = this.drop(place, new ItemStack(Items.DIAMOND));
        ItemEntity fresh = item(this.level, place, new ItemStack(Items.EMERALD));
        return new Round(() -> this.level.addFreshEntity(fresh), last::discard,
            () -> this.level.getEntitiesOfClass(ItemEntity.class, new AABB(place, place).inflate(1)).size(), 1);
    }

    /** An item is removed while it moves to another section. Nothing may stay behind. */
    private Round move() {
        Vec3 place = new Vec3(8.5, 200, 8.5);
        ItemEntity item = this.drop(place, new ItemStack(Items.DIAMOND));
        return new Round(item::discard, () -> item.setPos(place.x, 220, place.z),
            () -> this.level.getEntitiesOfClass(ItemEntity.class, new AABB(place, place.add(0, 20, 0)).inflate(1)).contains(item) ? 1 : 0, 0);
    }

    /** A fresh item joins an old one in the moment the old one would vanish. The stack has to be as young as the fresh one. */
    private Round age() throws ReflectiveOperationException {
        ItemEntity old = this.drop(PLACE, new ItemStack(Items.DIAMOND, 2));
        ItemEntity fresh = this.drop(PLACE, new ItemStack(Items.DIAMOND));
        Field age = field("age");
        age.setInt(old, this.random.nextBoolean() ? 5999 : 3000);
        return new Round(old::tick, () -> call(ItemEntity.class, "tryToMerge", fresh, old),
            () -> this.merged(3) == null || age.getInt(this.merged(3)) <= 1 ? this.count(Items.DIAMOND) == 1 ? 3 : this.count(Items.DIAMOND) : 0, 3);
    }

    /** The same for an item that nobody may pick up yet. */
    private Round delay() throws ReflectiveOperationException {
        ItemEntity ready = this.drop(PLACE, new ItemStack(Items.DIAMOND, 2));
        ItemEntity thrown = this.drop(PLACE, new ItemStack(Items.DIAMOND));
        Field delay = field("pickupDelay");
        delay.setInt(ready, 3);
        delay.setInt(thrown, 40);
        return new Round(ready::tick, () -> call(ItemEntity.class, "tryToMerge", thrown, ready),
            () -> this.merged(3) != null && delay.getInt(this.merged(3)) >= 39 ? 3 : 0, 3);
    }

    private static Field field(String name) throws ReflectiveOperationException {
        Field field = ItemEntity.class.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private ItemEntity merged(int size) {
        for (Entity entity : this.level.getAllEntities()) {
            if (entity instanceof ItemEntity item && !item.isRemoved() && item.getItem().getCount() == size) {
                return item;
            }
        }
        return null;
    }

    /** Many items lie in the same hopper, some of them tick on another thread. */
    private Round hopper() {
        this.level.setBlock(BLOCK, Blocks.HOPPER.defaultBlockState(), 2);
        List<ItemEntity> items = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            items.add(this.drop(PLACE.add(0, 0.7, 0), new ItemStack(i % 2 == 0 ? Items.DIAMOND : Items.GOLDEN_SWORD)));
        }
        Container hopper = (Container) this.level.getBlockEntity(BLOCK);
        return new Round(() -> items.subList(0, 10).forEach(ItemEntity::tick), () -> items.subList(10, 20).forEach(ItemEntity::tick), () -> {
            ((Touches.Holder) this.level).dropindex$touches().run();
            int found = this.count(Items.DIAMOND) + this.count(Items.GOLDEN_SWORD) + hopper.countItem(Items.DIAMOND) + hopper.countItem(Items.GOLDEN_SWORD);
            hopper.clearContent();
            return found;
        }, 20);
    }

    /** New XP is added to orbs that are just merging. */
    private Round orbs() {
        List<ExperienceOrb> orbs = this.spawnOrbs(80);
        return new Round(() -> this.award(40), () -> {
            for (ExperienceOrb orb : orbs.subList(0, 40)) {
                orb.tickCount = 1; // looks for others to merge with
                orb.tick();
            }
        }, this::xp, 120);
    }

    /** Two mobs die next to each other. */
    private Round awards() {
        this.spawnOrbs(40);
        return new Round(() -> this.award(100), () -> this.award(100), this::xp, 240);
    }

    private List<ExperienceOrb> spawnOrbs(int count) {
        List<ExperienceOrb> orbs = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            ExperienceOrb orb = new ExperienceOrb(this.level, PLACE, Vec3.ZERO, 1);
            orb.setDeltaMovement(Vec3.ZERO);
            orbs.add(orb);
            this.level.addFreshEntity(orb);
        }
        return orbs;
    }

    private void award(int count) {
        for (int i = 0; i < count; i++) {
            ExperienceOrb.award(this.level, PLACE, 1);
        }
    }

    private int xp() throws ReflectiveOperationException {
        Field count = ExperienceOrb.class.getDeclaredField("count");
        count.setAccessible(true);
        int xp = 0;
        for (Entity entity : this.level.getAllEntities()) {
            if (entity instanceof ExperienceOrb orb && !orb.isRemoved()) {
                xp += orb.getValue() * count.getInt(orb);
            }
        }
        return xp;
    }

    /** A piglin picks up nuggets that go through a portal. */
    private Round itemPortal() {
        List<ItemEntity> items = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            items.add(this.drop(PLACE, new ItemStack(Items.GOLD_NUGGET, 64)));
        }
        Mob piglin = this.mob(EntityTypes.PIGLIN);
        piglin.setCanPickUpLoot(true);
        return new Round(piglin::aiStep, () -> items.forEach(this::teleport), () -> this.count(Items.GOLD_NUGGET), 320);
    }

    /** Something with things in it is destroyed twice. */
    private Round boxHurt() {
        ItemEntity box = this.drop(PLACE, this.box());
        return new Round(() -> box.hurtServer(this.level, this.level.damageSources().lightningBolt(), 5),
            () -> box.hurtServer(this.level, this.level.damageSources().onFire(), 5), () -> this.count(Items.DIAMOND), 5);
    }

    private Round boxPickup() {
        ItemEntity box = this.drop(PLACE, this.box());
        Mob zombie = this.mob(EntityTypes.ZOMBIE);
        zombie.setCanPickUpLoot(true);
        return new Round(zombie::aiStep, () -> box.hurtServer(this.level, this.level.damageSources().onFire(), 5),
            () -> this.count(Items.DIAMOND) + 5 * this.count(Items.SHULKER_BOX.asItem()), 5);
    }

    private ItemStack box() {
        ItemStack box = new ItemStack(Items.SHULKER_BOX);
        box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND, 5))));
        return box;
    }

    /** Two villagers harvest the same plant. */
    private Round block() {
        this.level.setBlock(BLOCK, Blocks.PUMPKIN.defaultBlockState(), 2);
        return new Round(() -> this.level.destroyBlock(BLOCK, true), () -> this.level.destroyBlock(BLOCK, true),
            () -> this.count(Items.PUMPKIN), 1);
    }

    /** A creeper explodes where a mob is just breaking a block. It may also destroy the drop, as in vanilla. */
    private Round explosion() {
        this.level.setBlock(BLOCK, Blocks.PUMPKIN.defaultBlockState(), 2);
        return new Round(() -> this.level.explode(null, PLACE.x, PLACE.y, PLACE.z, 1, Level.ExplosionInteraction.BLOCK),
            () -> this.level.destroyBlock(BLOCK, true), () -> Math.max(1, this.count(Items.PUMPKIN)), 1);
    }

    /** Two foxes at the same glow berries. */
    private Round berries() throws ReflectiveOperationException {
        this.level.setBlock(BLOCK.above(), Blocks.STONE.defaultBlockState(), 2);
        this.level.setBlock(BLOCK, Blocks.CAVE_VINES.defaultBlockState().setValue(CaveVines.BERRIES, true), 2);
        return new Round(this.pick(), this.pick(), () -> this.count(Items.GLOW_BERRIES), 1);
    }

    private Step pick() throws ReflectiveOperationException {
        Goal goal = goal(this.mob(EntityTypes.FOX), "FoxEatBerriesGoal");
        Field target = MoveToBlockGoal.class.getDeclaredField("blockPos");
        target.setAccessible(true);
        target.set(goal, BLOCK);
        return () -> call(goal.getClass(), "onReachedTarget", goal);
    }

    // Mobs -------------------------------------------------------------------------------------------------------------

    private Round mobPortal() {
        Mob zombie = this.mob(EntityTypes.ZOMBIE);
        this.hold(zombie, new ItemStack(Items.DIAMOND));
        return new Round(() -> this.kill(zombie), () -> this.teleport(zombie), () -> this.count(Items.DIAMOND), 1);
    }

    private Round conversion() {
        Piglin piglin = (Piglin) this.mob(EntityTypes.PIGLIN);
        this.hold(piglin, new ItemStack(Items.DIAMOND));
        piglin.getInventory().addItem(new ItemStack(Items.DIAMOND, 64));
        return new Round(alive(piglin, () -> call(Piglin.class, "finishConversion", piglin, this.level)), () -> this.kill(piglin),
            () -> this.count(Items.DIAMOND), 65);
    }

    private Round fox() {
        Mob fox = this.mob(EntityTypes.FOX);
        fox.setCanPickUpLoot(true);
        this.hold(fox, new ItemStack(Items.DIAMOND));
        this.drop(PLACE, new ItemStack(Items.APPLE));
        return new Round(fox::aiStep, () -> this.kill(fox), () -> 100 * this.count(Items.DIAMOND) + this.count(Items.APPLE), 101);
    }

    private Round allay() throws ReflectiveOperationException {
        Allay allay = (Allay) this.mob(EntityTypes.ALLAY);
        allay.getInventory().addItem(new ItemStack(Items.DIAMOND, 64));
        Class<?> ai = Class.forName("net.minecraft.world.entity.animal.allay.AllayAi");
        return new Round(alive(allay, () -> {
            for (int i = 0; i < 20; i++) {
                call(ai, "throwItem", null, this.level, allay, PLACE);
            }
        }), () -> this.kill(allay), () -> this.count(Items.DIAMOND), 64);
    }

    private Round holder(EntityType<? extends Mob> type, String goal, boolean stop) throws ReflectiveOperationException {
        Mob mob = this.mob(type);
        this.hold(mob, new ItemStack(Items.DIAMOND));
        Goal play = goal(mob, goal);
        return new Round(alive(mob, stop ? play::stop : play::tick), () -> this.kill(mob), () -> this.count(Items.DIAMOND), 1);
    }

    private Round endermanPlace() throws ReflectiveOperationException {
        this.floor();
        Enderman enderman = (Enderman) this.mob(EntityTypes.ENDERMAN);
        enderman.setCarriedBlock(Blocks.PUMPKIN.defaultBlockState());
        Goal goal = goal(enderman, "EndermanLeaveBlockGoal");
        return new Round(() -> {
            for (int i = 0; i < 200 && enderman.getCarriedBlock() != null && enderman.isAlive(); i++) {
                goal.tick();
            }
        }, () -> this.kill(enderman), () -> this.pumpkins(), 1);
    }

    /** Two endermen put their blocks in the same place. The walls leave only one free. */
    private Round endermenPlace() throws ReflectiveOperationException {
        this.floor();
        for (BlockPos pos : BlockPos.betweenClosed(BLOCK.offset(-2, 0, -2), BLOCK.offset(2, 3, 2))) {
            if (!pos.equals(BLOCK)) {
                this.level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
            }
        }
        return new Round(this.place(), this.place(), this::pumpkins, 2);
    }

    /** Endermen only put blocks on something. */
    private void floor() {
        for (BlockPos pos : BlockPos.betweenClosed(BLOCK.offset(-3, -1, -3), BLOCK.offset(3, -1, 3))) {
            this.level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
        }
    }

    private Step place() throws ReflectiveOperationException {
        Enderman enderman = (Enderman) this.mob(EntityTypes.ENDERMAN);
        // not in the way of the other one's block
        enderman.setPos(PLACE.add(0.9, 0, 0.9));
        enderman.setCarriedBlock(Blocks.PUMPKIN.defaultBlockState());
        Goal goal = goal(enderman, "EndermanLeaveBlockGoal");
        return () -> {
            for (int i = 0; i < 100; i++) {
                goal.tick();
            }
        };
    }

    private Round endermanTake() throws ReflectiveOperationException {
        this.placePumpkins();
        Step take = this.take();
        Enderman enderman = this.taker;
        return new Round(take, () -> this.kill(enderman), this::pumpkins, 8);
    }

    private Round endermen() throws ReflectiveOperationException {
        this.placePumpkins();
        return new Round(this.take(), this.take(), this::pumpkins, 8);
    }

    private Enderman taker;

    private Step take() throws ReflectiveOperationException {
        Enderman enderman = (Enderman) this.mob(EntityTypes.ENDERMAN);
        this.taker = enderman;
        Goal goal = goal(enderman, "EndermanTakeBlockGoal");
        return () -> {
            for (int i = 0; i < 200 && enderman.getCarriedBlock() == null && enderman.isAlive(); i++) {
                goal.tick();
            }
        };
    }

    private void placePumpkins() {
        for (BlockPos pos : BlockPos.betweenClosed(BLOCK.offset(-1, 0, -1), BLOCK.offset(1, 0, 1))) {
            if (!pos.equals(BLOCK)) {
                this.level.setBlock(pos, Blocks.PUMPKIN.defaultBlockState(), 2);
            }
        }
    }

    private int pumpkins() {
        int found = this.count(Items.PUMPKIN);
        for (BlockPos pos : BlockPos.betweenClosed(BLOCK.offset(-5, -1, -5), BLOCK.offset(5, 5, 5))) {
            found += this.level.getBlockState(pos).is(Blocks.PUMPKIN) ? 1 : 0;
        }
        return found;
    }

    // Containers -------------------------------------------------------------------------------------------------------

    /** Two copper golems at the same double chest. */
    private Round golemChest() throws ReflectiveOperationException {
        this.chest(true);
        this.contents().setItem(0, new ItemStack(Items.DIAMOND, 64));
        this.contents().setItem(1, new ItemStack(Items.DIAMOND, 64));
        PathfinderMob one = (PathfinderMob) this.mob(EntityTypes.COPPER_GOLEM);
        PathfinderMob two = (PathfinderMob) this.mob(EntityTypes.COPPER_GOLEM);
        Container left = this.contents();
        Container right = this.contents();
        return new Round(() -> this.shuffle(one, left, 20), () -> this.shuffle(two, right, 20),
            () -> this.inChest() + this.count(Items.DIAMOND), 128);
    }

    /** A hopper minecart below the chest of a copper golem. */
    private Round golemMinecart() throws ReflectiveOperationException {
        this.chest(false);
        this.contents().setItem(0, new ItemStack(Items.DIAMOND, 64));
        this.contents().setItem(1, new ItemStack(Items.DIAMOND, 64));
        PathfinderMob golem = (PathfinderMob) this.mob(EntityTypes.COPPER_GOLEM);
        MinecartHopper cart = EntityTypes.HOPPER_MINECART.create(this.level, EntitySpawnReason.COMMAND);
        cart.setPos(PLACE.add(0, -1, 0));
        this.level.addFreshEntity(cart);
        Container chest = this.contents();
        return new Round(() -> this.shuffle(golem, chest, 20), () -> {
            for (int i = 0; i < 40; i++) {
                cart.suckInItems();
            }
        }, () -> {
            int found = this.inChest() + cart.countItem(Items.DIAMOND);
            cart.clearContent();
            return found + this.count(Items.DIAMOND);
        }, 128);
    }

    private Round golemPut() throws ReflectiveOperationException {
        this.chest(false);
        PathfinderMob golem = (PathfinderMob) this.mob(EntityTypes.COPPER_GOLEM);
        this.hold(golem, new ItemStack(Items.DIAMOND, 16));
        Container chest = this.contents();
        return new Round(alive(golem, () -> transport("putDownItem", golem, chest)), () -> this.kill(golem),
            () -> this.inChest() + this.count(Items.DIAMOND), 16);
    }

    private Round golemTake() throws ReflectiveOperationException {
        this.chest(false);
        this.contents().setItem(0, new ItemStack(Items.DIAMOND, 16));
        PathfinderMob golem = (PathfinderMob) this.mob(EntityTypes.COPPER_GOLEM);
        Container chest = this.contents();
        return new Round(alive(golem, () -> transport("pickUpItems", golem, chest)), () -> this.kill(golem),
            () -> this.inChest() + this.count(Items.DIAMOND), 16);
    }

    private void shuffle(PathfinderMob golem, Container chest, int times) throws ReflectiveOperationException {
        for (int i = 0; i < times; i++) {
            transport("pickUpItems", golem, chest);
            transport("putDownItem", golem, chest);
        }
    }

    private static void transport(String method, PathfinderMob golem, Container chest) throws ReflectiveOperationException {
        Constructor<?> constructor = TransportItemsBetweenContainers.class.getConstructors()[0];
        Object behavior = constructor.newInstance(1.0F, null, null, 8, 8, Map.of(), null, null);
        call(TransportItemsBetweenContainers.class, method, behavior, golem, chest);
    }

    private void chest(boolean both) {
        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH);
        this.level.setBlock(BLOCK, both ? chest.setValue(ChestBlock.TYPE, ChestType.LEFT) : chest, 2);
        if (both) {
            this.level.setBlock(BLOCK.east(), chest.setValue(ChestBlock.TYPE, ChestType.RIGHT), 2);
        }
    }

    private Container contents() {
        BlockState state = this.level.getBlockState(BLOCK);
        return ChestBlock.getContainer((ChestBlock) state.getBlock(), state, this.level, BLOCK, true);
    }

    private int inChest() {
        return this.contents().countItem(Items.DIAMOND);
    }

    // Things that break ------------------------------------------------------------------------------------------------

    private Round frame() {
        ItemFrame frame = new ItemFrame(this.level, BLOCK, Direction.UP);
        this.level.addFreshEntity(frame);
        frame.setItem(new ItemStack(Items.DIAMOND));
        return this.twice(frame, () -> 100 * this.count(Items.ITEM_FRAME) + this.count(Items.DIAMOND), 101);
    }

    private Round armorStand() {
        ArmorStand stand = EntityTypes.ARMOR_STAND.create(this.level, EntitySpawnReason.COMMAND);
        stand.setPos(PLACE);
        stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        this.level.addFreshEntity(stand);
        return this.twice(stand, () -> 100 * this.count(Items.ARMOR_STAND) + this.count(Items.DIAMOND_CHESTPLATE), 1);
    }

    private Round chestMinecart() {
        MinecartChest cart = EntityTypes.CHEST_MINECART.create(this.level, EntitySpawnReason.COMMAND);
        cart.setPos(PLACE);
        cart.setItem(0, new ItemStack(Items.DIAMOND, 5));
        this.level.addFreshEntity(cart);
        return this.twice(cart, () -> 100 * this.count(Items.CHEST_MINECART) + this.count(Items.DIAMOND), 105);
    }

    /** Two explosions. */
    private Round twice(Entity entity, Count count, int expected) {
        Step explosion = () -> entity.hurtServer(this.level, this.level.damageSources().explosion(null, null), 50);
        return new Round(explosion, explosion, count, expected);
    }

    // Helpers ----------------------------------------------------------------------------------------------------------

    private static ItemEntity item(ServerLevel level, Vec3 place, ItemStack stack) {
        ItemEntity item = new ItemEntity(level, place.x, place.y, place.z, stack);
        item.setDeltaMovement(Vec3.ZERO);
        return item;
    }

    private ItemEntity drop(Vec3 place, ItemStack stack) {
        ItemEntity item = item(this.level, place, stack);
        this.level.addFreshEntity(item);
        return item;
    }

    private Mob mob(EntityType<? extends Mob> type) {
        Mob mob = type.create(this.level, EntitySpawnReason.COMMAND);
        mob.setPos(PLACE);
        this.level.addFreshEntity(mob);
        return mob;
    }

    private void hold(Mob mob, ItemStack stack) {
        mob.setItemSlot(EquipmentSlot.MAINHAND, stack);
        mob.setGuaranteedDrop(EquipmentSlot.MAINHAND);
    }

    private void kill(LivingEntity mob) {
        if (mob.isAlive()) {
            mob.hurtServer((ServerLevel) mob.level(), mob.level().damageSources().genericKill(), Float.MAX_VALUE);
        }
    }

    private void teleport(Entity entity) {
        entity.teleport(new TeleportTransition(this.nether, PLACE.add(0, 180, 0), Vec3.ZERO, 0, 0, TeleportTransition.DO_NOTHING));
    }

    /** A mob that is dead when its turn comes does nothing. */
    private static Step alive(Mob mob, Step step) {
        return () -> {
            if (mob.isAlive()) {
                step.run();
            }
        };
    }

    private static Goal goal(Mob mob, String name) throws ReflectiveOperationException {
        Field selector = Mob.class.getDeclaredField("goalSelector");
        selector.setAccessible(true);
        for (WrappedGoal goal : ((GoalSelector) selector.get(mob)).getAvailableGoals()) {
            if (goal.getGoal().getClass().getSimpleName().equals(name)) {
                return goal.getGoal();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static void call(Class<?> owner, String name, Object self, Object... arguments) throws ReflectiveOperationException {
        for (Method method : owner.getDeclaredMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == arguments.length && !method.isBridge()) {
                method.setAccessible(true);
                method.invoke(self, arguments);
                return;
            }
        }
        throw new NoSuchMethodException(name);
    }

    /** Kills what is still alive, so that everything a mob carries is on the ground. */
    private int count(Item item) {
        int found = 0;
        for (ServerLevel where : List.of(this.level, this.nether)) {
            for (Entity entity : entities(where)) {
                if (entity instanceof Mob mob) {
                    this.kill(mob);
                }
            }
            for (Entity entity : entities(where)) {
                if (entity instanceof ItemEntity drop && !drop.isRemoved() && drop.getItem().is(item)) {
                    found += drop.getItem().getCount();
                }
            }
        }
        return found;
    }

    private static List<Entity> entities(ServerLevel level) {
        List<Entity> entities = new ArrayList<>();
        level.getAllEntities().forEach(entities::add);
        return entities;
    }

    private void clear() {
        for (BlockPos pos : BlockPos.betweenClosed(BLOCK.offset(-5, -1, -5), BLOCK.offset(5, 5, 5))) {
            if (this.level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
                chest.clearContent();
            }
            if (!this.level.getBlockState(pos).isAir()) {
                this.level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        for (ServerLevel where : List.of(this.level, this.nether)) {
            entities(where).forEach(Entity::discard);
        }
    }
}
