package io.github.lukas0923xcv.perfdash.mixin;

import io.github.lukas0923xcv.perfdash.LoadTestHooks;
import net.minecraft.server.dedicated.DedicatedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A test from the console also runs with nobody online: pause-when-empty-seconds waits until it is over. */
@Mixin(DedicatedServer.class)
abstract class DedicatedServerMixin {
    @Inject(method = "pauseWhenEmptySeconds", at = @At("HEAD"), cancellable = true)
    private void perfdash$dontPause(CallbackInfoReturnable<Integer> cir) {
        if (LoadTestHooks.running()) cir.setReturnValue(0);
    }
}
