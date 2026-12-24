package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.dropindex.Fated;
import io.github.lukas0923xcv.dropindex.ManyCores;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.fox.Fox;
import org.spongepowered.asm.mixin.Mixin;

/** A fox drops what it has in its mouth before the rest. See {@link MobMixin}. */
@Mixin(Fox.class)
public abstract class FoxMixin {
    @WrapMethod(method = "dropAllDeathLoot")
    private void dropindex$dropAll(ServerLevel level, DamageSource source, Operation<Void> original) {
        if (!ManyCores.ACTIVE) {
            original.call(level, source);
            return;
        }
        synchronized (this) {
            if (((Fated) this).dropindex$dies()) {
                original.call(level, source);
            }
        }
    }
}
