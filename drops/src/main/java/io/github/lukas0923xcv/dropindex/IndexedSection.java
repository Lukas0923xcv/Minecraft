package io.github.lukas0923xcv.dropindex;

import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/** Implemented by entity sections. */
public interface IndexedSection {
    /** Adds what the index has for this key to {@code out}. False if there is no index: the section has to be scanned. */
    boolean dropindex$collect(Object key, int maxCount, List<Entity> out);

    /** Adds the items that touch the box to {@code out}, in the order of the section. False if it has to be scanned. */
    boolean dropindex$near(AABB box, List<Entity> out);

    /** Implemented by the list of entities in a section. */
    interface Storage {
        void dropindex$setSection(IndexedSection section);

        IndexedSection dropindex$section();
    }
}
