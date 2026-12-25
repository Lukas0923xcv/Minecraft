package io.github.lukas0923xcv.crowdtest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/**
 * A player that only listens and keeps what a client would: which entities there are, where they are and how many
 * items lie in a stack. With Async, the packets come from several threads.
 */
final class Watcher {
    private static Watcher current;

    private record Seen(VecDeltaCodec place, AtomicInteger count) {}

    private final Map<Integer, Seen> seen = new ConcurrentHashMap<>();
    private final AtomicInteger packets = new AtomicInteger();
    private final AtomicInteger addedTwice = new AtomicInteger();
    private final ServerPlayer player;

    private Watcher(ServerLevel level, Vec3 position) {
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(
            new GameProfile(UUID.nameUUIDFromBytes("Watcher".getBytes()), "Watcher"), false);
        this.player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(new ChannelOutboundHandlerAdapter() {
            @Override
            public void write(ChannelHandlerContext context, Object message, ChannelPromise promise) {
                if (message instanceof Packet<?> packet) {
                    Watcher.this.receive(packet);
                }
                promise.trySuccess();
            }
        }, connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, this.player, cookie);
        this.player.setGameMode(GameType.CREATIVE);
        this.player.setNoGravity(true);
        this.move(level, position);
    }

    static String start(ServerLevel level, Vec3 position) {
        if (current == null) {
            current = new Watcher(level, position);
        } else {
            current.move(level, position);
        }
        return "crowdtest watch started";
    }

    private void move(ServerLevel level, Vec3 position) {
        this.player.teleportTo(level, position.x, position.y, position.z, Set.of(), 0, 0, false);
        level.getChunkSource().move(this.player); // nothing ticks this player
    }

    private void receive(Packet<?> packet) {
        this.packets.incrementAndGet();
        switch (packet) {
            case ClientboundBundlePacket bundle -> bundle.subPackets().forEach(this::receive);
            case ClientboundAddEntityPacket add -> {
                VecDeltaCodec place = new VecDeltaCodec();
                place.setBase(new Vec3(add.getX(), add.getY(), add.getZ()));
                if (this.seen.put(add.getId(), new Seen(place, new AtomicInteger())) != null) {
                    this.addedTwice.incrementAndGet();
                }
            }
            case ClientboundRemoveEntitiesPacket remove -> remove.entityIds().forEach(this.seen::remove);
            case ClientboundEntityPositionSyncPacket sync -> {
                Seen entity = this.seen.get(sync.id());
                if (entity != null) {
                    entity.place.setBase(sync.position().endPosition());
                }
            }
            case ClientboundMoveEntityPacket move when move.hasPosition() -> {
                Entity mover = move.getEntity(this.player.level());
                Seen entity = mover == null ? null : this.seen.get(mover.getId());
                if (entity != null) {
                    entity.place.setBase(move.getPositionDelta().decode(entity.place).endPosition());
                }
            }
            case ClientboundSetEntityDataPacket data -> {
                Seen entity = this.seen.get(data.id());
                if (entity != null) {
                    data.packedItems().stream().map(value -> value.value()).filter(ItemStack.class::isInstance)
                        .forEach(stack -> entity.count.set(((ItemStack) stack).getCount()));
                }
            }
            default -> { }
        }
    }

    /** Only right when nothing has moved for 60 ticks, because that is how long a small move can stay unsent. */
    static String compare(ServerLevel level) {
        Watcher watcher = current;
        Set<Integer> gone = new HashSet<>(watcher.seen.keySet());
        int there = 0;
        int missing = 0;
        int misplaced = 0;
        int miscounted = 0;
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof HangingEntity) {
                gone.remove(entity.getId()); // it hangs between blocks, and the packet only has the block
                continue;
            }
            if (entity == watcher.player || entity.position().subtract(watcher.player.position()).horizontalDistance() > 48) {
                continue;
            }
            there++;
            gone.remove(entity.getId());
            Seen seen = watcher.seen.get(entity.getId());
            if (seen == null) {
                missing++;
            } else {
                misplaced += seen.place.getBase().distanceTo(entity.trackingPosition()) > 0.01 ? 1 : 0;
                miscounted += entity instanceof ItemEntity item && item.getItem().getCount() != seen.count.get() ? 1 : 0;
            }
        }
        return String.format("crowdtest watch: %d entities, %d packets, %d missing, %d misplaced, %d miscounted, %d gone, %d added twice, %s",
            there, watcher.packets.get(), missing, misplaced, miscounted, gone.size(), watcher.addedTwice.get(), TickOrder.report());
    }
}
