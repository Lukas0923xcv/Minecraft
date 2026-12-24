package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.dropindex.DropMerge;
import io.github.lukas0923xcv.dropindex.NearestFirst;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.NearestItemSensor;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;

/** Vanilla sorts all items within 32 blocks and then usually takes one of the first. Async replaces this method too. */
@Mixin(value = NearestItemSensor.class, priority = 2000)
public abstract class NearestItemSensorMixin {
    @WrapMethod(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Mob;)V")
    private void dropindex$withoutSorting(ServerLevel level, Mob mob, Operation<Void> original) {
        if (!DropMerge.ENABLED) {
            original.call(level, mob);
            return;
        }
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, mob.getBoundingBox().inflate(32.0, 16.0, 32.0));
        NearestFirst<ItemEntity> nearest = new NearestFirst<>(mob, items, 32.0);
        Optional<ItemEntity> wanted = Optional.empty();
        for (ItemEntity item = nearest.next(); item != null; item = nearest.next()) {
            if (mob.wantsToPickUp(level, item.getItem()) && mob.hasLineOfSight(item)) {
                wanted = Optional.of(item);
                break;
            }
        }
        mob.getBrain().setMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, wanted);
    }
}
