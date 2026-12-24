package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.dropindex.Fated;
import io.github.lukas0923xcv.dropindex.ManyCores;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** A dolphin throws its toy. See {@link MobMixin}. */
@Mixin(targets = "net.minecraft.world.entity.animal.dolphin.Dolphin$ItemGoal")
public abstract class DolphinItemGoalMixin {
    @Shadow
    @Final
    Dolphin this$0;

    @WrapMethod(method = "dropItem")
    private boolean dropindex$dropAlive(Operation<Boolean> original) {
        if (!ManyCores.ACTIVE) {
            return original.call();
        }
        synchronized (this.this$0) {
            return !((Fated) this.this$0).dropindex$hasDropped() && original.call();
        }
    }
}
