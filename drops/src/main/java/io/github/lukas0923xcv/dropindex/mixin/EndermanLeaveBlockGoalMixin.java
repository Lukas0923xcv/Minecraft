package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import io.github.lukas0923xcv.dropindex.Fated;
import io.github.lukas0923xcv.dropindex.ManyCores;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Two endermen can put their blocks in the same place, and one can be killed while it does. */
@Mixin(targets = "net.minecraft.world.entity.monster.Enderman$EndermanLeaveBlockGoal")
public abstract class EndermanLeaveBlockGoalMixin {
    @Shadow
    @Final
    private Enderman enderman;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean dropindex$placeOnce(Level level, BlockPos pos, BlockState carried, Operation<Boolean> original,
                                        @Share("kept") LocalBooleanRef kept) {
        if (!ManyCores.ACTIVE) {
            return original.call(level, pos, carried);
        }
        kept.set(true);
        return ManyCores.atBlock(level, pos, () -> {
            if (!level.getBlockState(pos).isAir()) {
                return false;
            }
            synchronized (this.enderman) {
                kept.set(false);
                if (this.enderman.getCarriedBlock() == null || ((Fated) this.enderman).dropindex$hasDropped()) {
                    return false; // dead, the block is among its drops
                }
                this.enderman.setCarriedBlock(null);
            }
            return original.call(level, pos, carried);
        });
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/monster/Enderman;setCarriedBlock(Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private void dropindex$keep(Enderman enderman, BlockState none, Operation<Void> original, @Share("kept") LocalBooleanRef kept) {
        if (!kept.get()) {
            original.call(enderman, none);
        }
    }
}
