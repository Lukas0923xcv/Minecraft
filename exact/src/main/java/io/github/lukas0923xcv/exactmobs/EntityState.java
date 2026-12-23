package io.github.lukas0923xcv.exactmobs;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What the engine reads and writes directly in an entity. */
public interface EntityState {
    Rec exact$rec();

    void exact$setRec(Rec rec);

    void exact$storeMotion(Vec3 motion);

    BlockState exact$feet();

    void exact$setFeet(BlockState state);
}
