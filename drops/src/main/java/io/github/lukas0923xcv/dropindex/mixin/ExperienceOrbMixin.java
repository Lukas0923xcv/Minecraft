package io.github.lukas0923xcv.dropindex.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import io.github.lukas0923xcv.dropindex.DropSearch;
import io.github.lukas0923xcv.dropindex.Dropped;
import io.github.lukas0923xcv.dropindex.Entry;
import io.github.lukas0923xcv.dropindex.ManyCores;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin implements Dropped {
    @Unique
    private volatile Entry dropindex$entry;
    @Shadow
    private int count;

    @Override
    public Entry dropindex$entry() {
        return this.dropindex$entry;
    }

    @Override
    public void dropindex$setEntry(Entry entry) {
        this.dropindex$entry = entry;
    }

    @Inject(method = "setValue", at = @At("RETURN"))
    private void dropindex$onValue(int value, CallbackInfo ci) {
        Entry entry = this.dropindex$entry;
        if (entry != null) {
            entry.onValueChanged();
        }
    }

    @WrapOperation(method = "scanForMerges", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private List<ExperienceOrb> dropindex$search(Level level, EntityTypeTest<Entity, ExperienceOrb> type, AABB box,
                                                 Predicate<? super ExperienceOrb> selector, Operation<List<ExperienceOrb>> original) {
        ExperienceOrb self = (ExperienceOrb) (Object) this;
        return DropSearch.orbs(level, self.getId(), self.getValue(), box, selector, () -> original.call(level, type, box, selector));
    }

    /** New XP is first added to an orb that is already there. */
    @WrapOperation(method = "tryMergeToExisting", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ServerLevel;getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private static List<ExperienceOrb> dropindex$searchExisting(ServerLevel level, EntityTypeTest<Entity, ExperienceOrb> type, AABB box,
                                                                Predicate<? super ExperienceOrb> selector,
                                                                Operation<List<ExperienceOrb>> original,
                                                                @Local(argsOnly = true) int value, @Local(ordinal = 1) int id) {
        return DropSearch.orbs(level, id, value, box, selector, () -> original.call(level, type, box, selector));
    }

    /** As with items, see {@link ItemEntityMixin}. */
    @WrapMethod(method = "merge")
    private void dropindex$mergeLocked(ExperienceOrb other, Operation<Void> original) {
        if (!ManyCores.ACTIVE) {
            original.call(other);
            return;
        }
        ExperienceOrb self = (ExperienceOrb) (Object) this;
        boolean selfFirst = self.getId() < other.getId();
        synchronized (selfFirst ? self : other) {
            synchronized (selfFirst ? other : self) {
                if (!self.isRemoved() && !other.isRemoved()) {
                    original.call(other);
                }
            }
        }
    }

    @WrapMethod(method = "playerTouch")
    private void dropindex$touchLocked(Player player, Operation<Void> original) {
        if (!ManyCores.ACTIVE) {
            original.call(player);
            return;
        }
        synchronized (this) {
            if (!((ExperienceOrb) (Object) this).isRemoved()) {
                original.call(player);
            }
        }
    }

    /** Several mobs can die next to the same orb. If the orb is gone by now, the XP gets a new one. */
    @WrapOperation(method = "tryMergeToExisting", at = @At(value = "FIELD", opcode = 181, // PUTFIELD
        target = "Lnet/minecraft/world/entity/ExperienceOrb;count:I"))
    private static void dropindex$countLocked(ExperienceOrb orb, int count, Operation<Void> original, @Share("gone") LocalBooleanRef gone) {
        if (!ManyCores.ACTIVE) {
            original.call(orb, count);
            return;
        }
        synchronized (orb) {
            if (orb.isRemoved()) {
                gone.set(true);
            } else {
                original.call(orb, ((ExperienceOrbMixin) (Object) orb).count + 1);
            }
        }
    }

    @ModifyReturnValue(method = "tryMergeToExisting", at = @At("RETURN"))
    private static boolean dropindex$merged(boolean merged, @Share("gone") LocalBooleanRef gone) {
        return merged && !gone.get();
    }
}
