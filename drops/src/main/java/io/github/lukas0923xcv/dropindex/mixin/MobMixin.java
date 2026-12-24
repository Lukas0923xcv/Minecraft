package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * With Async, a player can kill a mob while the mob's own tick picks up items on another thread. What the mob takes
 * after its inventory has been dropped is gone, so a pickup is either over before the drop or doesn't happen.
 */
@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity {
    private MobMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/Mob;pickUpItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/item/ItemEntity;)V"))
    private void dropindex$pickUpAlive(Mob mob, ServerLevel level, ItemEntity item, Operation<Void> original) {
        // Same lock as in LivingEntityMixin
        synchronized (this) {
            if (this.isAlive() && !this.dead) {
                original.call(mob, level, item);
            }
        }
    }
}
