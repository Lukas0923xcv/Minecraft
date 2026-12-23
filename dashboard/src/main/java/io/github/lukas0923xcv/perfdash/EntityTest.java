package io.github.lukas0923xcv.perfdash;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

/** A fixed number of entities on glass floors. */
abstract class EntityTest extends AreaTest {
    private final List<Entity> entities = new ArrayList<>();

    EntityTest(CommandSourceStack source, int targetTps, int max) {
        super(source, targetTps, max);
    }

    abstract int perTick();

    /** The entity with this number, already at its place. */
    abstract Entity create(int index);

    @Override
    int count() {
        return entities.size();
    }

    @Override
    boolean add(int goal) {
        needFloors(goal);
        for (int i = 0; i < perTick() && entities.size() < goal; i++) {
            Entity entity = create(entities.size());
            if (entity == null) return false;
            entity.addTag(TAG);
            if (!level.addFreshEntity(entity)) return false;
            entities.add(entity);
        }
        return true;
    }

    @Override
    void trim(int goal) {
        while (entities.size() > goal) entities.removeLast().discard();
    }

    @Override
    String broken(int goal) {
        long alive = entities.stream().filter(e -> !e.isRemoved()).count();
        return alive >= goal * 0.95 ? null : String.format(Locale.ROOT, "Only %d of %d %s are left.", alive, goal, unit());
    }

    @Override
    void removeLoad() {
        entities.forEach(Entity::discard);
        entities.clear();
        super.removeLoad();
    }

    /** Villagers that walk around freely, each with a bed and a fletching table next to where it starts. */
    static final class Villagers extends EntityTest {
        private static final int CELL = 3;
        private static final int PER_ROW = (SIZE - 2) / CELL;

        Villagers(CommandSourceStack source, int targetTps, int max) {
            super(source, targetTps, max);
        }

        @Override
        String scenario() {
            return "villagers";
        }

        @Override
        String unit() {
            return "villagers";
        }

        @Override
        String singular() {
            return "villager";
        }

        @Override
        String description() {
            return "villagers with a bed and a work station each";
        }

        @Override
        int perTick() {
            return 20;
        }

        @Override
        int floorHeight() {
            return 4;
        }

        @Override
        int perFloor() {
            return PER_ROW * PER_ROW;
        }

        @Override
        void buildFloor(int floor) {
            glassFloor(floor, 3);
        }

        /** Villagers look for a bed and a job after they spawn; the first seconds show only that. */
        @Override
        int settleTicks() {
            return 200;
        }

        @Override
        boolean quickSteps() {
            return false;
        }

        @Override
        Entity create(int index) {
            int floor = index / perFloor();
            int x = 1 + index % PER_ROW * CELL;
            int z = 1 + index / PER_ROW % PER_ROW * CELL;
            var foot = BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH);
            site.place(at(floor, x, 1, z), foot.setValue(BedBlock.PART, BedPart.FOOT));
            site.place(at(floor, x, 1, z + 1), foot.setValue(BedBlock.PART, BedPart.HEAD));
            site.place(at(floor, x + 2, 1, z), Blocks.FLETCHING_TABLE.defaultBlockState());

            Villager villager = EntityTypes.VILLAGER.create(level, EntitySpawnReason.COMMAND);
            if (villager == null) return null;
            BlockPos pos = at(floor, x + 1, 1, z + 1);
            villager.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360, 0);
            villager.setPermanentlyInvulnerable(true);
            villager.setPersistenceRequired();
            return villager;
        }
    }

    /** Items that lie still and can't merge. */
    static final class LyingItems extends EntityTest {
        LyingItems(CommandSourceStack source, int targetTps, int max) {
            super(source, targetTps, max);
        }

        @Override
        String scenario() {
            return "items";
        }

        @Override
        String unit() {
            return "items";
        }

        @Override
        String singular() {
            return "item";
        }

        @Override
        String description() {
            return "golden swords on the floor that can't stack";
        }

        @Override
        int perTick() {
            return 400;
        }

        @Override
        int floorHeight() {
            return 3;
        }

        @Override
        int perFloor() {
            return 20000;
        }

        @Override
        void buildFloor(int floor) {
            glassFloor(floor, 2);
        }

        @Override
        Entity create(int index) {
            ItemEntity item = droppedItem(this, index / perFloor(), new ItemStack(Items.GOLDEN_SWORD));
            item.setUnlimitedLifetime(); // the test can take longer than the 5 minutes until they vanish
            return item;
        }
    }

    /** Orbs that can't merge, because each has another value. Each one looks for partners in the crowd again and again. */
    static final class Orbs extends EntityTest {
        Orbs(CommandSourceStack source, int targetTps, int max) {
            super(source, targetTps, max);
        }

        @Override
        String scenario() {
            return "orbs";
        }

        @Override
        String unit() {
            return "XP orbs";
        }

        @Override
        String singular() {
            return "XP orb";
        }

        @Override
        String description() {
            return "XP orbs of different values in a room of 11x11 blocks, so none of them merge";
        }

        @Override
        int perTick() {
            return 100;
        }

        @Override
        int floorHeight() {
            return 5;
        }

        @Override
        int perFloor() {
            return max;
        }

        @Override
        void buildFloor(int floor) {
            room(floor, 3);
        }

        @Override
        Entity create(int index) {
            Vec3 pos = inRoom(0, 1.5, 0.5);
            return new ExperienceOrb(level, pos.x, pos.y, pos.z, index + 1);
        }
    }

    /** Like the collecting floor of a farm: nuggets drop at a fixed rate, merge, and are taken away 5 seconds later. */
    static final class Drops extends AreaTest {
        private static final int LIFE_TICKS = 100;

        private record Drop(ItemEntity item, int tick) {
        }

        private final Deque<Drop> drops = new ArrayDeque<>();
        private int perSecond;
        private int ticks;

        Drops(CommandSourceStack source, int targetTps, int max) {
            super(source, targetTps, max);
        }

        @Override
        String scenario() {
            return "drops";
        }

        @Override
        String unit() {
            return "drops per second";
        }

        @Override
        String singular() {
            return "drop";
        }

        @Override
        String description() {
            return "gold nuggets that drop, merge and are collected after 5 seconds";
        }

        @Override
        int step() {
            return 20; // the same number every tick
        }

        @Override
        int floorHeight() {
            return 3;
        }

        @Override
        int perFloor() {
            return max;
        }

        @Override
        void buildFloor(int floor) {
            glassFloor(floor, 2);
        }

        /** Until as many are collected as dropped. */
        @Override
        int settleTicks() {
            return LIFE_TICKS + 40;
        }

        @Override
        boolean quickSteps() {
            return false;
        }

        @Override
        int count() {
            return perSecond;
        }

        @Override
        boolean add(int goal) {
            needFloors(goal);
            perSecond = goal;
            return true;
        }

        @Override
        void trim(int goal) {
            perSecond = goal;
        }

        @Override
        void beforeTick() {
            ticks++;
            while (!drops.isEmpty() && ticks - drops.peekFirst().tick >= LIFE_TICKS) drops.removeFirst().item.discard();
            for (int i = 0; i < perSecond / 20; i++) {
                ItemEntity item = droppedItem(this, 0, new ItemStack(Items.GOLD_NUGGET));
                item.addTag(TAG);
                if (level.addFreshEntity(item)) drops.addLast(new Drop(item, ticks));
            }
        }

        @Override
        void removeLoad() {
            perSecond = 0;
            drops.forEach(d -> d.item.discard());
            drops.clear();
            super.removeLoad();
        }
    }

    private static ItemEntity droppedItem(AreaTest test, int floor, ItemStack stack) {
        BlockPos corner = test.at(floor, 0, 1, 0);
        double reach = SIZE - 3; // half a block away from the walls
        return new ItemEntity(test.level, corner.getX() + 1.5 + test.random.nextDouble() * reach, corner.getY() + 0.5,
                corner.getZ() + 1.5 + test.random.nextDouble() * reach, stack);
    }
}
