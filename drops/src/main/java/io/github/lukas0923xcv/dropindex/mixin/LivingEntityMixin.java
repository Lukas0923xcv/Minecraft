package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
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
        if ((Object) this instanceof Mob) {
            synchronized (this) {
                original.call(level, source);
            }
        } else {
            original.call(level, source);
        }
    }
}
