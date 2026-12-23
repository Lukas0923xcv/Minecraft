package io.github.lukas0923xcv.mobcrowd;

import net.minecraft.network.syncher.EntityDataAccessor;

/**
 * Copies of two values that every push asks for. Vanilla keeps them behind four pointers per mob
 * (data table, item, boxed value), which costs more than the push itself once a crowd no longer fits
 * in the CPU cache.
 */
public interface LivingState {
    /** Same as {@code getHealth() > 0}. */
    boolean mobcrowd$hasHealth();

    /** Same as {@code LivingEntity.isSleeping()}. */
    boolean mobcrowd$isSleeping();

    /** Called after a synched value was stored; {@code null} means that any of them may have changed. */
    void mobcrowd$onDataStored(EntityDataAccessor<?> accessor);
}
