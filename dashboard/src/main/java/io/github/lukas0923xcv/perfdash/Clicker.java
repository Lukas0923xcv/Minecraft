package io.github.lukas0923xcv.perfdash;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * /clicker: a fake player of the Carpet mod left-clicks every so many ticks, at the moment a real client's
 * click counts. It refuses real players, for them it would be an auto clicker.
 *
 * The server handles what clients send between two ticks. Carpet's fake players attack in the middle of
 * a tick, when the game time has already moved on, so sculk sensors hear them one tick later. Redstone
 * that follows the hits then works for one of the two and not for the other. This is for testing such
 * a machine without a person.
 */
final class Clicker {
    private record Clicks(int interval, long start) {
    }

    private static final Map<UUID, Clicks> CLICKING = new ConcurrentHashMap<>();

    private Clicker() {
    }

    static void register() {
        ServerTickEvents.END_SERVER_TICK.register(Clicker::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> CLICKING.clear());
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("clicker")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.literal("stop").executes(ctx ->
                                        stop(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"))))
                                .then(Commands.argument("ticks", IntegerArgumentType.integer(1, 1200)).executes(ctx ->
                                        start(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"),
                                                IntegerArgumentType.getInteger(ctx, "ticks")))))));
    }

    /** By name, because Carpet isn't part of the pack. */
    private static boolean isFake(ServerPlayer player) {
        for (Class<?> type = player.getClass(); type != ServerPlayer.class; type = type.getSuperclass()) {
            if (type.getName().equals("carpet.patches.EntityPlayerMPFake")) return true;
        }
        return false;
    }

    private static int start(CommandSourceStack source, ServerPlayer player, int interval) {
        if (!isFake(player)) {
            source.sendFailure(Component.literal(player.getScoreboardName() + " is a real player. /clicker is only for fake players of the Carpet mod"));
            return 0;
        }
        CLICKING.put(player.getUUID(), new Clicks(interval, source.getServer().overworld().getGameTime()));
        source.sendSuccess(() -> Component.literal(player.getScoreboardName() + " clicks every " + interval + " ticks"), true);
        return 1;
    }

    private static int stop(CommandSourceStack source, ServerPlayer player) {
        boolean clicking = CLICKING.remove(player.getUUID()) != null;
        source.sendSuccess(() -> Component.literal(player.getScoreboardName() + (clicking ? " stopped clicking" : " wasn't clicking")), true);
        return clicking ? 1 : 0;
    }

    private static void tick(MinecraftServer server) {
        if (CLICKING.isEmpty() || !server.tickRateManager().runsNormally()) return;
        long now = server.overworld().getGameTime();
        for (Iterator<Map.Entry<UUID, Clicks>> all = CLICKING.entrySet().iterator(); all.hasNext(); ) {
            Map.Entry<UUID, Clicks> entry = all.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null || !isFake(player)) { // left, or the real one with this name joined
                all.remove();
                continue;
            }
            Clicks clicks = entry.getValue();
            if (now > clicks.start && (now - clicks.start) % clicks.interval == 0 && player.isAlive()) click(player);
        }
    }

    /** The nearest thing in the line of sight, found like the client does: also an entity whose box the eyes are in. */
    private static void click(ServerPlayer player) {
        double range = player.entityInteractionRange();
        Vec3 eye = player.getEyePosition();
        Vec3 reach = player.getViewVector(1).scale(range);
        HitResult block = player.pick(range, 1, false);
        double limit = block.getType() == HitResult.Type.MISS ? range * range : block.getLocation().distanceToSqr(eye);
        EntityHitResult at = ProjectileUtil.getEntityHitResult(player, eye, eye.add(reach),
                player.getBoundingBox().expandTowards(reach).inflate(1), EntitySelector.NO_SPECTATORS.and(Entity::isPickable), limit);
        if (at != null) player.connection.handleAttack(new ServerboundAttackPacket(at.getEntity().getId()));
        player.resetAttackStrengthTicker();
    }
}
