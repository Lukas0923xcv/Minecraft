package io.github.lukas0923xcv.dropindex.mixin;

import io.github.lukas0923xcv.dropindex.ManyCores;
import java.lang.invoke.VarHandle;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * If something is removed while it moves to another chunk section, it stays behind in the new one. A player could
 * then collect the XP of such an orb again and again.
 */
@Mixin(targets = "net.minecraft.world.level.entity.PersistentEntitySectionManager$Callback")
public abstract class SectionCallbackMixin<T extends EntityAccess> {
    @Shadow
    @Final
    private T entity;
    @Shadow
    private EntitySection<T> currentSection;

    @Inject(method = "onMove", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
        target = "Lnet/minecraft/world/level/entity/PersistentEntitySectionManager$Callback;updateStatus(Lnet/minecraft/world/level/entity/Visibility;Lnet/minecraft/world/level/entity/Visibility;)V"))
    private void dropindex$leaveNothing(CallbackInfo ci) {
        if (ManyCores.ACTIVE) {
            VarHandle.fullFence();
            if (this.entity instanceof Entity moved && moved.isRemoved()) {
                this.currentSection.remove(this.entity);
            }
        }
    }

    /** One of the two threads has to see what the other one did. */
    @Inject(method = "onRemove", at = @At("HEAD"))
    private void dropindex$removedFirst(Entity.RemovalReason reason, CallbackInfo ci) {
        if (ManyCores.ACTIVE) {
            VarHandle.fullFence();
        }
    }
}
