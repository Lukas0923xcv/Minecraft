package io.github.lukas0923xcv.parityprobe.mixin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla ticks chunks in the order of a hash table, which depends on how they were loaded. With -Dparityprobe.sortChunks=true
 * they are ticked in the order of their position, so that a comparison shows whether anything but this order is different.
 */
@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin {
    @Unique private static final boolean SORT = Boolean.getBoolean("parityprobe.sortChunks");
    @Unique private static final Comparator<LevelChunk> BY_POSITION = Comparator.comparingLong(chunk -> chunk.getPos().pack());
    @Unique private boolean parityprobe$collecting;

    @Shadow public abstract void forEachBlockTickingChunk(Consumer<LevelChunk> consumer);

    @Inject(method = "forEachBlockTickingChunk", at = @At("HEAD"), cancellable = true)
    private void parityprobe$sortTicking(Consumer<LevelChunk> consumer, CallbackInfo ci) {
        if (SORT && !this.parityprobe$collecting) {
            List<LevelChunk> chunks = new ArrayList<>();
            this.parityprobe$collecting = true;
            try {
                this.forEachBlockTickingChunk(chunks::add);
            } finally {
                this.parityprobe$collecting = false;
            }
            chunks.sort(BY_POSITION);
            chunks.forEach(consumer);
            ci.cancel();
        }
    }

    @Inject(method = "collectSpawningChunks", at = @At("TAIL"))
    private void parityprobe$sortSpawning(List<LevelChunk> output, CallbackInfo ci) {
        if (SORT) {
            output.sort(BY_POSITION);
        }
    }
}
