package io.github.lukas0923xcv.crowdtest.mixin;

import io.github.lukas0923xcv.crowdtest.TickOrder;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void crowdtest$order(CallbackInfo ci) {
        TickOrder.mob();
    }
}
