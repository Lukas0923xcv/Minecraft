package io.github.lukas0923xcv.exactmobs.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.exactmobs.EntityState;
import io.github.lukas0923xcv.exactmobs.Hooks;
import io.github.lukas0923xcv.exactmobs.Rec;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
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

    @Unique
    private boolean exact$expectNoBlock;
    @Shadow
    private EntityDimensions dimensions;

    @Shadow
    protected abstract AABB makeBoundingBox(Vec3 position);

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

    @WrapMethod(method = "collide")
    private Vec3 exact$collide(Vec3 movement, Operation<Vec3> original) {
        Rec rec = this.exact$rec;
        return rec == null ? original.call(movement) : Hooks.collide(rec, movement, original::call);
    }

    @WrapOperation(method = "checkSupportingBlock", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;findSupportingBlock(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/Optional;"))
    private Optional<BlockPos> exact$findSupportingBlock(Level level, Entity self, AABB box, Operation<Optional<BlockPos>> original) {
        Rec rec = this.exact$rec;
        return rec == null ? original.call(level, self, box)
            : Hooks.findSupportingBlock(rec, box, () -> original.call(level, self, box));
    }

    @WrapMethod(method = "isInWall")
    private boolean exact$isInWall(Operation<Boolean> original) {
        Rec rec = this.exact$rec;
        return rec == null ? original.call() : Hooks.isInWall(rec, this.dimensions.width(), original::call);
    }

    @WrapMethod(method = "checkInsideBlocks(Ljava/util/List;Lnet/minecraft/world/entity/InsideBlockEffectApplier$StepBasedCollector;)V")
    private void exact$checkInsideBlocks(List<?> movements, InsideBlockEffectApplier.StepBasedCollector effects, Operation<Void> original) {
        Rec rec = this.exact$rec;
        if (rec != null) {
            boolean air = true;
            for (int i = 0; i < movements.size() && air; i++) {
                MovementAccessor movement = (MovementAccessor) movements.get(i);
                air = Hooks.isInAir(rec, this.makeBoundingBox(movement.exact$from()), this.makeBoundingBox(movement.exact$to()));
            }
            if (air && !Hooks.isVerifying()) {
                return;
            }
            this.exact$expectNoBlock = air;
        }
        original.call(movements, effects);
        this.exact$expectNoBlock = false;
    }

    /** For the check: vanilla looks at a block that isn't air, although the shortcut said that there is none. */
    @Inject(method = "collidedWithFluid", at = @At("HEAD"))
    private void exact$onBlockFound(CallbackInfoReturnable<Boolean> cir) {
        if (this.exact$expectNoBlock) {
            Hooks.check(this.exact$rec, "blocks inside", false);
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
