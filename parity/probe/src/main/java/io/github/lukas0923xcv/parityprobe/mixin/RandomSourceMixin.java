package io.github.lukas0923xcv.parityprobe.mixin;

import io.github.lukas0923xcv.parityprobe.Probe;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RandomSource.class)
public interface RandomSourceMixin {
    @Inject(method = "createThreadLocalInstance()Lnet/minecraft/util/RandomSource;", at = @At("HEAD"), cancellable = true)
    private static void parityprobe$fixedSeed(CallbackInfoReturnable<RandomSource> cir) {
        if (Probe.fixedSeeds()) {
            cir.setReturnValue(RandomSource.createThreadLocalInstance(Probe.nextSeed()));
        }
    }
}
