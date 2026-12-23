package io.github.lukas0923xcv.dropindex;

/** Implemented by dropped items and XP orbs. */
public interface Dropped {
    /** Its place in the index of its section, or null while that section has none. */
    Entry dropindex$entry();

    void dropindex$setEntry(Entry entry);
}
