package io.github.lukas0923xcv.mobcrowd;

import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.ServerPlayer;

/** What the tracker of an entity (ChunkMap.TrackedEntity) has to do in one tick of VMP's entity tracking. */
public interface Tracked {
    /** For an entity that VMP hasn't sorted by chunk yet, because it is younger than 200 ticks. */
    void mobcrowd$syncYoung(DistanceManager distances);

    /** Notes that a player is in range, on the server thread. True for the first player of this tick. */
    boolean mobcrowd$near(ServerPlayer player, boolean playerMoved);

    /** Sends what changed and checks which of the players noted by {@link #mobcrowd$near} still see the entity. */
    void mobcrowd$syncNear(DistanceManager distances);

    /** Maps in item frames are shared between frames, and players have more state than the tracker, so those stay. */
    boolean mobcrowd$needsServerThread();
}
