package io.github.lukas0923xcv.exactmobs.mixin;

import io.github.lukas0923xcv.exactmobs.EntityState;
import io.github.lukas0923xcv.exactmobs.Hooks;
import io.github.lukas0923xcv.exactmobs.Rec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.SynchedEntityData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Health and sleeping are stored here. */
@Mixin(SynchedEntityData.class)
public abstract class SynchedEntityDataMixin {
    @Shadow
    @Final
    private SyncedDataHolder entity;

    @Inject(method = "set(Lnet/minecraft/network/syncher/EntityDataAccessor;Ljava/lang/Object;Z)V", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/network/syncher/SyncedDataHolder;onSyncedDataUpdated(Lnet/minecraft/network/syncher/EntityDataAccessor;)V"))
    private void exact$onChanged(EntityDataAccessor<?> accessor, Object value, boolean force, CallbackInfo ci) {
        if (this.entity instanceof EntityState state) {
            Rec rec = state.exact$rec();
            if (rec != null) {
                Hooks.changed(rec);
            }
        }
    }
}
