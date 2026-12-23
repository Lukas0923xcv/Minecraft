package io.github.lukas0923xcv.mobcrowd.mixin;

import com.google.common.base.Predicates;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.mobcrowd.IndexedSection;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import io.github.lukas0923xcv.mobcrowd.PushScope;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.util.Continuation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = Level.class, priority = 2000)
public abstract class LevelMixin {
    /**
     * Only {@code LivingEntity.pushEntities} calls this. Like Lithium, it leaves out the ender dragon and
     * its parts: they have no physics, so a push does nothing to them.
     */
    @WrapMethod(method = "getPushableEntities")
    private List<Entity> mobcrowd$getPushableEntities(Entity pusher, AABB box, Operation<List<Entity>> original) {
        if (!MobCrowd.ENABLED || !(this instanceof ServerLevelAccessor level)) {
            return original.call(pusher, box);
        }
        PushScope scope = PushScope.get();
        Predicate<Entity> filter = scope.fastFilter(pusher, EntitySelector.pushableBy(pusher));
        ArrayList<Entity> out = new ArrayList<>();
        if (filter != Predicates.<Entity>alwaysFalse()) {
            @SuppressWarnings("unchecked")
            EntitySectionStorage<Entity> sections =
                ((PersistentEntitySectionManagerAccessor<Entity>) level.mobcrowd$entityManager()).mobcrowd$sectionStorage();
            sections.forEachAccessibleNonEmptySection(box, section -> {
                ((IndexedSection) section).mobcrowd$collect(pusher, box, filter, out);
                return Continuation.CONTINUE;
            });
        }
        scope.neighboursFound();
        return out;
    }
}
