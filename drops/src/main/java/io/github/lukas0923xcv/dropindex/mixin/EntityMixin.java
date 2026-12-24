package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.dropindex.Fated;
import io.github.lukas0923xcv.dropindex.ManyCores;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.portal.TeleportTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * In another dimension an entity is a copy of the old one. What another thread takes from the old one, or what it
 * drops because it is killed, would exist twice.
 */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow
    public abstract boolean isRemoved();

    @WrapMethod(method = "teleportCrossDimension")
    private Entity dropindex$copyOnce(ServerLevel from, ServerLevel to, TeleportTransition transition, Operation<Entity> original) {
        if (ManyCores.ACTIVE && (Object) this instanceof ItemEntity) {
            synchronized (this) {
                return this.isRemoved() ? null : original.call(from, to, transition);
            }
        }
        if (!ManyCores.ACTIVE || !((Object) this instanceof Mob mob) || ((Fated) mob).dropindex$hasDropped()) {
            return original.call(from, to, transition);
        }
        float health = mob.getHealth();
        if (health <= 0 || !((Fated) mob).dropindex$leaves()) {
            return null; // it is just being killed and drops everything here
        }
        try {
            Entity copy = original.call(from, to, transition);
            if (copy instanceof Mob arrived && arrived.getHealth() <= 0) {
                arrived.setHealth(health); // killed too late, the loot has come along
            }
            return copy;
        } finally {
            ((Fated) mob).dropindex$stays();
        }
    }
}
