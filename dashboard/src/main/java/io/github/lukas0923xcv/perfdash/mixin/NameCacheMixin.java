package io.github.lukas0923xcv.perfdash.mixin;

import io.github.lukas0923xcv.perfdash.LoadTestHooks;
import net.minecraft.server.players.CachedUserNameToIdResolver;
import net.minecraft.server.players.NameAndId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps simulated players of /loadtest out of usercache.json, where they would push out real ones. */
@Mixin(CachedUserNameToIdResolver.class)
abstract class NameCacheMixin {
    @Inject(method = "add(Lnet/minecraft/server/players/NameAndId;)V", at = @At("HEAD"), cancellable = true)
    private void perfdash$dontCache(NameAndId profile, CallbackInfo ci) {
        if (LoadTestHooks.quiet()) ci.cancel();
    }
}
