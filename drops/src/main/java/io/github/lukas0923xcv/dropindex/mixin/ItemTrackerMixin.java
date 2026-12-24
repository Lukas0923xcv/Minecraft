package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.lukas0923xcv.dropindex.DropMerge;
import io.github.lukas0923xcv.dropindex.IndexedSection;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.util.ClassInstanceMultiMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Lithium's hoppers go through all items of the chunk section when one of them has moved. */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.lithium.common.tracking.entity.SectionedItemEntityMovementTracker")
public abstract class ItemTrackerMixin {
    @WrapOperation(method = "getEntities", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/util/ClassInstanceMultiMap;find(Ljava/lang/Class;)Ljava/util/Collection;"))
    private Collection<?> dropindex$near(ClassInstanceMultiMap<?> entities, Class<?> type, Operation<Collection<?>> original,
                                         @Local(argsOnly = true) AABB box) {
        IndexedSection section = ((IndexedSection.Storage) entities).dropindex$section();
        List<Entity> near = new ArrayList<>();
        return DropMerge.ENABLED && type == ItemEntity.class && section != null && section.dropindex$near(box, near)
            ? near : original.call(entities, type);
    }
}
