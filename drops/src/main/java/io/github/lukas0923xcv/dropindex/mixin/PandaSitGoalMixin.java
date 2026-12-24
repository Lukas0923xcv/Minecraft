package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.dropindex.Fated;
import io.github.lukas0923xcv.dropindex.ManyCores;
import net.minecraft.world.entity.animal.panda.Panda;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** A panda drops its bamboo when it gets up. See {@link MobMixin}. */
@Mixin(targets = "net.minecraft.world.entity.animal.panda.Panda$PandaSitGoal")
public abstract class PandaSitGoalMixin {
    @Shadow
    @Final
    Panda this$0;

    @WrapMethod(method = "stop")
    private void dropindex$dropAlive(Operation<Void> original) {
        if (!ManyCores.ACTIVE) {
            original.call();
            return;
        }
        synchronized (this.this$0) {
            if (!((Fated) this.this$0).dropindex$hasDropped()) {
                original.call();
            }
        }
    }
}
