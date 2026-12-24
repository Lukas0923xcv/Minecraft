package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import io.github.lukas0923xcv.mobcrowd.SpawnCounted;
import io.github.lukas0923xcv.mobcrowd.TickingMemory;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every mob asks several times per tick whether its chunk ticks. And {@link SpawnCounted} lives here. */
@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin implements SpawnCounted {
    /** Changes right after chunkVisibility does. */
    @Unique
    private final AtomicInteger mobcrowd$generation = new AtomicInteger();

    /** In the order of vanilla's list of all entities. */
    @Unique
    private final Set<Entity> mobcrowd$counted = new LinkedHashSet<>();

    @Inject(method = "startTracking", at = @At("RETURN"))
    private void mobcrowd$onVisible(EntityAccess entity, CallbackInfo ci) {
        if (entity instanceof Entity counted && counted.getType().getCategory() != MobCategory.MISC) {
            synchronized (this.mobcrowd$counted) {
                this.mobcrowd$counted.add(counted);
            }
        }
    }

    @Inject(method = "stopTracking", at = @At("RETURN"))
    private void mobcrowd$onHidden(EntityAccess entity, CallbackInfo ci) {
        if (entity instanceof Entity counted && counted.getType().getCategory() != MobCategory.MISC) {
            synchronized (this.mobcrowd$counted) {
                this.mobcrowd$counted.remove(counted);
            }
        }
    }

    @Override
    public List<Entity> mobcrowd$spawnCounted() {
        synchronized (this.mobcrowd$counted) {
            return new ArrayList<>(this.mobcrowd$counted);
        }
    }

    @WrapMethod(method = "canPositionTick(Lnet/minecraft/core/BlockPos;)Z")
    private boolean mobcrowd$canPositionTick(BlockPos position, Operation<Boolean> original) {
        if (!MobCrowd.ENABLED) {
            return original.call(position);
        }
        TickingMemory memory = TickingMemory.get();
        // read before the lookup, so a result from just before a change isn't kept
        memory.open(this, this.mobcrowd$generation.get());
        long chunk = ChunkPos.pack(position);
        return memory.knows(chunk) ? memory.recall(chunk) : memory.remember(chunk, original.call(position));
    }

    @WrapOperation(method = "updateChunkStatus(Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/entity/Visibility;)V",
        at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/longs/Long2ObjectMap;put(JLjava/lang/Object;)Ljava/lang/Object;"))
    private Object mobcrowd$onPut(Long2ObjectMap<Object> map, long chunk, Object visibility, Operation<Object> original) {
        Object before = original.call(map, chunk, visibility);
        this.mobcrowd$generation.incrementAndGet();
        return before;
    }

    @WrapOperation(method = "updateChunkStatus(Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/entity/Visibility;)V",
        at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/longs/Long2ObjectMap;remove(J)Ljava/lang/Object;"))
    private Object mobcrowd$onRemove(Long2ObjectMap<Object> map, long chunk, Operation<Object> original) {
        Object before = original.call(map, chunk);
        this.mobcrowd$generation.incrementAndGet();
        return before;
    }
}
