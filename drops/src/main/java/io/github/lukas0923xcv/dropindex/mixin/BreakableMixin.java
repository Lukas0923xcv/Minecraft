package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.dropindex.ManyCores;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

/** Things that drop themselves and their contents when they are hit, but only once. */
@Mixin({ArmorStand.class, BlockAttachedEntity.class, Cushion.class, ItemFrame.class, VehicleEntity.class})
public abstract class BreakableMixin extends Entity {
    private BreakableMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @WrapMethod(method = "hurtServer")
    private boolean dropindex$breakOnce(ServerLevel level, DamageSource source, float damage, Operation<Boolean> original) {
        // A minecart with TNT explodes, see ManyCores for the order of the locks
        if (!ManyCores.ACTIVE || (Object) this instanceof MinecartTNT) {
            return original.call(level, source, damage);
        }
        synchronized (this) {
            return !this.isRemoved() && original.call(level, source, damage);
        }
    }
}
