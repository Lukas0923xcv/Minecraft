package io.github.lukas0923xcv.mobcrowd;

import java.util.ArrayList;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

public interface IndexedSection {
    void mobcrowd$collect(Entity except, AABB box, Predicate<? super Entity> filter, ArrayList<Entity> out);
}
