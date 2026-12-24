package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.dropindex.DropMerge;
import io.github.lukas0923xcv.dropindex.IndexedSection;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.util.ClassInstanceMultiMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * An entity that leaves its section is looked up in several lists, and {@code equals} reads the id of every entity
 * before it from memory. Comparing the references finds the same place without that.
 */
@Mixin(ClassInstanceMultiMap.class)
public abstract class ClassInstanceMultiMapMixin implements IndexedSection.Storage {
    @Unique
    private IndexedSection dropindex$section;

    @Override
    public void dropindex$setSection(IndexedSection section) {
        this.dropindex$section = section;
    }

    @Override
    public IndexedSection dropindex$section() {
        return this.dropindex$section;
    }

    @WrapOperation(method = "remove", at = @At(value = "INVOKE", target = "Ljava/util/List;remove(Ljava/lang/Object;)Z"))
    private boolean dropindex$remove(List<?> list, Object entity, Operation<Boolean> original) {
        if (DropMerge.ENABLED && list instanceof ObjectArrayList<?> entities) {
            synchronized (entities) { // Async's lists lock themselves like this
                Object[] elements = entities.elements();
                int size = entities.size();
                for (int i = 0; i < size; i++) {
                    if (elements[i] == entity) {
                        entities.remove(i);
                        return true;
                    }
                }
            }
        }
        return original.call(list, entity);
    }
}
