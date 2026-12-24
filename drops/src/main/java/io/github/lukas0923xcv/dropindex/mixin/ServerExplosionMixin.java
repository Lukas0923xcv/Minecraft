package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.dropindex.ManyCores;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** An explosion can hit a block that a mob is just breaking. */
@Mixin(ServerExplosion.class)
public abstract class ServerExplosionMixin {
    @WrapOperation(method = "interactWithBlocks", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;onExplosionHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/Explosion;Ljava/util/function/BiConsumer;)V"))
    private void dropindex$breakOnce(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion,
                                     BiConsumer<ItemStack, BlockPos> drops, Operation<Void> original) {
        ManyCores.atBlock(level, pos, () -> {
            original.call(ManyCores.ACTIVE ? level.getBlockState(pos) : state, level, pos, explosion, drops);
            return true;
        });
    }
}
