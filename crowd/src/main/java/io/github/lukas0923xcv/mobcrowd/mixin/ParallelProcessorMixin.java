package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import net.minecraft.world.entity.PortalProcessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Async ticks everything that has touched a portal on the server thread, because it may change dimensions. That can
 * only happen if it was inside the portal at its last move. Otherwise this tick just counts the time back.
 */
@Pseudo
@Mixin(targets = "com.axalotl.async.common.ParallelProcessor")
public abstract class ParallelProcessorMixin {
    @ModifyExpressionValue(method = "shouldTickSynchronously", at = @At(value = "FIELD",
        target = "Lnet/minecraft/world/entity/Entity;portalProcess:Lnet/minecraft/world/entity/PortalProcessor;"))
    private static PortalProcessor mobcrowd$onlyInside(PortalProcessor portal) {
        return portal != null && MobCrowd.ENABLED && !portal.isInsidePortalThisTick() ? null : portal;
    }
}
