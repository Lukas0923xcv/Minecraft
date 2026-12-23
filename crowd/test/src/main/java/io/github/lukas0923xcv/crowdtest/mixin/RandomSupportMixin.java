package io.github.lukas0923xcv.crowdtest.mixin;

import io.github.lukas0923xcv.crowdtest.CrowdTest;
import net.minecraft.world.level.levelgen.RandomSupport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vanilla mixes the clock into every mob's random seed. The test needs the same seeds in every run. */
@Mixin(RandomSupport.class)
public abstract class RandomSupportMixin {
    @Inject(method = "generateUniqueSeed", at = @At("HEAD"), cancellable = true)
    private static void crowdtest$fixedSeed(CallbackInfoReturnable<Long> cir) {
        if (CrowdTest.isServerThread()) {
            cir.setReturnValue(CrowdTest.nextSeed());
        }
    }
}
