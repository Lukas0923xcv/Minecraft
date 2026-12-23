package io.github.lukas0923xcv.mobcrowd.mixin;

import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla clears needsSync here. Body only sets it again for the first push after the motion was read. */
@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin {
    @Shadow
    @Final
    private Entity entity;

    @Inject(method = "sendChanges", at = @At("RETURN"))
    private void mobcrowd$storePushes(CallbackInfo ci) {
        this.entity.getDeltaMovement();
    }
}
