package io.github.lukas0923xcv.droptest.mixin;

import io.github.lukas0923xcv.droptest.DropTest;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Which XP orbs merge depends on their ids, so the test needs the same ids in every run. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "getNextEntityId", at = @At("HEAD"), cancellable = true)
    private void droptest$fixedId(CallbackInfoReturnable<Integer> cir) {
        if (DropTest.isServerThread()) {
            cir.setReturnValue(DropTest.nextId());
        }
    }
}
