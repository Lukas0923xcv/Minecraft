package io.github.lukas0923xcv.perfdash;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

import java.util.Locale;

/** Many copies of one small machine made of blocks. They run on the main thread. */
abstract class BlockTest extends AreaTest {
    private int machines;

    BlockTest(CommandSourceStack source, int targetTps, int max) {
        super(source, targetTps, max);
    }

    abstract int perTick();

    abstract void buildMachine(int index);

    abstract boolean works(int index);

    @Override
    int count() {
        return machines * step();
    }

    @Override
    boolean add(int goal) {
        needFloors(goal);
        // Spread over ticks, so the machines don't all switch in the same one.
        for (int i = 0; i < perTick() && count() < goal; i++) buildMachine(machines++);
        return true;
    }

    @Override
    void trim(int goal) {
        throw new IllegalStateException("more machines than wanted");
    }

    @Override
    String broken(int goal) {
        int working = 0;
        for (int i = 0; i < machines; i++) {
            if (works(i)) working++;
        }
        return working >= machines * 0.95 ? null
                : String.format(Locale.ROOT, "Only %d of %d %s are running.", working * step(), goal, unit());
    }

    @Override
    void removeLoad() {
        machines = 0;
        super.removeLoad();
    }

    /** Rings of 16 hoppers in which items go round forever, so no hopper falls asleep. */
    static final class Hoppers extends BlockTest {
        private static final int LENGTH = 8;
        private static final int PER_FLOOR = SIZE / LENGTH * (SIZE / 2);

        Hoppers(CommandSourceStack source, int targetTps, int max) {
            super(source, targetTps, max);
        }

        @Override
        String scenario() {
            return "hoppers";
        }

        @Override
        String unit() {
            return "hoppers";
        }

        @Override
        String singular() {
            return "hopper";
        }

        @Override
        String description() {
            return "hoppers in rings of 16 that pass items on";
        }

        @Override
        int step() {
            return 2 * LENGTH;
        }

        @Override
        int firstStep() {
            return 160;
        }

        @Override
        int perTick() {
            return 25;
        }

        @Override
        int floorHeight() {
            return 2; // a hopper right above another one would be emptied by it
        }

        @Override
        int perFloor() {
            return PER_FLOOR * step();
        }

        @Override
        void buildFloor(int floor) {
        }

        private BlockPos pos(int index, int x, int z) {
            int onFloor = index % PER_FLOOR;
            return at(index / PER_FLOOR, onFloor % (SIZE / LENGTH) * LENGTH + x, 0, onFloor / (SIZE / LENGTH) * 2 + z);
        }

        @Override
        void buildMachine(int index) {
            for (int x = 0; x < LENGTH; x++) {
                hopper(pos(index, x, 0), x == LENGTH - 1 ? Direction.SOUTH : Direction.EAST);
                hopper(pos(index, x, 1), x == 0 ? Direction.NORTH : Direction.WEST);
            }
        }

        private void hopper(BlockPos pos, Direction to) {
            site.place(pos, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, to));
            if (level.getBlockEntity(pos) instanceof HopperBlockEntity hopper) hopper.setItem(0, new ItemStack(Items.COBBLESTONE, 16));
        }

        @Override
        boolean works(int index) {
            return level.getBlockEntity(pos(index, 0, 0)) instanceof HopperBlockEntity hopper && !hopper.isEmpty();
        }
    }

    /** Two repeaters in a ring of redstone dust; each one switches on and off every 16 ticks. */
    static final class Clocks extends BlockTest {
        private static final int WIDTH = 4;
        private static final int DEPTH = 3;
        private static final int PER_FLOOR = SIZE / WIDTH * (SIZE / DEPTH);

        Clocks(CommandSourceStack source, int targetTps, int max) {
            super(source, targetTps, max);
        }

        @Override
        String scenario() {
            return "redstone";
        }

        @Override
        String unit() {
            return "redstone clocks";
        }

        @Override
        String singular() {
            return "redstone clock";
        }

        @Override
        String description() {
            return "clocks of two repeaters and four dust";
        }

        @Override
        int perTick() {
            return 50;
        }

        @Override
        int floorHeight() {
            return 2;
        }

        @Override
        int perFloor() {
            return PER_FLOOR;
        }

        @Override
        void buildFloor(int floor) {
            glassFloor(floor, 0);
        }

        private BlockPos pos(int index, int x, int z) {
            int onFloor = index % PER_FLOOR;
            return at(index / PER_FLOOR, onFloor % (SIZE / WIDTH) * WIDTH + x, 1, onFloor / (SIZE / WIDTH) * DEPTH + z);
        }

        @Override
        void buildMachine(int index) {
            BlockState dust = Blocks.REDSTONE_WIRE.defaultBlockState();
            site.place(pos(index, 0, 0), dust.setValue(RedstoneWireBlock.EAST, RedstoneSide.SIDE).setValue(RedstoneWireBlock.SOUTH, RedstoneSide.SIDE));
            site.place(pos(index, 2, 0), dust.setValue(RedstoneWireBlock.WEST, RedstoneSide.SIDE).setValue(RedstoneWireBlock.SOUTH, RedstoneSide.SIDE));
            site.place(pos(index, 0, 1), dust.setValue(RedstoneWireBlock.EAST, RedstoneSide.SIDE).setValue(RedstoneWireBlock.NORTH, RedstoneSide.SIDE));
            site.place(pos(index, 2, 1), dust.setValue(RedstoneWireBlock.WEST, RedstoneSide.SIDE).setValue(RedstoneWireBlock.NORTH, RedstoneSide.SIDE));
            // a repeater's FACING is the side its signal comes from
            BlockState repeater = Blocks.REPEATER.defaultBlockState().setValue(RepeaterBlock.DELAY, 4);
            site.place(pos(index, 1, 1), repeater.setValue(RepeaterBlock.FACING, Direction.EAST));
            BlockPos first = pos(index, 1, 0);
            level.setBlock(first, repeater.setValue(RepeaterBlock.FACING, Direction.WEST).setValue(RepeaterBlock.POWERED, true), Block.UPDATE_ALL);
            level.scheduleTick(first, Blocks.REPEATER, 8);
        }

        /** The pulse is always in exactly one of the two. */
        @Override
        boolean works(int index) {
            BlockState first = level.getBlockState(pos(index, 1, 0));
            BlockState second = level.getBlockState(pos(index, 1, 1));
            return first.is(Blocks.REPEATER) && second.is(Blocks.REPEATER)
                    && first.getValue(RepeaterBlock.POWERED) != second.getValue(RepeaterBlock.POWERED);
        }
    }
}
