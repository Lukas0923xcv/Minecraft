package io.github.lukas0923xcv.crowdtest.mixin;

import io.github.lukas0923xcv.crowdtest.TickOrder;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Behaviours take random numbers from the level, and so do the chunks, which tick before the mobs. How many chunks
 * are ready by now depends on the start.
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/entity/EntityTickList;forEach(Ljava/util/function/Consumer;)V"))
    private void crowdtest$fixedSeed(CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;
        level.getRandom().setSeed(level.getGameTime());
        TickOrder.start();
    }
}
