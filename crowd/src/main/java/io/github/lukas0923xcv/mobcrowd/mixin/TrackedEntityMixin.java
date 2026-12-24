package io.github.lukas0923xcv.mobcrowd.mixin;

import io.github.lukas0923xcv.mobcrowd.Tracked;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** The steps of VMP's NearbyEntityTracking for one entity, see {@link NearbyEntityTrackingMixin}. */
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public abstract class TrackedEntityMixin implements Tracked {
    @Shadow
    @Final
    private ServerEntity serverEntity;
    @Shadow
    @Final
    private Entity entity;
    @Shadow
    private SectionPos lastSectionPos;

    @Unique
    private final List<ServerPlayer> mobcrowd$near = new ArrayList<>(1);
    @Unique
    private boolean mobcrowd$playerMoved;
    @Unique
    private Vec3 mobcrowd$lastPosition;

    @Shadow
    public abstract void updatePlayers(List<ServerPlayer> players);

    @Override
    public boolean mobcrowd$needsServerThread() {
        return this.entity instanceof Player || this.entity instanceof ItemFrame;
    }

    @Override
    public void mobcrowd$syncYoung(DistanceManager distances) {
        List<ServerPlayer> players = ((ServerLevel) this.entity.level()).players();
        SectionPos section = SectionPos.of(this.entity);
        boolean moved = !section.equals(this.lastSectionPos);
        if (moved) {
            this.updatePlayers(players);
            this.lastSectionPos = section;
        }
        if (moved || distances.inEntityTickingRange(section.chunk().pack())) {
            this.serverEntity.sendChanges();
        }
        this.updatePlayers(players);
    }

    @Override
    public boolean mobcrowd$near(ServerPlayer player, boolean playerMoved) {
        this.mobcrowd$near.add(player);
        this.mobcrowd$playerMoved |= playerMoved;
        return this.mobcrowd$near.size() == 1;
    }

    @Override
    public void mobcrowd$syncNear(DistanceManager distances) {
        SectionPos section = SectionPos.of(this.entity);
        try {
            if (distances.inEntityTickingRange(ChunkPos.pack(this.lastSectionPos.x(), this.lastSectionPos.z()))) {
                this.serverEntity.sendChanges();
            }
            Vec3 position = this.entity.position();
            if (this.mobcrowd$playerMoved || !position.equals(this.mobcrowd$lastPosition)) {
                this.updatePlayers(this.mobcrowd$near);
            }
            this.mobcrowd$lastPosition = position;
            this.lastSectionPos = section;
        } finally {
            this.mobcrowd$near.clear();
            this.mobcrowd$playerMoved = false;
        }
    }
}
