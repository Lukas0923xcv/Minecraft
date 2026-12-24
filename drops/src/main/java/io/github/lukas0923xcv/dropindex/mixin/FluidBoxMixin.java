package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.dropindex.BlockMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class FluidBoxMixin {
    @WrapOperation(method = "collidedWithFluid", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/material/FluidState;getAABB(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/AABB;"))
    private AABB dropindex$fluidBox(FluidState state, BlockGetter level, BlockPos pos, Operation<AABB> original) {
        return state.isEmpty() ? original.call(state, level, pos) : BlockMemory.box(state, level, pos);
    }
}
