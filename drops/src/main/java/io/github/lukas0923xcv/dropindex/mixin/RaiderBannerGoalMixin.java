package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.dropindex.Fated;
import io.github.lukas0923xcv.dropindex.ManyCores;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.raid.Raider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Raiders pick up the banner of their leader outside of the usual place. See {@link MobMixin}. */
@Mixin(Raider.ObtainRaidLeaderBannerGoal.class)
public abstract class RaiderBannerGoalMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/raid/Raider;pickUpItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/item/ItemEntity;)V"))
    private void dropindex$pickUpAlive(Raider raider, ServerLevel level, ItemEntity banner, Operation<Void> original) {
        if (!ManyCores.ACTIVE) {
            original.call(raider, level, banner);
            return;
        }
        synchronized (raider) {
            if (!((Fated) raider).dropindex$hasDropped()) {
                original.call(raider, level, banner);
            }
        }
    }
}
