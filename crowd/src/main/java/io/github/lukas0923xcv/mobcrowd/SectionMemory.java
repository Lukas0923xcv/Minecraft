package io.github.lukas0923xcv.mobcrowd;

import net.minecraft.core.SectionPos;

/**
 * The entity sections one thread looked up last, including places without one. Every search asks for the
 * same few sections, and Async keeps them in a map that many positions share a slot of.
 */
public final class SectionMemory {
    private static final int SIZE = 64;
    private static final ThreadLocal<SectionMemory> CURRENT = ThreadLocal.withInitial(SectionMemory::new);
    /** Stands for "looked up, and there is none". */
    private static final Object NONE = new Object();

    private final long[] places = new long[SIZE];
    private final Object[] sections = new Object[SIZE];
    private Object owner;
    private int generation;

    public static SectionMemory get() {
        return CURRENT.get();
    }

    /** Has to be called first. {@code generation} changes whenever a section was added or removed. */
    public void open(Object owner, int generation) {
        if (this.owner != owner || this.generation != generation) {
            this.owner = owner;
            this.generation = generation;
            for (int i = 0; i < SIZE; i++) {
                this.sections[i] = null;
            }
        }
    }

    public boolean knows(long place) {
        int slot = slot(place);
        return this.sections[slot] != null && this.places[slot] == place;
    }

    /** Only after {@link #knows}. */
    public Object recall(long place) {
        Object section = this.sections[slot(place)];
        return section == NONE ? null : section;
    }

    public void remember(long place, Object section) {
        int slot = slot(place);
        this.places[slot] = place;
        this.sections[slot] = section == null ? NONE : section;
    }

    /** Neighbouring sections never share a slot. */
    private static int slot(long place) {
        return SectionPos.x(place) & 3 | (SectionPos.y(place) & 3) << 2 | (SectionPos.z(place) & 3) << 4;
    }
}
