package io.github.lukas0923xcv.mobcrowd;

import java.util.Arrays;
import net.minecraft.world.level.ChunkPos;

/** Whether the chunks one thread asked for last tick their entities. Works like {@link SectionMemory}. */
public final class TickingMemory {
    private static final int SIZE = 16;
    private static final ThreadLocal<TickingMemory> CURRENT = ThreadLocal.withInitial(TickingMemory::new);
    private static final byte UNKNOWN = 0;
    private static final byte NO = 1;
    private static final byte YES = 2;

    private final long[] chunks = new long[SIZE];
    private final byte[] answers = new byte[SIZE];
    private Object owner;
    private int generation;

    public static TickingMemory get() {
        return CURRENT.get();
    }

    /** Has to be called first. {@code generation} changes whenever the status of a chunk does. */
    public void open(Object owner, int generation) {
        if (this.owner != owner || this.generation != generation) {
            this.owner = owner;
            this.generation = generation;
            Arrays.fill(this.answers, UNKNOWN);
        }
    }

    public boolean knows(long chunk) {
        int slot = slot(chunk);
        return this.answers[slot] != UNKNOWN && this.chunks[slot] == chunk;
    }

    /** Only after {@link #knows}. */
    public boolean recall(long chunk) {
        return this.answers[slot(chunk)] == YES;
    }

    public boolean remember(long chunk, boolean ticking) {
        int slot = slot(chunk);
        this.chunks[slot] = chunk;
        this.answers[slot] = ticking ? YES : NO;
        return ticking;
    }

    private static int slot(long chunk) {
        return ChunkPos.getX(chunk) & 3 | (ChunkPos.getZ(chunk) & 3) << 2;
    }
}
