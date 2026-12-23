package io.github.lukas0923xcv.mobcrowd.mixin;

import io.github.lukas0923xcv.mobcrowd.CrowdIndex;
import io.github.lukas0923xcv.mobcrowd.IndexedSection;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import java.util.ArrayList;
import java.util.function.Predicate;
import net.minecraft.util.ClassInstanceMultiMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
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

    @Inject(method = "add", at = @At("RETURN"))
    private void mobcrowd$onAdd(T entity, CallbackInfo ci) {
        CrowdIndex index = this.mobcrowd$sectionIndex;
        if (index != null) {
            index.add((Entity) entity);
        }
    }

    @Inject(method = "remove", at = @At("RETURN"))
    private void mobcrowd$onRemove(T entity, CallbackInfoReturnable<Boolean> cir) {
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
    public void mobcrowd$collect(Entity except, AABB box, Predicate<? super Entity> filter, ArrayList<Entity> out) {
        CrowdIndex index = this.mobcrowd$sectionIndex;
        if (index == null) {
            if (this.storage.size() < MOBCROWD_BUILD_AT) {
                this.mobcrowd$scan(except, box, filter, out);
                return;
            }
            index = this.mobcrowd$build();
        }
        int from = out.size();
        if (!index.collect(except, box, filter, out)) {
            this.mobcrowd$scan(except, box, filter, out);
        } else if (MobCrowd.VERIFY) {
            ArrayList<Entity> scanned = new ArrayList<>();
            this.mobcrowd$scan(except, box, filter, scanned);
            MobCrowd.verify(except, out, from, scanned);
        }
    }

    @Unique
    private void mobcrowd$scan(Entity except, AABB box, Predicate<? super Entity> filter, ArrayList<Entity> out) {
        for (T t : this.storage) {
            Entity entity = (Entity) t;
            if (entity.getBoundingBox().intersects(box) && !entity.isSpectator() && entity != except
                && !(entity instanceof EnderDragon) && filter.test(entity)) {
                out.add(entity);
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
