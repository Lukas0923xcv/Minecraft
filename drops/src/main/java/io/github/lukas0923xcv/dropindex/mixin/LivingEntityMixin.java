package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.dropindex.Fated;
import io.github.lukas0923xcv.dropindex.ManyCores;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;

/** See {@link MobMixin}. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @WrapMethod(method = "dropAllDeathLoot")
    private void dropindex$dropAll(ServerLevel level, DamageSource source, Operation<Void> original) {
        if (ManyCores.ACTIVE && (Object) this instanceof Mob) {
            synchronized (this) {
                if (((Fated) this).dropindex$dies()) {
                    original.call(level, source);
                }
            }
        } else {
            original.call(level, source);
        }
    }
}
