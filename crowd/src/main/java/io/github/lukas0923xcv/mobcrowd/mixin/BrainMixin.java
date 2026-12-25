package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.lukas0923xcv.mobcrowd.Agenda;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.schedule.Activity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Brain.class)
public abstract class BrainMixin<E extends LivingEntity> {
    @Shadow
    @Final
    private Map<Integer, Map<Activity, Set<BehaviorControl<? super E>>>> availableBehaviorsByPriority;
    @Shadow
    @Final
    private Set<Activity> activeActivities;
    @Unique
    private Agenda<E> mobcrowd$agenda;

    @Inject(method = {"addActivity", "removeAllBehaviors"}, at = @At("RETURN"))
    private void mobcrowd$onBehaviorsChanged(CallbackInfo ci) {
        this.mobcrowd$agenda = null;
    }

    @WrapMethod(method = "startEachNonRunningBehavior")
    private void mobcrowd$start(ServerLevel level, E body, Operation<Void> original) {
        if (Agenda.ENABLED) {
            this.mobcrowd$agenda().start(level, body, level.getGameTime(), this.activeActivities);
        } else {
            original.call(level, body);
        }
    }

    @WrapMethod(method = "getRunningBehaviors")
    private List<BehaviorControl<? super E>> mobcrowd$running(Operation<List<BehaviorControl<? super E>>> original) {
        return Agenda.ENABLED ? this.mobcrowd$agenda().running() : original.call();
    }

    @Unique
    private Agenda<E> mobcrowd$agenda() {
        Agenda<E> agenda = this.mobcrowd$agenda;
        if (agenda == null) {
            agenda = new Agenda<>(this.availableBehaviorsByPriority);
            this.mobcrowd$agenda = agenda;
        }
        return agenda;
    }
}
