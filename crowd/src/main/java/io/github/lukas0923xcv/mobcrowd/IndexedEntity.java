package io.github.lukas0923xcv.mobcrowd;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Every entity can have a {@link Body}; it gets one the first time it is part of a crowd. */
public interface IndexedEntity {
    Body mobcrowd$body();

    void mobcrowd$setBody(Body body);

    /** The field behind getDeltaMovement, without the pushes that {@link Body} still holds. */
    Vec3 mobcrowd$storedMotion();

    /** Called after a synched value was stored; {@code null} means that any of them may have changed. */
    void mobcrowd$onAnyDataStored(EntityDataAccessor<?> accessor);

    /** The field behind getInBlockState; null when vanilla would look the block up again. */
    BlockState mobcrowd$knownBlock();
}
