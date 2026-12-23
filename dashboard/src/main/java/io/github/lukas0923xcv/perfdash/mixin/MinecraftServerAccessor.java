package io.github.lukas0923xcv.perfdash.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Tells whether the server is paused because nobody is online; vanilla has no getter for it. */
@Mixin(MinecraftServer.class)
public interface MinecraftServerAccessor {
    @Accessor("emptyTicks")
    int perfdash$emptyTicks();
}
