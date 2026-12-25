package io.github.lukas0923xcv.mobcrowd.mixin;

import io.github.lukas0923xcv.mobcrowd.IndexedEntity;
import io.github.lukas0923xcv.mobcrowd.LivingState;
import java.util.List;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.SynchedEntityData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The only two places that store a value after an entity is built. */
@Mixin(SynchedEntityData.class)
public abstract class SynchedEntityDataMixin {
    @Shadow
    @Final
    private SyncedDataHolder entity;

    @Inject(method = "set(Lnet/minecraft/network/syncher/EntityDataAccessor;Ljava/lang/Object;Z)V", at = @At(value = "INVOKE",
        shift = At.Shift.AFTER, target = "Lnet/minecraft/network/syncher/SynchedEntityData$DataItem;setValue(Ljava/lang/Object;)V"))
    private void mobcrowd$onSet(EntityDataAccessor<?> accessor, Object value, boolean forceDirty, CallbackInfo ci) {
        this.mobcrowd$tell(accessor);
    }

    @Inject(method = "assignValues", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
        target = "Lnet/minecraft/network/syncher/SynchedEntityData;assignValue(Lnet/minecraft/network/syncher/SynchedEntityData$DataItem;Lnet/minecraft/network/syncher/SynchedEntityData$DataValue;)V"))
    private void mobcrowd$onAssign(List<SynchedEntityData.DataValue<?>> items, CallbackInfo ci) {
        this.mobcrowd$tell(null);
    }

    @Unique
    private void mobcrowd$tell(EntityDataAccessor<?> accessor) {
        if (this.entity instanceof IndexedEntity entity) {
            entity.mobcrowd$onAnyDataStored(accessor);
        }
        if (this.entity instanceof LivingState living) {
            living.mobcrowd$onDataStored(accessor);
        }
    }
}
