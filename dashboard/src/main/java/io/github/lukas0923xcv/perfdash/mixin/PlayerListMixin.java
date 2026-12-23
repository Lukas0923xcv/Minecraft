package io.github.lukas0923xcv.perfdash.mixin;

import io.github.lukas0923xcv.perfdash.LoadTestHooks;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Simulated players of /loadtest join without a chat message and leave no files in the world folder. */
@Mixin(PlayerList.class)
abstract class PlayerListMixin {
    @Inject(method = "broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V", at = @At("HEAD"), cancellable = true)
    private void perfdash$quietJoin(Component message, boolean overlay, CallbackInfo ci) {
        if (LoadTestHooks.quiet()) ci.cancel();
    }

    @Inject(method = "save", at = @At("HEAD"), cancellable = true)
    private void perfdash$dontSave(ServerPlayer player, CallbackInfo ci) {
        if (LoadTestHooks.isSimulated(player)) ci.cancel();
    }
}
