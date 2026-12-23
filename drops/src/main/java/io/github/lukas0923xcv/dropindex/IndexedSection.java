package io.github.lukas0923xcv.dropindex;

import java.util.List;
import net.minecraft.world.entity.Entity;

/** Implemented by entity sections. */
public interface IndexedSection {
    /** Adds what the index has for this key to {@code out}. False if there is no index: the section has to be scanned. */
    boolean dropindex$collect(Object key, int maxCount, List<Entity> out);
}
