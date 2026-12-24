package io.github.lukas0923xcv.dropindex.mixin;

import io.github.lukas0923xcv.dropindex.BlockMemory;
import io.github.lukas0923xcv.dropindex.Touches;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin implements Touches.Holder {
    @Unique
    private final Touches dropindex$touches = new Touches();

    @Override
    public Touches dropindex$touches() {
        return this.dropindex$touches;
    }

    /** Chunks may have been loaded since the last tick. */
    @Inject(method = "tick", at = @At("HEAD"))
    private void dropindex$onTick(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        BlockMemory.onBlocksChanged();
        this.dropindex$touches.onTick();
    }

    /** Only the server thread is running again, and hoppers haven't had their turn yet. */
    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;tickBlockEntities()V"))
    private void dropindex$afterEntities(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        this.dropindex$touches.run();
    }
}
