package io.github.lukas0923xcv.exactmobs.mixin;

import io.github.lukas0923xcv.exactmobs.Hooks;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntitySection.class)
public abstract class EntitySectionMixin {
    @Inject(method = "add", at = @At("RETURN"))
    private void exact$onAdded(EntityAccess entity, CallbackInfo ci) {
        Hooks.enteredSection(entity);
    }
}
