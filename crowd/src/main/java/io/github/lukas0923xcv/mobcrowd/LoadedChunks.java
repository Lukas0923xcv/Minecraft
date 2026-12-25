package io.github.lukas0923xcv.mobcrowd;

import net.minecraft.world.level.chunk.LevelChunk;

public interface LoadedChunks {
    /** From any thread, and null instead of loading the chunk. */
    LevelChunk mobcrowd$loadedChunk(int x, int z);
}
