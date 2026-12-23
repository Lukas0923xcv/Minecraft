package io.github.lukas0923xcv.mobcrowd;

import net.minecraft.network.syncher.EntityDataAccessor;

/** Two values that every push asks for, and that vanilla keeps in the synched data of the mob. */
public interface LivingState {
    /** Same as {@code getHealth() > 0}. */
    boolean mobcrowd$readHasHealth();

    /** Same as {@code LivingEntity.isSleeping()}. */
    boolean mobcrowd$readSleeping();

    /** Called after a synched value was stored; {@code null} means that any of them may have changed. */
    void mobcrowd$onDataStored(EntityDataAccessor<?> accessor);
}
