package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.dropindex.Touches;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** See {@link Touches}. */
@Mixin(Entity.class)
public abstract class ItemTouchMixin implements Touches.Toucher {
    @Shadow
    public abstract boolean isOnFire();

    @Shadow
    protected abstract void playEntityOnFireExtinguishedSound();

    @WrapOperation(method = "applyEffectsFromBlocks(Ljava/util/List;)V", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/Block;stepOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V"))
    private void dropindex$stepOn(Block block, Level level, BlockPos pos, BlockState state, Entity entity, Operation<Void> original) {
        if (!Touches.on(entity, pos, state)) {
            original.call(block, level, pos, state, entity);
        }
    }

    // The call is in a lambda whose name depends on the compiler
    @WrapOperation(method = "*", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;entityInside(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/InsideBlockEffectApplier;Z)V"))
    private void dropindex$inside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise,
                                  Operation<Void> original) {
        if (!Touches.inside(entity, pos, state, precise)) {
            original.call(state, level, pos, entity, effects, precise);
        }
    }

    @Override
    public void dropindex$touch(BlockPos pos, BlockState state, boolean precise) {
        Entity self = (Entity) (Object) this;
        boolean burned = this.isOnFire();
        InsideBlockEffectApplier.StepBasedCollector effects = new InsideBlockEffectApplier.StepBasedCollector();
        state.entityInside(self.level(), pos, self, effects, precise);
        effects.applyAndClear(self);
        if (burned && !this.isOnFire()) {
            this.playEntityOnFireExtinguishedSound();
        }
    }
}
