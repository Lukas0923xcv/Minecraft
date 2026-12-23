package io.github.lukas0923xcv.mobcrowd;

import java.util.AbstractList;
import java.util.RandomAccess;
import net.minecraft.world.entity.Entity;

/**
 * The list that vanilla's pushEntities works with. Usually vanilla only asks for its size, so the
 * entities stay in {@link Hits} until something asks for them.
 */
final class Neighbours extends AbstractList<Entity> implements RandomAccess {
    private final Hits hits;
    private final int size;
    private Entity[] entities;

    Neighbours(Hits hits) {
        this.hits = hits;
        this.size = hits.accepted;
    }

    /** Makes the list independent of {@link Hits}, for when a new search may start while it is in use. */
    void detach() {
        if (this.entities == null) {
            Entity[] entities = new Entity[this.size];
            for (int i = 0; i < this.size; i++) {
                entities[i] = this.get(i);
            }
            this.entities = entities;
        }
    }

    boolean isDetached() {
        return this.entities != null;
    }

    @Override
    public Entity get(int i) {
        return this.entities != null ? this.entities[i] : this.hits.bodies[this.hits.sequence[i]].entity;
    }

    @Override
    public int size() {
        return this.size;
    }
}
