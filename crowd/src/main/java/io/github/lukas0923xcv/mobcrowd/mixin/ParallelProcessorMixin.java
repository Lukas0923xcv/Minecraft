package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PortalProcessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.axalotl.async.common.ParallelProcessor")
public abstract class ParallelProcessorMixin {
    @Shadow
    private static void tickOne(ServerLevel level, Entity entity, boolean async, boolean despawn) {
        throw new AssertionError();
    }

    /**
     * Async ticks everything that has touched a portal on the server thread, because it may change dimensions. That can
     * only happen if it was inside the portal at its last move. Otherwise this tick just counts the time back.
     */
    @ModifyExpressionValue(method = "shouldTickSynchronously", at = @At(value = "FIELD",
        target = "Lnet/minecraft/world/entity/Entity;portalProcess:Lnet/minecraft/world/entity/PortalProcessor;"))
    private static PortalProcessor mobcrowd$onlyInside(PortalProcessor portal) {
        return portal != null && MobCrowd.ENABLED && !portal.isInsidePortalThisTick() ? null : portal;
    }

    /**
     * Async ticks players on the server thread while its own threads tick the mobs, so it is up to chance whether a mob
     * has already moved when Carpet's player hits it. If there are only a few mobs, it ticks them first. In vanilla the
     * older one ticks first. That is the player, unless the mobs were loaded before it joined. With Async switched off
     * in its config this point isn't reached, and vanilla's order stays.
     */
    @Inject(method = "callEntityTickBatch(Lnet/minecraft/server/level/ServerLevel;Ljava/util/List;Ljava/util/List;)V",
        at = @At(value = "NEW", target = "java/util/ArrayList", ordinal = 0))
    private static void mobcrowd$playersFirst(ServerLevel level, List<Entity> entities, List<Entity> despawnOnly,
                                              CallbackInfo ci) {
        if (!MobCrowd.PLAYERS_FIRST) {
            return;
        }
        List<Entity> players = new ArrayList<>();
        entities.removeIf(entity -> entity instanceof ServerPlayer && players.add(entity));
        for (Entity player : players) {
            tickOne(level, player, false, despawnOnly != null);
        }
    }
}
