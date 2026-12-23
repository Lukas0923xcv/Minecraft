package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import io.github.lukas0923xcv.mobcrowd.PushScope;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = AbstractBoat.class, priority = 2000)
public abstract class AbstractBoatMixin {
    @Shadow
    protected abstract int getMaxPassengers();

    /**
     * The boat goes through this list right away and pushes everything in it. The fast push takes its share
     * here already, and the list has what is left for vanilla.
     */
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private List<Entity> mobcrowd$pushNeighbours(Level level, Entity self, AABB box, Predicate<Entity> filter, Operation<List<Entity>> original) {
        if (!MobCrowd.ENABLED || !(level instanceof ServerLevelAccessor serverLevel)) {
            return original.call(level, self, box, filter);
        }
        PushScope scope = PushScope.get();
        scope.begin(self);
        try {
            scope.findPushable(serverLevel, self, box, filter);
            return scope.pushAllByBoat(self.getPassengers().size() < this.getMaxPassengers()
                && !(((AbstractBoat) self).getControllingPassenger() instanceof Player));
        } finally {
            scope.end();
        }
    }
}
