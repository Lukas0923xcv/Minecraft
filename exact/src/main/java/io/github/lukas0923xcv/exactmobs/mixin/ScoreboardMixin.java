package io.github.lukas0923xcv.exactmobs.mixin;

import io.github.lukas0923xcv.exactmobs.Hooks;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Scoreboard.class)
public abstract class ScoreboardMixin {
    @Inject(method = "addPlayerToTeam", at = @At("HEAD"))
    private void exact$onJoined(String name, PlayerTeam team, CallbackInfoReturnable<Boolean> cir) {
        Hooks.startOver();
    }

    @Inject(method = {"removePlayerFromTeam(Ljava/lang/String;Lnet/minecraft/world/scores/PlayerTeam;)V"}, at = @At("HEAD"))
    private void exact$onLeft(String name, PlayerTeam team, CallbackInfo ci) {
        Hooks.startOver();
    }

    @Inject(method = "removePlayerTeam", at = @At("HEAD"))
    private void exact$onTeamRemoved(PlayerTeam team, CallbackInfo ci) {
        Hooks.startOver();
    }
}
