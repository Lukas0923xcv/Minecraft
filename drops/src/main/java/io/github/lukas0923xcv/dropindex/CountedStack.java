package io.github.lukas0923xcv.dropindex;

/** Implemented by item stacks, so that a changed count reaches the index. */
public interface CountedStack {
    Entry dropindex$listener();

    void dropindex$setListener(Entry entry);
}
