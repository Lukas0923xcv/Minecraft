package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.dropindex.ManyCores;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;

/** An item that comes out of a portal ticks on the server thread and can fall into a hopper while another one merges with it. */
@Mixin(HopperBlockEntity.class)
public abstract class HopperMixin {
    @WrapMethod(method = "addItem(Lnet/minecraft/world/Container;Lnet/minecraft/world/entity/item/ItemEntity;)Z")
    private static boolean dropindex$takeLocked(Container container, ItemEntity item, Operation<Boolean> original) {
        if (!ManyCores.ACTIVE) {
            return original.call(container, item);
        }
        synchronized (item) {
            return !item.isRemoved() && original.call(container, item);
        }
    }
}
