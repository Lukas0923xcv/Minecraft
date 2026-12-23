package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import io.github.lukas0923xcv.mobcrowd.SectionMemory;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntitySectionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** The priority puts this around the locks of Async. */
@Mixin(value = EntitySectionStorage.class, priority = 2000)
public abstract class EntitySectionStorageMixin<T extends EntityAccess> {
    @Unique
    private final AtomicInteger mobcrowd$generation = new AtomicInteger();

    @Shadow
    public abstract EntitySection<T> getSection(long place);

    @WrapMethod(method = "getSection")
    @SuppressWarnings("unchecked")
    private EntitySection<T> mobcrowd$getSection(long place, Operation<EntitySection<T>> original) {
        if (!MobCrowd.ENABLED) {
            return original.call(place);
        }
        SectionMemory memory = SectionMemory.get();
        // read before the lookup, so a result from just before a change isn't kept
        memory.open(this, this.mobcrowd$generation.get());
        if (memory.knows(place)) {
            return (EntitySection<T>) memory.recall(place);
        }
        EntitySection<T> section = original.call(place);
        memory.remember(place, section);
        return section;
    }

    @WrapMethod(method = "getOrCreateSection")
    private EntitySection<T> mobcrowd$getOrCreateSection(long place, Operation<EntitySection<T>> original) {
        EntitySection<T> section = MobCrowd.ENABLED ? this.getSection(place) : null;
        if (section == null) {
            section = original.call(place);
            this.mobcrowd$generation.incrementAndGet();
        }
        return section;
    }

    @WrapMethod(method = "remove")
    private void mobcrowd$remove(long place, Operation<Void> original) {
        original.call(place);
        this.mobcrowd$generation.incrementAndGet();
    }
}
