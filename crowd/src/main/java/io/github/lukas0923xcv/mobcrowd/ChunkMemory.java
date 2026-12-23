package io.github.lukas0923xcv.mobcrowd;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The chunks one thread looked up last. Vanilla has the same memory for its main thread (lastChunk in
 * ServerChunkCache), but C2ME's lookup comes before it, and the threads of Async never had one that is asked first.
 * It forgets everything whenever vanilla's memory does, and at every tick.
 */
public final class ChunkMemory {
    private static final ThreadLocal<ChunkMemory> CURRENT = ThreadLocal.withInitial(ChunkMemory::new);

    // A mob asks for at most 2 x 2 chunks around it, and each of them has its own slot.
    private final long[] places = new long[4];
    private final ChunkAccess[] chunks = new ChunkAccess[4];
    private Object owner;
    private int generation;

    public static ChunkMemory get() {
        return CURRENT.get();
    }

    /** @return null if the chunk isn't remembered */
    public ChunkAccess recall(Object owner, int generation, int x, int z) {
        if (this.owner != owner || this.generation != generation) {
            return null;
        }
        int slot = slot(x, z);
        ChunkAccess chunk = this.chunks[slot];
        return chunk != null && this.places[slot] == ChunkPos.pack(x, z) ? chunk : null;
    }

    /** {@code generation} is the one from before the lookup, so a chunk found just before a change isn't kept. */
    public void remember(Object owner, int generation, int x, int z, ChunkAccess chunk) {
        if (this.owner != owner || this.generation != generation) {
            this.owner = owner;
            this.generation = generation;
            for (int i = 0; i < this.chunks.length; i++) {
                this.chunks[i] = null;
            }
        }
        int slot = slot(x, z);
        this.places[slot] = ChunkPos.pack(x, z);
        this.chunks[slot] = chunk;
    }

    private static int slot(int x, int z) {
        return x & 1 | (z & 1) << 1;
    }
}
