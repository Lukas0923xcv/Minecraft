package io.github.lukas0923xcv.exactmobs.mixin;

import io.github.lukas0923xcv.exactmobs.EntityState;
import io.github.lukas0923xcv.exactmobs.Hooks;
import io.github.lukas0923xcv.exactmobs.Rec;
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
public abstract class EntityMixin implements EntityState {
    /** The JVM instruction that stores a field (ASM isn't on the compiler's class path). */
    @Unique
    private static final int PUTFIELD = 181;

    @Shadow
    private BlockState inBlockState;
    @Shadow
    private Vec3 deltaMovement;
    /** Only while the mobs of its level tick. */
    @Unique
    private Rec exact$rec;

    @Inject(method = "getDeltaMovement", at = @At("HEAD"))
    private void exact$beforeRead(CallbackInfoReturnable<Vec3> cir) {
        Rec rec = this.exact$rec;
        if (rec != null) {
            Hooks.motionNeeded(rec);
        }
    }

    /** Also before it is replaced: vanilla would have noticed the pushes in other ways, see Phase.store. */
    @Inject(method = "setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"))
    private void exact$beforeWrite(Vec3 motion, CallbackInfo ci) {
        Rec rec = this.exact$rec;
        if (rec != null) {
            Hooks.motionNeeded(rec);
        }
    }

    @Inject(method = {"setBoundingBox"}, at = @At("RETURN"))
    private void exact$onBoxChanged(AABB box, CallbackInfo ci) {
        Rec rec = this.exact$rec;
        if (rec != null) {
            Hooks.changed(rec);
        }
    }

    @Inject(method = "setPosRaw", at = @At(value = "FIELD", opcode = PUTFIELD, shift = At.Shift.AFTER,
        target = "Lnet/minecraft/world/entity/Entity;position:Lnet/minecraft/world/phys/Vec3;"))
    private void exact$onMoved(double x, double y, double z, CallbackInfo ci) {
        Rec rec = this.exact$rec;
        if (rec != null) {
            Hooks.changed(rec);
        }
    }

    @Inject(method = {"setPosRaw", "baseTick"}, at = @At(value = "FIELD", opcode = PUTFIELD,
        target = "Lnet/minecraft/world/entity/Entity;inBlockState:Lnet/minecraft/world/level/block/state/BlockState;"),
        require = 2)
    private void exact$beforeFeetForgotten(CallbackInfo ci) {
        Rec rec = this.exact$rec;
        if (rec != null) {
            Hooks.feetForgotten(rec);
        }
    }

    @Inject(method = {"setRemoved", "unsetRemoved"}, at = @At("RETURN"))
    private void exact$onRemovedChanged(CallbackInfo ci) {
        Rec rec = this.exact$rec;
        if (rec != null) {
            Hooks.changed(rec);
        }
    }

    @Inject(method = {"addPassenger", "removePassenger", "removeVehicle"}, at = @At("RETURN"))
    private void exact$onRidersChanged(CallbackInfo ci) {
        Rec rec = this.exact$rec;
        if (rec != null) {
            Hooks.changed(rec);
        }
    }

    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z", at = @At("RETURN"))
    private void exact$onVehicleEntered(CallbackInfoReturnable<Boolean> cir) {
        Rec rec = this.exact$rec;
        if (rec != null) {
            Hooks.changed(rec);
        }
    }

    @Override
    public Rec exact$rec() {
        return this.exact$rec;
    }

    @Override
    public void exact$setRec(Rec rec) {
        this.exact$rec = rec;
    }

    @Override
    public void exact$storeMotion(Vec3 motion) {
        this.deltaMovement = motion;
    }

    @Override
    public BlockState exact$feet() {
        return this.inBlockState;
    }

    @Override
    public void exact$setFeet(BlockState state) {
        this.inBlockState = state;
    }
}
