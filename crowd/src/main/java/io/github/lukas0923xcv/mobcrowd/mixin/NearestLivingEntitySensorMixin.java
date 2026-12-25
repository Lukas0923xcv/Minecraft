package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import io.github.lukas0923xcv.mobcrowd.Nearest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A mob with a brain sorts all mobs within 16 blocks once per second. Async replaces the method, so this comes later. */
@Mixin(value = NearestLivingEntitySensor.class, priority = 2000)
public abstract class NearestLivingEntitySensorMixin {
    @WrapOperation(method = "doTick", at = @At(value = "INVOKE", target = "Ljava/util/List;sort(Ljava/util/Comparator;)V"))
    private void mobcrowd$sort(List<LivingEntity> mobs, Comparator<LivingEntity> byDistance, Operation<Void> original,
                               @Local(argsOnly = true) LivingEntity body) {
        if (!MobCrowd.ENABLED) {
            original.call(mobs, byDistance);
            return;
        }
        List<LivingEntity> sorted = null;
        if (MobCrowd.VERIFY) {
            sorted = new ArrayList<>(mobs);
            original.call(sorted, byDistance);
        }
        if (!Nearest.sort(mobs, body)) {
            original.call(mobs, byDistance);
        }
        if (MobCrowd.VERIFY) {
            MobCrowd.verifyOrder(body, mobs, sorted);
        }
    }
}
