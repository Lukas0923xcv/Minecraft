package io.github.lukas0923xcv.dropindex;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/** One drop in a {@link DropIndex}. Everything that changes is guarded by that index. */
public final class Entry {
    final DropIndex index;
    final Entity entity;
    /** Position in the section's own list, relative to the others. */
    final long order;
    DropIndex.Bucket bucket;
    int slot;
    ItemStack stack;
    /** Where it lies, see {@link ItemMap}. Negative if it isn't in there. */
    int cell = -1;
    Entry before;
    Entry after;

    Entry(DropIndex index, Entity entity, long order) {
        this.index = index;
        this.entity = entity;
        this.order = order;
    }

    /** The stack of a dropped item was replaced, or its count changed. */
    public void onStackChanged(ItemStack stack) {
        this.index.update(this, stack);
    }

    public void onCountChanged(ItemStack stack) {
        if (this.stack == stack) {
            this.index.update(this, stack);
        }
    }

    /** Has to be called after the entity has its new bounding box. */
    public void onMoved() {
        this.index.onMoved(this);
    }

    public void onValueChanged() {
        this.index.update(this, null);
    }
}
