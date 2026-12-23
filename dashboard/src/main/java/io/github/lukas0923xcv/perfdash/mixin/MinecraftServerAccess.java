package io.github.lukas0923xcv.perfdash.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** For LoadTest.dropBacklog. */
@Mixin(MinecraftServer.class)
public interface MinecraftServerAccess {
    @Accessor("nextTickTimeNanos")
    void perfdash$setNextTickTimeNanos(long nanos);
}
