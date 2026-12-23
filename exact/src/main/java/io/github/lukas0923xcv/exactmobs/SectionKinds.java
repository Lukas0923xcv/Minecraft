package io.github.lukas0923xcv.exactmobs;

/** Remembers the {@link BlockKinds} of a chunk section for one entity phase. */
public interface SectionKinds {
    byte exact$kind(int x, int y, int z, int phase);

    /**
     * @param changes how many blocks have changed in this phase; a different number than last time makes the section forget
     * @return {@link BlockKinds#UNKNOWN} if it hasn't been set since
     */
    byte exact$kindAmongSimple(int x, int y, int z, int phase, int changes);

    void exact$setKindAmongSimple(int x, int y, int z, byte kind);
}
