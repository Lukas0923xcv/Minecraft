package io.github.lukas0923xcv.mobcrowd;

/** Per-entity bookkeeping of {@link CrowdIndex}. Only written under the index's write lock. */
public interface IndexedEntity {
    CrowdIndex mobcrowd$index();

    void mobcrowd$setIndex(CrowdIndex index);

    int mobcrowd$cell();

    int mobcrowd$slot();

    void mobcrowd$setPlace(int cell, int slot);

    long mobcrowd$order();

    void mobcrowd$setOrder(long order);
}
