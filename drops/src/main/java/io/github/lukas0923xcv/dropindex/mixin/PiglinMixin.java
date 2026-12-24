package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.dropindex.Fated;
import io.github.lukas0923xcv.dropindex.ManyCores;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.piglin.Piglin;
import org.spongepowered.asm.mixin.Mixin;

/** A piglin that turns into a zombified one drops its inventory first. See {@link MobMixin}. */
@Mixin(Piglin.class)
public abstract class PiglinMixin {
    @WrapMethod(method = "finishConversion")
    private void dropindex$convertOnce(ServerLevel level, Operation<Void> original) {
        if (!ManyCores.ACTIVE) {
            original.call(level);
        } else if (((Fated) this).dropindex$leaves()) {
            try {
                original.call(level);
            } finally {
                ((Fated) this).dropindex$stays();
            }
        }
    }
}
