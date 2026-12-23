package io.github.lukas0923xcv.droptest.mixin;

import io.github.lukas0923xcv.droptest.DropTest;
import net.minecraft.world.level.levelgen.RandomSupport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vanilla mixes the clock into the random seed of every entity. The test needs the same seeds in every run. */
@Mixin(RandomSupport.class)
public abstract class RandomSupportMixin {
    @Inject(method = "generateUniqueSeed", at = @At("HEAD"), cancellable = true)
    private static void droptest$fixedSeed(CallbackInfoReturnable<Long> cir) {
        if (DropTest.isServerThread()) {
            cir.setReturnValue(DropTest.nextSeed());
        }
    }
}
