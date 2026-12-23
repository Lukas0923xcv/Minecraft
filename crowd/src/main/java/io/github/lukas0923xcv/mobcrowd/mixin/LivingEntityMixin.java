package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.mobcrowd.Body;
import io.github.lukas0923xcv.mobcrowd.LivingState;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import io.github.lukas0923xcv.mobcrowd.PushScope;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements LivingState {
    @Shadow
    @Final
    private static EntityDataAccessor<Float> DATA_HEALTH_ID;
    @Shadow
    @Final
    private static EntityDataAccessor<Optional<BlockPos>> SLEEPING_POS_ID;

    @Override
    public void mobcrowd$onDataStored(EntityDataAccessor<?> accessor) {
        if (accessor != null && accessor.id() != DATA_HEALTH_ID.id() && accessor.id() != SLEEPING_POS_ID.id()) {
            return;
        }
        Body.onStateChanged((Entity) (Object) this);
    }

    @Override
    public boolean mobcrowd$readHasHealth() {
        return ((Entity) (Object) this).getEntityData().get(DATA_HEALTH_ID) > 0.0F;
    }

    @Override
    public boolean mobcrowd$readSleeping() {
        return ((Entity) (Object) this).getEntityData().get(SLEEPING_POS_ID).isPresent();
    }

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

    /** The second loop is the one that pushes. The fast push takes its share, vanilla gets the rest. */
    @WrapOperation(method = "pushEntities", at = @At(value = "INVOKE", ordinal = 1,
        target = "Ljava/util/List;iterator()Ljava/util/Iterator;"))
    private Iterator<Entity> mobcrowd$pushAll(List<Entity> neighbours, Operation<Iterator<Entity>> original) {
        PushScope scope = PushScope.get();
        return scope.covers((Entity) (Object) this) ? scope.pushAll(neighbours) : original.call(neighbours);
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
