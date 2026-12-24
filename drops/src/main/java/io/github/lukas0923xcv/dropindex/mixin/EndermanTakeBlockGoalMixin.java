package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import io.github.lukas0923xcv.dropindex.Fated;
import io.github.lukas0923xcv.dropindex.ManyCores;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Two endermen can take the same block, and one can be killed while it takes one. */
@Mixin(targets = "net.minecraft.world.entity.monster.Enderman$EndermanTakeBlockGoal")
public abstract class EndermanTakeBlockGoalMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private boolean dropindex$takeOnce(Level level, BlockPos pos, boolean moved, Operation<Boolean> original,
                                       @Local(ordinal = 0) BlockState state, @Share("taken") LocalBooleanRef taken) {
        boolean removed = ManyCores.atBlock(level, pos,
            () -> (!ManyCores.ACTIVE || level.getBlockState(pos) == state) && original.call(level, pos, moved));
        taken.set(removed || !ManyCores.ACTIVE);
        return removed;
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/monster/Enderman;setCarriedBlock(Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private void dropindex$carryAlive(Enderman enderman, BlockState carried, Operation<Void> original, @Local(ordinal = 0) Level level,
                                      @Local(ordinal = 0) BlockPos pos, @Local(ordinal = 0) BlockState state,
                                      @Share("taken") LocalBooleanRef taken) {
        if (!taken.get()) {
            return;
        }
        synchronized (enderman) {
            if (!ManyCores.ACTIVE || !((Fated) enderman).dropindex$hasDropped()) {
                original.call(enderman, carried);
                return;
            }
        }
        level.setBlock(pos, state, Block.UPDATE_ALL); // it was dead before it took the block
    }
}
