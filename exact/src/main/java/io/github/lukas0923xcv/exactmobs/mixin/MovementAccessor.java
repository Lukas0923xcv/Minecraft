package io.github.lukas0923xcv.exactmobs.mixin;

import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.world.entity.Entity$Movement")
public interface MovementAccessor {
    @Accessor("from")
    Vec3 exact$from();

    @Accessor("to")
    Vec3 exact$to();
}
