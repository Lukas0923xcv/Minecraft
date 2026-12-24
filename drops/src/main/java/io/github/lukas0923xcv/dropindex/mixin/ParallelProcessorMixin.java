package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.lukas0923xcv.dropindex.Touches;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Async asks this once per tick for every entity, on the server thread. See {@link Touches#countItem}. */
@Pseudo
@Mixin(targets = "com.axalotl.async.common.ParallelProcessor")
public abstract class ParallelProcessorMixin {
    @ModifyReturnValue(method = "shouldTickSynchronously", at = @At("RETURN"))
    private static boolean dropindex$fewItems(boolean synchronously, Entity entity) {
        return entity instanceof ItemEntity && entity.level() instanceof ServerLevel level
            ? ((Touches.Holder) level).dropindex$touches().countItem() || synchronously
            : synchronously;
    }
}
