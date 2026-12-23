package io.github.lukas0923xcv.mobcrowd;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

public interface IndexedSection {
    void mobcrowd$collect(Entity except, AABB box, PushScope scope);
}
