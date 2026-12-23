package io.github.lukas0923xcv.parityprobe.mixin;

import io.github.lukas0923xcv.parityprobe.Probe;
import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
    @Inject(method = "tickChildren", at = @At("HEAD"))
    private void parityprobe$before(BooleanSupplier haveTime, CallbackInfo ci) {
        Probe.beforeTick((MinecraftServer) (Object) this);
    }

    @Inject(method = "tickChildren", at = @At("TAIL"))
    private void parityprobe$after(BooleanSupplier haveTime, CallbackInfo ci) {
        Probe.afterTick((MinecraftServer) (Object) this);
    }
}
