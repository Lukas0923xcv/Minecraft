package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import io.github.lukas0923xcv.mobcrowd.Room;
import io.github.lukas0923xcv.mobcrowd.Viewer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.Sensor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A piglin or hoglin checks the line of sight to every mob nearby, and one that looks for items to all it wants. */
@Mixin(Sensor.class)
public abstract class SensorMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/ai/sensing/Sensor;doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;)V"))
    private void mobcrowd$lookAround(Sensor<?> sensor, ServerLevel level, LivingEntity body, Operation<Void> original) {
        if (!MobCrowd.ENABLED) {
            original.call(sensor, level, body);
            return;
        }
        ((Viewer) body).mobcrowd$setRoom(new Room(level, body));
        try {
            original.call(sensor, level, body);
        } finally {
            ((Viewer) body).mobcrowd$setRoom(null);
        }
    }
}
