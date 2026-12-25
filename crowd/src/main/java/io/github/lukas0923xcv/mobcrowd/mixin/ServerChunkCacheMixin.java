package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.mobcrowd.ChunkMemory;
import io.github.lukas0923xcv.mobcrowd.LoadedChunks;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The priority puts this around the lookups of C2ME and Async, so it is asked first. */
@Mixin(value = ServerChunkCache.class, priority = 2000)
public abstract class ServerChunkCacheMixin implements LoadedChunks {
    @Unique
    private final AtomicInteger mobcrowd$generation = new AtomicInteger();

    @Shadow
    private ChunkHolder getVisibleChunkIfPresent(long key) {
        throw new AssertionError();
    }

    @Override
    public LevelChunk mobcrowd$loadedChunk(int x, int z) {
        ChunkHolder holder = this.getVisibleChunkIfPresent(ChunkPos.pack(x, z));
        return holder != null && holder.getChunkIfPresent(ChunkStatus.FULL) instanceof LevelChunk chunk ? chunk : null;
    }

    @WrapMethod(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;")
    private ChunkAccess mobcrowd$getChunk(int x, int z, ChunkStatus status, boolean load, Operation<ChunkAccess> original) {
        AtomicInteger current = this.mobcrowd$generation; // null while the constructor runs
        if (status != ChunkStatus.FULL || !MobCrowd.ENABLED || current == null) {
            return original.call(x, z, status, load);
        }
        int generation = current.get();
        ChunkMemory memory = ChunkMemory.get();
        ChunkAccess chunk = memory.recall(this, generation, x, z);
        if (chunk == null) {
            chunk = original.call(x, z, status, load);
            if (chunk != null) {
                memory.remember(this, generation, x, z, chunk);
            }
        }
        return chunk;
    }

    @Inject(method = "clearCache", at = @At("HEAD"))
    private void mobcrowd$onCacheCleared(CallbackInfo ci) {
        this.mobcrowd$forget();
    }

    @Inject(method = "tick", at = {@At("HEAD"), @At("RETURN")})
    private void mobcrowd$onTick(CallbackInfo ci) {
        this.mobcrowd$forget();
    }

    @Unique
    private void mobcrowd$forget() {
        if (this.mobcrowd$generation != null) {
            this.mobcrowd$generation.incrementAndGet();
        }
    }
}
