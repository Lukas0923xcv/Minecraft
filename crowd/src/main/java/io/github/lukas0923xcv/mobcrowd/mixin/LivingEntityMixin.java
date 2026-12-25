package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.mobcrowd.Body;
import io.github.lukas0923xcv.mobcrowd.LivingState;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import io.github.lukas0923xcv.mobcrowd.Outfit;
import io.github.lukas0923xcv.mobcrowd.PushScope;
import io.github.lukas0923xcv.mobcrowd.Room;
import io.github.lukas0923xcv.mobcrowd.Viewer;
import java.lang.invoke.VarHandle;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements LivingState, Viewer {
    @Shadow
    @Final
    private static EntityDataAccessor<Float> DATA_HEALTH_ID;
    @Shadow
    @Final
    private static EntityDataAccessor<Optional<BlockPos>> SLEEPING_POS_ID;
    @Shadow
    @Final
    protected EntityEquipment equipment;
    @Unique
    private Room mobcrowd$room;
    /** The synched value, or NaN as long as nothing was stored there since the entity was built. */
    @Unique
    private float mobcrowd$health = Float.NaN;

    @Override
    public void mobcrowd$onDataStored(EntityDataAccessor<?> accessor) {
        if (accessor != null && accessor.id() != DATA_HEALTH_ID.id() && accessor.id() != SLEEPING_POS_ID.id()) {
            return;
        }
        if (accessor == null || accessor.id() == DATA_HEALTH_ID.id()) {
            float health;
            do { // see mobcrowd$onAnyDataStored in EntityMixin
                health = this.mobcrowd$readHealth();
                this.mobcrowd$health = health;
                VarHandle.fullFence();
            } while (Float.compare(health, this.mobcrowd$readHealth()) != 0);
        }
        Body.onStateChanged((Entity) (Object) this);
    }

    @Unique
    private float mobcrowd$readHealth() {
        return ((Entity) (Object) this).getEntityData().get(DATA_HEALTH_ID);
    }

    /** Whoever looks around asks every mob nearby whether it is alive, and the synched data is several objects away. */
    @WrapMethod(method = "getHealth")
    private float mobcrowd$getHealth(Operation<Float> original) {
        float health = this.mobcrowd$health;
        if (!MobCrowd.ENABLED || Float.isNaN(health)) {
            return original.call();
        }
        if (MobCrowd.VERIFY) {
            MobCrowd.verify((Entity) (Object) this, health == original.call());
        }
        return health;
    }

    /** The loop looks for mob heads and the like in every slot, for every mob that looks at this one. */
    @ModifyExpressionValue(method = "getVisibilityPercent", at = @At(value = "FIELD",
        target = "Lnet/minecraft/world/entity/EquipmentSlot;VALUES:Ljava/util/List;"))
    private List<EquipmentSlot> mobcrowd$slotsThatHide(List<EquipmentSlot> slots) {
        if (!MobCrowd.ENABLED || !((Outfit) this.equipment).mobcrowd$isPlain()) {
            return slots;
        }
        if (MobCrowd.VERIFY) {
            LivingEntity self = (LivingEntity) (Object) this;
            MobCrowd.verify(self, slots.stream().noneMatch(slot -> self.getItemBySlot(slot).has(DataComponents.MOB_VISIBILITY)));
        }
        return List.of();
    }

    @Override
    public boolean mobcrowd$readHasHealth() {
        return this.mobcrowd$readHealth() > 0.0F;
    }

    @Override
    public boolean mobcrowd$readSleeping() {
        return ((Entity) (Object) this).getEntityData().get(SLEEPING_POS_ID).isPresent();
    }

    @Override
    public void mobcrowd$setRoom(Room room) {
        this.mobcrowd$room = room;
    }

    @WrapMethod(method = "hasLineOfSight(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/ClipContext$Block;Lnet/minecraft/world/level/ClipContext$Fluid;D)Z")
    private boolean mobcrowd$hasLineOfSight(Entity target, ClipContext.Block blocks, ClipContext.Fluid fluids, double y, Operation<Boolean> original) {
        Room room = this.mobcrowd$room;
        if (room == null || blocks != ClipContext.Block.COLLIDER || fluids != ClipContext.Fluid.NONE) {
            return original.call(target, blocks, fluids, y);
        }
        int seen = room.look((LivingEntity) (Object) this, target, y);
        if (MobCrowd.VERIFY) {
            MobCrowd.verifySight((LivingEntity) (Object) this, target, seen, original.call(target, blocks, fluids, y));
        }
        return seen == Room.UNKNOWN ? original.call(target, blocks, fluids, y) : seen == Room.VISIBLE;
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
