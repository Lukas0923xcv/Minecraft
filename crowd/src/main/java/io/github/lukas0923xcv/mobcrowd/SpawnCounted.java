package io.github.lukas0923xcv.mobcrowd;

import java.util.List;
import net.minecraft.world.entity.Entity;

/** Implemented by the entity manager of a level. */
public interface SpawnCounted {
    /**
     * The loaded entities that can count towards a mob cap. Vanilla finds them every tick by going through all
     * entities, which is mostly loose items under a farm.
     */
    List<Entity> mobcrowd$spawnCounted();
}
