package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.dropindex.ManyCores;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Two mobs can break the same block, and both would get its drops. */
@Mixin(Level.class)
public abstract class LevelMixin implements ManyCores.BusyBlocks {
    @Unique
    private final ConcurrentMap<BlockPos, Thread> dropindex$busyBlocks = new ConcurrentHashMap<>();

    @Override
    public ConcurrentMap<BlockPos, Thread> dropindex$busyBlocks() {
        return this.dropindex$busyBlocks;
    }

    @WrapMethod(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z")
    private boolean dropindex$breakOnce(BlockPos pos, boolean drop, Entity breaker, int limit, Operation<Boolean> original) {
        return ManyCores.atBlock((Level) (Object) this, pos, () -> original.call(pos, drop, breaker, limit));
    }
}
