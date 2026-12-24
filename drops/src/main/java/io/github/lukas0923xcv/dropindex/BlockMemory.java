package io.github.lukas0923xcv.dropindex;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * What one thread worked out about the fluid at a place. Every drop in a water stream asks twice per tick how high the
 * water is around it and where it flows, and vanilla looks at up to nine blocks for each answer. In a stream that
 * carries thousands of drops it's the same few hundred places over and over.
 *
 * <p>Everything is forgotten as soon as any block changes anywhere, and at every tick of a level.
 */
public final class BlockMemory {
    private static final int SIZE = 4096;
    private static final ThreadLocal<BlockMemory> CURRENT = ThreadLocal.withInitial(BlockMemory::new);
    /** Counts the changes of blocks in all levels. */
    private static final AtomicInteger CHANGES = new AtomicInteger();

    private final long[] places = new long[SIZE];
    private final Fluid[] fluids = new Fluid[SIZE];
    private Object level;
    private int changes;

    /** The answers for one place. Those that nobody has asked for yet are null or NaN. */
    private static final class Fluid {
        final FluidState state;
        float height = Float.NaN;
        Vec3 flow;
        AABB box;
        boolean hasBox;

        Fluid(FluidState state) {
            this.state = state;
        }
    }

    /** Has to be called after the change, so that nobody remembers the old block under the new number. */
    public static void onBlocksChanged() {
        CHANGES.incrementAndGet();
    }

    public static FluidState state(BlockGetter level, BlockPos pos) {
        Fluid fluid = find(level, pos);
        return fluid == null ? level.getFluidState(pos) : fluid.state;
    }

    public static float height(FluidState state, BlockGetter level, BlockPos pos) {
        Fluid fluid = find(level, pos);
        if (fluid == null || fluid.state != state) {
            return state.getHeight(level, pos);
        }
        if (Float.isNaN(fluid.height)) {
            fluid.height = state.getHeight(level, pos);
        }
        return fluid.height;
    }

    public static Vec3 flow(FluidState state, BlockGetter level, BlockPos pos) {
        Fluid fluid = find(level, pos);
        if (fluid == null || fluid.state != state) {
            return state.getFlow(level, pos);
        }
        if (fluid.flow == null) {
            fluid.flow = state.getFlow(level, pos);
        }
        return fluid.flow;
    }

    public static AABB box(FluidState state, BlockGetter level, BlockPos pos) {
        Fluid fluid = find(level, pos);
        if (fluid == null || fluid.state != state) {
            return state.getAABB(level, pos);
        }
        if (!fluid.hasBox) {
            fluid.box = state.getAABB(level, pos);
            fluid.hasBox = true;
        }
        return fluid.box;
    }

    /** @return null if this isn't the world of a server */
    private static Fluid find(BlockGetter level, BlockPos pos) {
        if (!DropMerge.ENABLED || !(level instanceof ServerLevel)) {
            return null;
        }
        BlockMemory memory = CURRENT.get();
        // read before the block: if it changes meanwhile, the next question finds a new number
        int changes = CHANGES.get();
        if (memory.level != level || memory.changes != changes) {
            memory.level = level;
            memory.changes = changes;
            Arrays.fill(memory.fluids, null);
        }
        long place = pos.asLong();
        // streams are a few blocks wide and long in one direction, so neighbours never share a slot
        int slot = pos.getX() & 15 | (pos.getZ() & 15) << 4 | (pos.getY() & 15) << 8;
        Fluid fluid = memory.fluids[slot];
        if (fluid == null || memory.places[slot] != place) {
            fluid = new Fluid(level.getFluidState(pos));
            memory.places[slot] = place;
            memory.fluids[slot] = fluid;
        }
        return fluid;
    }
}
