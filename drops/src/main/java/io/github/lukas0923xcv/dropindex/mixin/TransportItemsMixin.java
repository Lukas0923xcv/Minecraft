package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.dropindex.Fated;
import io.github.lukas0923xcv.dropindex.ManyCores;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Copper golems at a chest: two at once, one with a hopper minecart, or one that is killed.
 * The priority puts this around the locks of Async.
 */
@Mixin(value = TransportItemsBetweenContainers.class, priority = 2000)
public abstract class TransportItemsMixin {
    @WrapMethod(method = "pickUpItems")
    private void dropindex$take(PathfinderMob golem, Container container, Operation<Void> original) {
        dropindex$alone(golem, container, original);
    }

    @WrapMethod(method = "putDownItem")
    private void dropindex$put(PathfinderMob golem, Container container, Operation<Void> original) {
        dropindex$alone(golem, container, original);
    }

    @WrapOperation(method = {"pickUpItems", "putDownItem"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/PathfinderMob;setItemSlot(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;)V"))
    private void dropindex$intoHand(PathfinderMob golem, EquipmentSlot slot, ItemStack stack, Operation<Void> original) {
        if (!ManyCores.ACTIVE) {
            original.call(golem, slot, stack);
            return;
        }
        synchronized (golem) { // it could just be dropping what it has
            original.call(golem, slot, stack);
        }
    }

    /** Takes the items out of the hand first, so that they aren't dropped as well if the golem dies now. */
    @WrapOperation(method = "addItemsToContainer", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/PathfinderMob;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack dropindex$fromHand(PathfinderMob golem, Operation<ItemStack> original) {
        return ManyCores.ACTIVE ? dropindex$emptyHand(golem) : original.call(golem);
    }

    @Unique
    private static void dropindex$alone(PathfinderMob golem, Container container, Operation<Void> original) {
        if (!ManyCores.ACTIVE) {
            original.call(golem, container);
            return;
        }
        synchronized (ManyCores.CONTAINERS) {
            original.call(golem, container);
        }
        if (((Fated) golem).dropindex$hasDropped() && golem.level() instanceof ServerLevel level) {
            // it died in between and dropped the rest without this
            golem.spawnAtLocation(level, dropindex$emptyHand(golem));
        }
    }

    @Unique
    private static ItemStack dropindex$emptyHand(PathfinderMob golem) {
        synchronized (golem) {
            ItemStack stack = golem.getMainHandItem();
            golem.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            return stack;
        }
    }
}
