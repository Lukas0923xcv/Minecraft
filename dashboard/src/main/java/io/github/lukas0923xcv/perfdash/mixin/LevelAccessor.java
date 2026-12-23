package io.github.lukas0923xcv.perfdash.mixin;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

/** The block entities that tick, for the lag finder. */
@Mixin(Level.class)
public interface LevelAccessor {
    @Accessor("blockEntityTickers")
    List<TickingBlockEntity> perfdash$blockEntityTickers();
}
