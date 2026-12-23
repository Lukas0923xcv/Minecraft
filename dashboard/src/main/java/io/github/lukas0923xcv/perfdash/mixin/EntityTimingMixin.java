package io.github.lukas0923xcv.perfdash.mixin;

import io.github.lukas0923xcv.perfdash.LagTimer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the lag finder time entities, on the server thread as well as on Async's threads, which call the same method.
 * Without a measurement this is two checks per entity.
 */
@Mixin(ServerLevel.class)
public abstract class EntityTimingMixin {
    @Inject(method = "tickNonPassenger", at = @At("HEAD"))
    private void perfdash$start(Entity entity, CallbackInfo ci) {
        LagTimer timer = LagTimer.active();
        if (timer != null) timer.entityStarts();
    }

    @Inject(method = "tickNonPassenger", at = @At("RETURN"))
    private void perfdash$stop(Entity entity, CallbackInfo ci) {
        LagTimer timer = LagTimer.active();
        if (timer != null) timer.entityEnds((ServerLevel) (Object) this, entity);
    }
}
