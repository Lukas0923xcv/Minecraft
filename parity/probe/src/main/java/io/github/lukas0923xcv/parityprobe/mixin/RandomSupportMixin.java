package io.github.lukas0923xcv.parityprobe.mixin;

import io.github.lukas0923xcv.parityprobe.Probe;
import net.minecraft.world.level.levelgen.RandomSupport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vanilla mixes the clock into random seeds. Here they come from a list that is the same in every run. */
@Mixin(RandomSupport.class)
public abstract class RandomSupportMixin {
    @Inject(method = "generateUniqueSeed", at = @At("HEAD"), cancellable = true)
    private static void parityprobe$fixedSeed(CallbackInfoReturnable<Long> cir) {
        if (Probe.fixedSeeds()) {
            cir.setReturnValue(Probe.nextSeed());
        }
    }
}
