package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.dropindex.ManyCores;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla throws a chunk section away when its last entity leaves. If another thread has just looked the section up
 * to put something in, that ends up where nobody finds it: no hopper or player can pick it up, and it isn't saved.
 * So the empty sections go at the end of the tick, when only the server thread is running.
 */
@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin<T extends EntityAccess> {
    @Shadow
    @Final
    private EntitySectionStorage<T> sectionStorage;
    @Unique
    private final Queue<Long> dropindex$emptied = new ConcurrentLinkedQueue<>();

    @WrapMethod(method = "removeSectionIfEmpty")
    private void dropindex$removeLater(long place, EntitySection<T> section, Operation<Void> original) {
        if (!ManyCores.ACTIVE) {
            original.call(place, section);
        } else if (section.isEmpty()) {
            this.dropindex$emptied.add(place);
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void dropindex$removeEmptied(CallbackInfo ci) {
        Long place;
        while ((place = this.dropindex$emptied.poll()) != null) {
            EntitySection<T> section = this.sectionStorage.getSection(place);
            if (section != null && section.isEmpty()) {
                this.sectionStorage.remove(place);
            }
        }
    }
}
