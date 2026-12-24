package io.github.lukas0923xcv.dropindex.mixin;

import io.github.lukas0923xcv.dropindex.BlockMemory;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    /** Chunks may have been loaded since. */
    @Inject(method = "tick", at = @At("HEAD"))
    private void dropindex$onTick(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        BlockMemory.onBlocksChanged();
    }
}
