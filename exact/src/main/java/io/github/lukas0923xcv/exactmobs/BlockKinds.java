package io.github.lukas0923xcv.exactmobs;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** What a mob can bump into at a block, as far as the shortcuts have to know. */
public final class BlockKinds {
    public static final byte UNKNOWN = 0;
    public static final byte AIR = 1;
    /** Not air, but nothing collides with it. */
    public static final byte PASSABLE = 2;
    /** Exactly {@code Shapes.block()}, for everybody and everywhere. */
    public static final byte CUBE = 3;
    public static final byte OTHER = 4;

    /** Whether the collision shape of the block class is the same for every entity. */
    private static final ClassValue<Boolean> PLAIN_SHAPE = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return Kinds.declaredIn(type, "getCollisionShape", BlockState.class, BlockGetter.class, BlockPos.class,
                CollisionContext.class) == BlockBehaviour.class;
        }
    };

    private BlockKinds() {
    }

    public static byte of(BlockState state) {
        if (state.isAir()) {
            return AIR;
        }
        if (state.getBlock().hasDynamicShape() || state.hasLargeCollisionShape() || !PLAIN_SHAPE.get(state.getBlock().getClass())) {
            return OTHER;
        }
        VoxelShape shape = state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        return shape == Shapes.block() ? CUBE : shape.isEmpty() ? PASSABLE : OTHER;
    }
}
