package io.github.lukas0923xcv.parityprobe.mixin;

import com.mojang.brigadier.CommandDispatcher;
import io.github.lukas0923xcv.parityprobe.ProbeCommand;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Registers the command without Fabric API, so that the vanilla side runs with this helper as its only mod. */
@Mixin(Commands.class)
public abstract class CommandsMixin {
    @Shadow @Final private CommandDispatcher<CommandSourceStack> dispatcher;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void parityprobe$register(Commands.CommandSelection selection, CommandBuildContext context, CallbackInfo ci) {
        ProbeCommand.register(this.dispatcher);
    }
}
