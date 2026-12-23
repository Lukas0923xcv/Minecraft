package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.mobcrowd.CrowdIndex;
import io.github.lukas0923xcv.mobcrowd.IndexedSection;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import io.github.lukas0923xcv.mobcrowd.PushScope;
import java.util.List;
import net.minecraft.util.ClassInstanceMultiMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Async guards add and remove of a section with the section's monitor, so building the index takes
 * the same monitor.
 */
@Mixin(EntitySection.class)
public abstract class EntitySectionMixin<T extends EntityAccess> implements IndexedSection {
    /** Below this a plain scan is as fast as the index. The gap avoids switching back and forth. */
    @Unique
    private static final int MOBCROWD_BUILD_AT = 32;
    @Unique
    private static final int MOBCROWD_DROP_AT = 16;

    @Shadow
    @Final
    private ClassInstanceMultiMap<T> storage;
    @Unique
    private volatile CrowdIndex mobcrowd$sectionIndex;
    /**
     * {@code storage.size()}. Async puts a lock around that, and every search asks for it first, so all
     * threads would line up at the section of the crowd.
     */
    @Unique
    private volatile int mobcrowd$size;

    @WrapMethod(method = "size")
    private int mobcrowd$getSize(Operation<Integer> original) {
        return MobCrowd.ENABLED ? this.mobcrowd$size : original.call();
    }

    /**
     * Without mobs it asks the original: Lithium answers "not empty" there while hoppers wait for items in the
     * section. If it were dropped, those hoppers would never hear of an item again.
     */
    @WrapMethod(method = "isEmpty")
    private boolean mobcrowd$checkEmpty(Operation<Boolean> original) {
        return !(MobCrowd.ENABLED && this.mobcrowd$size > 0) && original.call();
    }

    @Inject(method = "add", at = @At("RETURN"))
    private void mobcrowd$onAdd(T entity, CallbackInfo ci) {
        this.mobcrowd$size = this.storage.size();
        CrowdIndex index = this.mobcrowd$sectionIndex;
        if (index != null) {
            index.add((Entity) entity);
        }
    }

    @Inject(method = "remove", at = @At("RETURN"))
    private void mobcrowd$onRemove(T entity, CallbackInfoReturnable<Boolean> cir) {
        this.mobcrowd$size = this.storage.size();
        CrowdIndex index = this.mobcrowd$sectionIndex;
        if (index != null) {
            index.remove((Entity) entity);
            if (this.storage.size() < MOBCROWD_DROP_AT) {
                this.mobcrowd$sectionIndex = null;
                index.dispose();
            }
        }
    }

    @Override
    public void mobcrowd$collect(Entity except, AABB box, PushScope scope) {
        CrowdIndex index = this.mobcrowd$sectionIndex;
        if (index == null) {
            if (this.storage.size() < MOBCROWD_BUILD_AT) {
                this.mobcrowd$scan(except, box, scope);
                return;
            }
            index = this.mobcrowd$build();
        }
        int before = scope.found();
        if (!index.collect(except, box, scope)) {
            this.mobcrowd$scan(except, box, scope);
        } else if (MobCrowd.VERIFY) {
            List<Entity> indexed = scope.foundSince(before);
            int found = scope.found();
            this.mobcrowd$scan(except, box, scope);
            MobCrowd.verify(except, indexed, scope.foundSince(found));
            scope.forgetSince(found);
        }
    }

    @Unique
    private void mobcrowd$scan(Entity except, AABB box, PushScope scope) {
        for (T t : this.storage) {
            Entity entity = (Entity) t;
            if (entity.getBoundingBox().intersects(box) && entity != except) {
                scope.offer(entity);
            }
        }
    }

    @Unique
    private synchronized CrowdIndex mobcrowd$build() {
        CrowdIndex index = this.mobcrowd$sectionIndex;
        if (index == null) {
            index = new CrowdIndex();
            for (T entity : this.storage) {
                index.add((Entity) entity);
            }
            this.mobcrowd$sectionIndex = index;
        }
        return index;
    }
}
