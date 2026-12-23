package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.lukas0923xcv.mobcrowd.CrowdIndex;
import io.github.lukas0923xcv.mobcrowd.IndexedEntity;
import io.github.lukas0923xcv.mobcrowd.PushScope;
import java.lang.invoke.VarHandle;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin implements IndexedEntity {
    @Unique
    private volatile CrowdIndex mobcrowd$index;
    @Unique
    private int mobcrowd$cell;
    @Unique
    private int mobcrowd$slot;
    @Unique
    private long mobcrowd$order;

    @Inject(method = "setBoundingBox", at = @At("RETURN"))
    private void mobcrowd$onBoxChanged(AABB box, CallbackInfo ci) {
        CrowdIndex index = this.mobcrowd$index;
        if (index == null) {
            // pairs with the fence in CrowdIndex.add, which may be adding this mob right now
            VarHandle.fullFence();
            index = this.mobcrowd$index;
        }
        if (index != null) {
            index.moved((Entity) (Object) this);
        }
    }

    /** In {@code neighbour.push(pusher)}: the neighbour was found because it is pushable. */
    @WrapOperation(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", ordinal = 0,
        target = "Lnet/minecraft/world/entity/Entity;isPushable()Z"))
    private boolean mobcrowd$isNeighbourPushable(Entity neighbour, Operation<Boolean> original, @Local(argsOnly = true) Entity pusher) {
        return PushScope.get().covers(pusher) || original.call(neighbour);
    }

    @WrapOperation(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", ordinal = 1,
        target = "Lnet/minecraft/world/entity/Entity;isPushable()Z"))
    private boolean mobcrowd$isPusherPushable(Entity pusher, Operation<Boolean> original) {
        PushScope scope = PushScope.get();
        return scope.covers(pusher) ? scope.isPusherPushable() : original.call(pusher);
    }

    @Override
    public CrowdIndex mobcrowd$index() {
        return this.mobcrowd$index;
    }

    @Override
    public void mobcrowd$setIndex(CrowdIndex index) {
        this.mobcrowd$index = index;
    }

    @Override
    public int mobcrowd$cell() {
        return this.mobcrowd$cell;
    }

    @Override
    public int mobcrowd$slot() {
        return this.mobcrowd$slot;
    }

    @Override
    public void mobcrowd$setPlace(int cell, int slot) {
        this.mobcrowd$cell = cell;
        this.mobcrowd$slot = slot;
    }

    @Override
    public long mobcrowd$order() {
        return this.mobcrowd$order;
    }

    @Override
    public void mobcrowd$setOrder(long order) {
        this.mobcrowd$order = order;
    }
}
