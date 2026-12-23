package io.github.lukas0923xcv.perfdash;

import com.mojang.authlib.GameProfile;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.game.ClientboundChunkBatchFinishedPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundChunkBatchReceivedPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import java.nio.charset.StandardCharsets;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;

/**
 * A simulated player inside the server. For the server it is a normal player: it is sent chunks and
 * the movement of everything around it, and those packets are encoded and compressed on network
 * threads as usual. Only then they are thrown away. What its client would answer is handed to the
 * server directly, without the network.
 *
 * While {@link #quiet} is set, mixins keep join and leave messages out of the chat; for a bot they
 * also keep its data out of the world folder and out of usercache.json.
 */
final class Bot {
    private static final String NAME = "loadtest_";
    private static final double SPEED = 0.2; // blocks per tick, about walking speed
    private static final float CHUNKS_PER_TICK = 20;
    private static boolean quiet;

    private final MinecraftServer server;
    private final TestSite walkable;
    private final Connection connection;
    private final ServerPlayer player;
    private final Queue<Runnable> answers = new ConcurrentLinkedQueue<>();
    private float yaw;
    private int ticks;
    private boolean standing;

    static boolean isQuiet() {
        return quiet;
    }

    static boolean isBot(Player player) {
        return isBot(player.getUUID(), player.getGameProfile().name());
    }

    /** Real players can't have this id: online ids are version 4, offline ones are made from another text. */
    static boolean isBot(UUID id, String name) {
        return name.startsWith(NAME) && id.equals(id(name));
    }

    private static UUID id(String name) {
        return UUID.nameUUIDFromBytes(("perfdash:" + name).getBytes(StandardCharsets.UTF_8));
    }

    /** Joins at this position and walks around inside the box. */
    Bot(ServerLevel level, int number, Vec3 start, TestSite walkable, AtomicLong bytes) {
        this.server = level.getServer();
        this.walkable = walkable;
        this.yaw = level.getRandom().nextFloat() * 360;
        String name = NAME + number;
        GameProfile profile = new GameProfile(id(name), name);
        ClientInformation client = new ClientInformation("en_us", server.getPlayerList().getViewDistance(), ChatVisiblity.FULL, true, 0,
                Player.DEFAULT_MAIN_HAND, false, false, ParticleStatus.ALL);

        SinkChannel channel = new SinkChannel(bytes);
        connection = Connection.fromChannel(channel, PacketFlow.SERVERBOUND, null);
        // Its network thread sets the channel in the connection, possibly after fromChannel has returned.
        channel.eventLoop().submit(() -> { }).syncUninterruptibly();
        // Nothing ever arrives here, which would count as a lost connection after 30 seconds.
        channel.pipeline().remove("timeout");
        // Last in the pipeline: outgoing packets pass it first, before they are encoded.
        channel.pipeline().addLast("answers", new ChannelOutboundHandlerAdapter() {
            @Override
            public void write(ChannelHandlerContext context, Object message, ChannelPromise promise) throws Exception {
                sent(message);
                super.write(context, message, promise);
            }
        });
        connection.setupOutboundProtocol(GameProtocols.CLIENTBOUND_TEMPLATE.bind(RegistryFriendlyByteBuf.decorator(server.registryAccess())));
        if (server.getCompressionThreshold() >= 0) connection.setupCompression(server.getCompressionThreshold(), true);

        player = new ServerPlayer(server, level, profile, client);
        player.snapTo(start.x, start.y, start.z, yaw, 0);
        quietly(() -> server.getPlayerList().placeNewPlayer(connection, player, new CommonListenerCookie(profile, 0, client, false)));
        server.getConnection().getConnections().add(connection);
        player.setGameMode(GameType.CREATIVE); // mobs leave it alone
    }

    /** Network thread: what a client would answer. */
    private void sent(Object packet) {
        switch (packet) {
            case ClientboundKeepAlivePacket p -> answers.add(() ->
                    player.connection.handleKeepAlive(new ServerboundKeepAlivePacket(p.getId())));
            case ClientboundChunkBatchFinishedPacket p -> answers.add(() ->
                    player.connection.handleChunkBatchReceived(new ServerboundChunkBatchReceivedPacket(CHUNKS_PER_TICK)));
            case ClientboundPlayerPositionPacket p -> answers.add(() -> {
                player.connection.handleAcceptTeleportPacket(new ServerboundAcceptTeleportationPacket(p.id(),
                        player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot()));
                player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
            });
            default -> {
            }
        }
    }

    /** Server thread, once per tick: answers, one step forward, end of the client's tick. */
    void tick() {
        // The server compares every position with the one from its own last tick of the player, so wait for the first.
        if (++ticks == 1) return;
        for (Runnable answer = answers.poll(); answer != null; answer = answers.poll()) answer.run();
        if (!isConnected()) return;
        if (standing) {
            player.connection.handleMovePlayer(new ServerboundMovePlayerPacket.StatusOnly(true, false));
            player.connection.handleClientTickEnd(new ServerboundClientTickEndPacket());
            return;
        }
        yaw += (player.getRandom().nextFloat() - 0.5F) * 10;
        double x = player.getX() - Mth.sin(yaw * Mth.DEG_TO_RAD) * SPEED;
        double z = player.getZ() + Mth.cos(yaw * Mth.DEG_TO_RAD) * SPEED;
        if (x < walkable.min().getX() + 1.5 || x > walkable.max().getX() - 0.5 || z < walkable.min().getZ() + 1.5 || z > walkable.max().getZ() - 0.5) {
            yaw += 180;
            x = player.getX();
            z = player.getZ();
        }
        player.connection.handleMovePlayer(new ServerboundMovePlayerPacket.PosRot(x, player.getY(), z, yaw, 0, true, false));
        player.connection.handleClientTickEnd(new ServerboundClientTickEndPacket());
    }

    /** Stays where it is, with this in its hand. */
    void stand(ItemStack weapon) {
        standing = true;
        player.setItemInHand(InteractionHand.MAIN_HAND, weapon);
    }

    ServerPlayer player() {
        return player;
    }

    boolean isConnected() {
        return connection.isConnected();
    }

    void leave() {
        // Not in the list any more, or the server would handle the lost connection a second time.
        boolean listed = server.getConnection().getConnections().remove(connection);
        server.getScoreboard().resetAllPlayerScores(player); // kills count in some objectives
        connection.disconnect(Component.literal("Load test ended"));
        if (listed) quietly(connection::handleDisconnection);
    }

    /** Also keeps advancements of a bot out of the chat. */
    static void quietly(Runnable work) {
        quiet = true;
        try {
            work.run();
        } finally {
            quiet = false;
        }
    }
}
