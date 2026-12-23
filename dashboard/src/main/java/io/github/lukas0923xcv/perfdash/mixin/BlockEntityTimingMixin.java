package io.github.lukas0923xcv.perfdash.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.perfdash.LagTimer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Lets the lag finder time block entities. Without a measurement this is one check per block entity. */
@Mixin(Level.class)
public abstract class BlockEntityTimingMixin {
    @WrapOperation(method = "tickBlockEntities",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/TickingBlockEntity;tick()V"))
    private void perfdash$time(TickingBlockEntity ticker, Operation<Void> tick) {
        LagTimer timer = LagTimer.active();
        // Read before the tick: a block entity that Lithium puts to sleep, such as an idle hopper, has no position afterwards.
        BlockPos pos = timer == null ? null : ticker.getPos();
        if (pos == null || !((Object) this instanceof ServerLevel level)) {
            tick.call(ticker);
            return;
        }
        String type = ticker.getType();
        long start = System.nanoTime();
        tick.call(ticker);
        timer.add(level, type, pos, System.nanoTime() - start);
    }
}
