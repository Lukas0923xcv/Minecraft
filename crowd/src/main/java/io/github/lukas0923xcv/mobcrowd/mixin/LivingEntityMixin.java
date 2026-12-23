package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import io.github.lukas0923xcv.mobcrowd.PushScope;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @WrapMethod(method = "pushEntities")
    private void mobcrowd$pushEntities(Operation<Void> original) {
        if (!MobCrowd.ENABLED) {
            original.call();
            return;
        }
        PushScope scope = PushScope.get();
        scope.begin((Entity) (Object) this);
        try {
            original.call();
        } finally {
            scope.end();
        }
    }

    @WrapOperation(method = "pushEntities", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/LivingEntity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean mobcrowd$crammingDamage(LivingEntity self, ServerLevel level, DamageSource source, float damage, Operation<Boolean> original) {
        PushScope.get().distrust();
        return original.call(self, level, source, damage);
    }

    @WrapOperation(method = "pushEntities", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/LivingEntity;doPush(Lnet/minecraft/world/entity/Entity;)V"))
    private void mobcrowd$doPush(LivingEntity self, Entity neighbour, Operation<Void> original) {
        PushScope.get().beforePush(neighbour);
        original.call(self, neighbour);
    }

    @WrapOperation(method = "isPushable", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ServerLevel;isPositionEntityTicking(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean mobcrowd$isPositionEntityTicking(ServerLevel level, BlockPos pos, Operation<Boolean> original) {
        PushScope scope = PushScope.get();
        if (!scope.isActive()) {
            return original.call(level, pos);
        }
        int slot = PushScope.slot(pos);
        long chunk = PushScope.chunk(pos);
        return scope.knowsChunk(slot, chunk)
            ? scope.isChunkTicking(slot)
            : scope.rememberChunk(slot, chunk, original.call(level, pos));
    }
}
