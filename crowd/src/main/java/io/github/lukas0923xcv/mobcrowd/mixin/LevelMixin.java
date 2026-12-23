package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import io.github.lukas0923xcv.mobcrowd.PushScope;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = Level.class, priority = 2000)
public abstract class LevelMixin {
    /** Only {@code LivingEntity.pushEntities} calls this. */
    @WrapMethod(method = "getPushableEntities")
    private List<Entity> mobcrowd$getPushableEntities(Entity pusher, AABB box, Operation<List<Entity>> original) {
        if (!MobCrowd.ENABLED || !(this instanceof ServerLevelAccessor level)) {
            return original.call(pusher, box);
        }
        return PushScope.get().findPushable(level, pusher, box, EntitySelector.pushableBy(pusher));
    }
}
