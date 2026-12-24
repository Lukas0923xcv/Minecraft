package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.dropindex.DropSearch;
import io.github.lukas0923xcv.dropindex.Dropped;
import io.github.lukas0923xcv.dropindex.Entry;
import io.github.lukas0923xcv.dropindex.ManyCores;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin implements Dropped {
    @Unique
    private volatile Entry dropindex$entry;

    @Shadow
    private int age;
    @Shadow
    private int pickupDelay;

    @Shadow
    protected abstract boolean isMergable();

    @Override
    public Entry dropindex$entry() {
        return this.dropindex$entry;
    }

    @Override
    public void dropindex$setEntry(Entry entry) {
        this.dropindex$entry = entry;
    }

    @Inject(method = "setItem", at = @At("RETURN"))
    private void dropindex$onItem(ItemStack stack, CallbackInfo ci) {
        Entry entry = this.dropindex$entry;
        if (entry != null) {
            entry.onStackChanged(stack);
        }
    }

    @WrapOperation(method = "mergeWithNeighbours", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private List<ItemEntity> dropindex$search(Level level, Class<ItemEntity> type, AABB box, Predicate<? super ItemEntity> selector,
                                              Operation<List<ItemEntity>> original) {
        return DropSearch.items(level, (ItemEntity) (Object) this, box, selector, () -> original.call(level, type, box, selector));
    }

    /**
     * Async locks an item while a mob picks it up, but not while it merges. A mob on another thread could take one of
     * the two in between, and then items get lost or appear twice.
     */
    @WrapMethod(method = "tryToMerge")
    private void dropindex$mergeLocked(ItemEntity other, Operation<Void> original) {
        ItemEntity self = (ItemEntity) (Object) this;
        boolean selfFirst = self.getId() < other.getId();
        synchronized (selfFirst ? self : other) {
            synchronized (selfFirst ? other : self) {
                if (this.isMergable() && ((ItemEntityMixin) (Object) other).isMergable()) {
                    original.call(other);
                }
            }
        }
    }

    @WrapMethod(method = "playerTouch")
    private void dropindex$touchLocked(Player player, Operation<Void> original) {
        synchronized (this) {
            if (!((ItemEntity) (Object) this).isRemoved()) {
                original.call(player);
            }
        }
    }

    /** A shulker box that burns or is blown up drops its contents, so nobody may pick it up meanwhile. */
    @WrapMethod(method = "hurtServer")
    private boolean dropindex$hurtLocked(ServerLevel level, DamageSource source, float damage, Operation<Boolean> original) {
        if (!ManyCores.ACTIVE) {
            return original.call(level, source, damage);
        }
        synchronized (this) {
            return !((ItemEntity) (Object) this).isRemoved() && original.call(level, source, damage);
        }
    }

    /**
     * A merge on another thread gives the item the lower age and the longer pickup delay of the two. Counting on from
     * the value read before that would undo it, and the item would vanish too early.
     */
    @WrapOperation(method = "tick", at = @At(value = "FIELD", opcode = 181, // PUTFIELD
        target = "Lnet/minecraft/world/entity/item/ItemEntity;age:I"))
    private void dropindex$countAge(ItemEntity self, int age, Operation<Void> original) {
        if (!ManyCores.ACTIVE) {
            original.call(self, age);
            return;
        }
        synchronized (this) {
            if (this.age != -32768) { // never vanishes
                original.call(self, this.age + 1);
            }
        }
    }

    @WrapOperation(method = "tick", at = @At(value = "FIELD", opcode = 181,
        target = "Lnet/minecraft/world/entity/item/ItemEntity;pickupDelay:I"))
    private void dropindex$countDelay(ItemEntity self, int delay, Operation<Void> original) {
        if (!ManyCores.ACTIVE) {
            original.call(self, delay);
            return;
        }
        synchronized (this) {
            if (this.pickupDelay > 0 && this.pickupDelay != 32767) { // can never be picked up
                original.call(self, this.pickupDelay - 1);
            }
        }
    }

    /** A younger stack may have been added since the age was compared. */
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", ordinal = 1,
        target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V"))
    private void dropindex$vanish(ItemEntity self, Operation<Void> original) {
        if (!ManyCores.ACTIVE) {
            original.call(self);
            return;
        }
        synchronized (this) {
            if (this.age >= 6000) {
                original.call(self);
            }
        }
    }
}
