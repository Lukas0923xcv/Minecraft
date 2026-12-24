package io.github.lukas0923xcv.dropindex.mixin;

import io.github.lukas0923xcv.dropindex.DropIndex;
import io.github.lukas0923xcv.dropindex.DropMerge;
import io.github.lukas0923xcv.dropindex.Dropped;
import io.github.lukas0923xcv.dropindex.IndexedSection;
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
    private static final int DROPINDEX_BUILD_AT = 32;
    @Unique
    private static final int DROPINDEX_DROP_AT = 16;

    @Shadow
    @Final
    private ClassInstanceMultiMap<T> storage;
    @Unique
    private volatile DropIndex dropindex$index;
    @Unique
    private volatile int dropindex$drops;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void dropindex$introduce(CallbackInfo ci) {
        ((IndexedSection.Storage) this.storage).dropindex$setSection(this);
    }

    @Inject(method = "add", at = @At("RETURN"))
    private void dropindex$onAdd(T entity, CallbackInfo ci) {
        if (DropMerge.ENABLED && entity instanceof Dropped) {
            this.dropindex$drops++;
            DropIndex index = this.dropindex$index;
            if (index != null) {
                index.add((Entity) entity);
            }
        }
    }

    @Inject(method = "remove", at = @At("RETURN"))
    private void dropindex$onRemove(T entity, CallbackInfoReturnable<Boolean> cir) {
        if (DropMerge.ENABLED && entity instanceof Dropped && cir.getReturnValueZ()) {
            this.dropindex$drops--;
            DropIndex index = this.dropindex$index;
            if (index != null) {
                index.remove((Entity) entity);
                if (this.dropindex$drops < DROPINDEX_DROP_AT) {
                    this.dropindex$index = null;
                    index.dispose();
                }
            }
        }
    }

    @Override
    public boolean dropindex$collect(Object key, int maxCount, List<Entity> out) {
        DropIndex index = this.dropindex$indexOrNull();
        return index != null && index.collect(key, maxCount, out);
    }

    @Override
    public boolean dropindex$near(AABB box, List<Entity> out) {
        DropIndex index = this.dropindex$indexOrNull();
        return index != null && index.near(box, out);
    }

    @Unique
    private DropIndex dropindex$indexOrNull() {
        DropIndex index = this.dropindex$index;
        return index != null || this.dropindex$drops < DROPINDEX_BUILD_AT ? index : this.dropindex$build();
    }

    @Unique
    private synchronized DropIndex dropindex$build() {
        DropIndex index = this.dropindex$index;
        if (index == null) {
            index = new DropIndex();
            for (T entity : this.storage) {
                if (entity instanceof Dropped) {
                    index.add((Entity) entity);
                }
            }
            this.dropindex$index = index;
        }
        return index;
    }
}
