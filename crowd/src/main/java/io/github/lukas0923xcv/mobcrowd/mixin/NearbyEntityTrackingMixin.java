package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.mobcrowd.Spread;
import io.github.lukas0923xcv.mobcrowd.Tracked;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * VMP looks at every entity near a player once per tick, on the server thread, and sends what changed. Here VMP still
 * finds out which entities that are, and {@link Spread} does the rest. The steps for one entity stay in VMP's order.
 */
@Pseudo
@Mixin(targets = "com.ishland.vmp.common.playerwatching.NearbyEntityTracking", remap = false)
public abstract class NearbyEntityTrackingMixin {
    @Unique
    private DistanceManager mobcrowd$distances;
    @Unique
    private List<Tracked> mobcrowd$work = new ArrayList<>();

    @Inject(method = "tick", at = @At("HEAD"))
    private void mobcrowd$remember(@Coerce DistanceManager distances, CallbackInfo ci) {
        this.mobcrowd$distances = distances;
    }

    /** The first iterator adds the entities that are old enough to the chunks, the second ticks, the third updates. */
    @WrapOperation(method = "tickStaging", at = @At(value = "INVOKE", ordinal = 1,
        target = "Lit/unimi/dsi/fastutil/objects/ObjectLinkedOpenHashSet;iterator()Lit/unimi/dsi/fastutil/objects/ObjectListIterator;"))
    private ObjectListIterator<?> mobcrowd$syncYoung(ObjectLinkedOpenHashSet<?> staged, Operation<ObjectListIterator<?>> original) {
        if (!Spread.ACTIVE) {
            return original.call(staged);
        }
        List<Tracked> young = new ArrayList<>(staged.size());
        for (Object entry : staged) {
            young.add(Spread.trackerOf(entry));
        }
        mobcrowd$run(young, tracked -> tracked.mobcrowd$syncYoung(this.mobcrowd$distances));
        return ObjectLists.emptyList().listIterator();
    }

    @WrapOperation(method = "tickStaging", at = @At(value = "INVOKE", ordinal = 2,
        target = "Lit/unimi/dsi/fastutil/objects/ObjectLinkedOpenHashSet;iterator()Lit/unimi/dsi/fastutil/objects/ObjectListIterator;"))
    private ObjectListIterator<?> mobcrowd$alreadyUpdated(ObjectLinkedOpenHashSet<?> staged, Operation<ObjectListIterator<?>> original) {
        return Spread.ACTIVE ? ObjectLists.emptyList().listIterator() : original.call(staged);
    }

    @Inject(method = "handleTracker", at = @At("HEAD"), cancellable = true)
    private void mobcrowd$later(ServerPlayer player, boolean playerMoved, @Coerce Object tracker, CallbackInfo ci) {
        if (Spread.ACTIVE) {
            if (((Tracked) tracker).mobcrowd$near(player, playerMoved)) {
                this.mobcrowd$work.add((Tracked) tracker);
            }
            ci.cancel();
        }
    }

    /** VMP's own list of these entities stays empty, so its last loop has nothing to do. */
    @Inject(method = "tick0", at = @At("RETURN"))
    private void mobcrowd$syncNear(CallbackInfo ci) {
        if (!this.mobcrowd$work.isEmpty()) {
            // Waiting for the other threads can load a chunk, and a player leaving there would start this tick again.
            List<Tracked> work = this.mobcrowd$work;
            this.mobcrowd$work = new ArrayList<>(work.size());
            mobcrowd$run(work, tracked -> tracked.mobcrowd$syncNear(this.mobcrowd$distances));
        }
    }

    @Unique
    private static void mobcrowd$run(List<Tracked> all, Consumer<Tracked> action) {
        List<Tracked> any = new ArrayList<>(all.size());
        for (Tracked tracked : all) {
            if (tracked.mobcrowd$needsServerThread()) {
                action.accept(tracked);
            } else {
                any.add(tracked);
            }
        }
        Spread.forEach(any, action);
    }
}
