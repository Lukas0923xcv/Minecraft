package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.lukas0923xcv.mobcrowd.Body;
import io.github.lukas0923xcv.mobcrowd.IndexedEntity;
import io.github.lukas0923xcv.mobcrowd.PushScope;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin implements IndexedEntity {
    /** The JVM instruction that stores a field (ASM isn't on the compiler's class path). */
    @Unique
    private static final int PUTFIELD = 181;

    @Shadow
    private BlockState inBlockState;
    @Shadow
    private Vec3 deltaMovement;
    @Unique
    private volatile Body mobcrowd$body;
    @Unique
    private boolean mobcrowd$isPositionSet;

    @Inject(method = "setBoundingBox", at = @At("RETURN"))
    private void mobcrowd$onBoxChanged(AABB box, CallbackInfo ci) {
        this.mobcrowd$isPositionSet = false;
        Body.onMoved((Entity) (Object) this);
    }

    /** It sets the position and then the box, and between the two they don't match. */
    @Inject(method = "setPos(DDD)V", at = @At("HEAD"))
    private void mobcrowd$beforePositionAndBox(double x, double y, double z, CallbackInfo ci) {
        this.mobcrowd$isPositionSet = true;
    }

    @Inject(method = "setPosRaw", at = @At(value = "FIELD", opcode = PUTFIELD, shift = At.Shift.AFTER,
        target = "Lnet/minecraft/world/entity/Entity;position:Lnet/minecraft/world/phys/Vec3;"))
    private void mobcrowd$onPositionChanged(double x, double y, double z, CallbackInfo ci) {
        if (!this.mobcrowd$isPositionSet) {
            Body.onMoved((Entity) (Object) this);
        }
    }

    @Inject(method = {"setPosRaw", "baseTick"}, at = @At(value = "FIELD", opcode = PUTFIELD, shift = At.Shift.AFTER,
        target = "Lnet/minecraft/world/entity/Entity;inBlockState:Lnet/minecraft/world/level/block/state/BlockState;"),
        require = 2)
    private void mobcrowd$onBlockForgotten(CallbackInfo ci) {
        Body.onStateChanged((Entity) (Object) this);
    }

    @Inject(method = "getInBlockState", at = @At(value = "FIELD", opcode = PUTFIELD, shift = At.Shift.AFTER,
        target = "Lnet/minecraft/world/entity/Entity;inBlockState:Lnet/minecraft/world/level/block/state/BlockState;"))
    private void mobcrowd$onBlockLookedUp(CallbackInfoReturnable<BlockState> cir) {
        Body.onStateChanged((Entity) (Object) this);
    }

    @Inject(method = {"setRemoved", "unsetRemoved"}, at = @At(value = "FIELD", opcode = PUTFIELD, shift = At.Shift.AFTER,
        target = "Lnet/minecraft/world/entity/Entity;removalReason:Lnet/minecraft/world/entity/Entity$RemovalReason;"), require = 2)
    private void mobcrowd$onRemovedChanged(CallbackInfo ci) {
        Body.onStateChanged((Entity) (Object) this);
    }

    @Inject(method = {"addPassenger", "removePassenger"}, at = @At(value = "FIELD", opcode = PUTFIELD,
        shift = At.Shift.AFTER, target = "Lnet/minecraft/world/entity/Entity;passengers:Lcom/google/common/collect/ImmutableList;"),
        require = 4)
    private void mobcrowd$onPassengersChanged(CallbackInfo ci) {
        Body.onStateChanged((Entity) (Object) this);
    }

    @Inject(method = "removeVehicle", at = @At(value = "FIELD", opcode = PUTFIELD, shift = At.Shift.AFTER,
        target = "Lnet/minecraft/world/entity/Entity;vehicle:Lnet/minecraft/world/entity/Entity;"))
    private void mobcrowd$onVehicleLeft(CallbackInfo ci) {
        Body.onStateChanged((Entity) (Object) this);
    }

    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z", at = @At(value = "FIELD", opcode = PUTFIELD,
        shift = At.Shift.AFTER, target = "Lnet/minecraft/world/entity/Entity;vehicle:Lnet/minecraft/world/entity/Entity;"))
    private void mobcrowd$onVehicleEntered(CallbackInfoReturnable<Boolean> cir) {
        Body.onStateChanged((Entity) (Object) this);
    }

    @Inject(method = "getDeltaMovement", at = @At("HEAD"))
    private void mobcrowd$storePushes(CallbackInfoReturnable<Vec3> cir) {
        Body body = this.mobcrowd$body;
        if (body != null) {
            Vec3 sum = body.motion();
            if (sum != null) {
                this.deltaMovement = sum;
                body.onMotionStored();
            }
        }
    }

    /** Vanilla ignores a motion that isn't finite, so the pushes are only dropped when it stores one. */
    @Inject(method = "setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V", at = @At(value = "FIELD", opcode = PUTFIELD,
        shift = At.Shift.AFTER, target = "Lnet/minecraft/world/entity/Entity;deltaMovement:Lnet/minecraft/world/phys/Vec3;"))
    private void mobcrowd$dropPushes(Vec3 motion, CallbackInfo ci) {
        Body body = this.mobcrowd$body;
        if (body != null) {
            body.onMotionStored();
        }
    }

    /** In {@code neighbour.push(pusher)}: the neighbour was found because it is pushable. */
    @WrapOperation(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", ordinal = 0,
        target = "Lnet/minecraft/world/entity/Entity;isPushable()Z"))
    private boolean mobcrowd$isNeighbourPushable(Entity neighbour, Operation<Boolean> original, @Local(argsOnly = true) Entity pusher) {
        return PushScope.get().covers(pusher) || original.call(neighbour);
    }

    @WrapOperation(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", ordinal = 1,
        target = "Lnet/minecraft/world/entity/Entity;isPushable()Z"))
    private boolean mobcrowd$isPusherPushable(Entity pusher, Operation<Boolean> original) {
        PushScope scope = PushScope.get();
        return scope.covers(pusher) ? scope.isPusherPushable() : original.call(pusher);
    }

    @Override
    public BlockState mobcrowd$knownBlock() {
        return this.inBlockState;
    }

    @Override
    public Vec3 mobcrowd$storedMotion() {
        return this.deltaMovement;
    }

    @Override
    public Body mobcrowd$body() {
        return this.mobcrowd$body;
    }

    @Override
    public void mobcrowd$setBody(Body body) {
        this.mobcrowd$body = body;
    }
}
