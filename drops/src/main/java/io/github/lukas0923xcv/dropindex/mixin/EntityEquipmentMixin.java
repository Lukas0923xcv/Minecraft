package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * {@code getOrDefault} looks twice: it finds nothing in a slot, then sees that the slot is in the map after all, because
 * the mob's own thread has just put the first item there, and returns null. The slot was still empty when it looked.
 * Without this, hitting a mob that picks up its first item could end in an exception on the server thread.
 */
@Mixin(EntityEquipment.class)
public abstract class EntityEquipmentMixin {
    @ModifyReturnValue(method = "get", at = @At("RETURN"))
    private ItemStack dropindex$neverNull(ItemStack stack) {
        return stack == null ? ItemStack.EMPTY : stack;
    }
}
