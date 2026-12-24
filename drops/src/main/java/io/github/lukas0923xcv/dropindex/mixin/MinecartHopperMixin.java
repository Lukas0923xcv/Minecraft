package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.dropindex.ManyCores;
import net.minecraft.world.entity.vehicle.minecart.MinecartHopper;
import org.spongepowered.asm.mixin.Mixin;

/** See {@link TransportItemsMixin}. */
@Mixin(value = MinecartHopper.class, priority = 2000)
public abstract class MinecartHopperMixin {
    @WrapMethod(method = "suckInItems")
    private boolean dropindex$suckAlone(Operation<Boolean> original) {
        if (!ManyCores.ACTIVE) {
            return original.call();
        }
        synchronized (ManyCores.CONTAINERS) {
            return original.call();
        }
    }
}
