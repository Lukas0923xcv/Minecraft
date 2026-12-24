package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.dropindex.Fated;
import io.github.lukas0923xcv.dropindex.ManyCores;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.allay.AllayAi;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

/** An allay throws one item after the other to its player. See {@link MobMixin}. */
@Mixin(AllayAi.class)
public abstract class AllayAiMixin {
    @WrapMethod(method = "throwItem")
    private static void dropindex$throwAlive(ServerLevel level, Allay allay, Vec3 target, Operation<Void> original) {
        if (!ManyCores.ACTIVE) {
            original.call(level, allay, target);
            return;
        }
        synchronized (allay) {
            if (!((Fated) allay).dropindex$hasDropped()) {
                original.call(level, allay, target);
            }
        }
    }
}
