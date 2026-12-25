package io.github.lukas0923xcv.mobcrowd.mixin;

import io.github.lukas0923xcv.mobcrowd.Outfit;
import java.util.EnumMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityEquipment.class)
public abstract class EntityEquipmentMixin implements Outfit {
    @Shadow
    @Final
    private EnumMap<EquipmentSlot, ItemStack> items;
    @Unique
    private volatile int mobcrowd$changes;
    /** The number of changes at which the equipment was plain, plus one. */
    @Unique
    private int mobcrowd$plainAt;

    @Inject(method = "set", at = @At("RETURN"))
    private void mobcrowd$onSet(EquipmentSlot slot, ItemStack item, CallbackInfoReturnable<ItemStack> cir) {
        this.mobcrowd$changes++;
    }

    @Inject(method = {"setAll", "clear"}, at = @At("RETURN"))
    private void mobcrowd$onAllSet(CallbackInfo ci) {
        this.mobcrowd$changes++;
    }

    @Override
    public boolean mobcrowd$isPlain() {
        int changes = this.mobcrowd$changes + 1; // read before the items: a change in between makes the answer worthless
        if (this.mobcrowd$plainAt == changes) {
            return true;
        }
        if ((Class<?>) this.getClass() != EntityEquipment.class) {
            return false;
        }
        for (ItemStack item : this.items.values()) {
            if (item.has(DataComponents.MOB_VISIBILITY)) {
                return false;
            }
        }
        this.mobcrowd$plainAt = changes;
        return true;
    }
}
