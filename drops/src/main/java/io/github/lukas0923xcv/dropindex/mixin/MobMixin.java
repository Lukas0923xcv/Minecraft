package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.dropindex.DropSearch;
import io.github.lukas0923xcv.dropindex.Fated;
import io.github.lukas0923xcv.dropindex.ManyCores;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * With Async, a player can kill a mob while the mob's own tick picks up items on another thread. What the mob takes
 * after its inventory has been dropped is gone, so a pickup is either over before the drop or doesn't happen.
 */
@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity implements Fated {
    @Unique
    private boolean dropindex$dropped;
    @Unique
    private Thread dropindex$leaving;

    private MobMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private List<ItemEntity> dropindex$inReach(Level level, Class<ItemEntity> type, AABB box, Operation<List<ItemEntity>> original) {
        return DropSearch.near(level, box, () -> original.call(level, type, box));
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

    /** Turns into another mob, which gets the equipment. Slimes and the like split instead and keep their own fate. */
    @WrapMethod(method = "convertTo(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/ConversionParams;Lnet/minecraft/world/entity/EntitySpawnReason;Lnet/minecraft/world/entity/ConversionParams$AfterConversion;)Lnet/minecraft/world/entity/Mob;")
    private <T extends Mob> T dropindex$convertOnce(EntityType<T> type, ConversionParams params, EntitySpawnReason reason,
                                                    ConversionParams.AfterConversion<T> after, Operation<T> original) {
        if (!ManyCores.ACTIVE || !params.type().shouldDiscardAfterConversion()) {
            return original.call(type, params, reason, after);
        }
        if (!this.dropindex$leaves()) {
            return null;
        }
        try {
            return original.call(type, params, reason, after);
        } finally {
            this.dropindex$stays();
        }
    }

    @Override
    public synchronized boolean dropindex$dies() {
        if (this.dropindex$leaving != null) {
            return false;
        }
        this.dropindex$dropped = true;
        return true;
    }

    @Override
    public synchronized boolean dropindex$leaves() {
        if (this.dropindex$dropped || this.dropindex$leaving != null && this.dropindex$leaving != Thread.currentThread()) {
            return false;
        }
        this.dropindex$leaving = Thread.currentThread();
        return true;
    }

    @Override
    public synchronized void dropindex$stays() {
        if (!this.isRemoved()) {
            this.dropindex$leaving = null;
        }
    }

    @Override
    public synchronized boolean dropindex$hasDropped() {
        return this.dropindex$dropped;
    }
}
