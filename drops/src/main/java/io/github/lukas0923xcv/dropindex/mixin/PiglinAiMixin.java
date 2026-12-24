package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import org.spongepowered.asm.mixin.Mixin;

/** A piglin puts away the gold in its hand when it has looked at it long enough or gets hit. See {@link MobMixin}. */
@Mixin(PiglinAi.class)
public abstract class PiglinAiMixin {
    @WrapMethod(method = "stopHoldingOffHandItem")
    private static void dropindex$putAway(ServerLevel level, Piglin piglin, boolean barter, Operation<Void> original) {
        synchronized (piglin) {
            original.call(level, piglin, barter);
        }
    }
}
