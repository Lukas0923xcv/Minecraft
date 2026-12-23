package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.SculkSpreader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * With Async, mobs die on several threads at once, and all that die near a sculk catalyst add to its
 * list of charges. That list isn't made for several threads: a mob's death broke off halfway with an
 * error. Nothing else is locked while this lock is held, so it can't freeze the server.
 */
@Mixin(SculkSpreader.class)
public abstract class SculkSpreaderMixin {
    @Unique
    private final Object mobcrowd$charges = new Object();

    @WrapMethod(method = "addCursors")
    private void mobcrowd$addCursors(BlockPos pos, int charge, Operation<Void> original) {
        synchronized (this.mobcrowd$charges) {
            original.call(pos, charge);
        }
    }
}
