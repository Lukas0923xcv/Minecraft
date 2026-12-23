package io.github.lukas0923xcv.dropindex.mixin;

import io.github.lukas0923xcv.dropindex.CountedStack;
import io.github.lukas0923xcv.dropindex.Entry;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A player who picks up part of a stack changes the count of the stack, without telling the dropped item. */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements CountedStack {
    @Unique
    private Entry dropindex$listener;

    @Override
    public Entry dropindex$listener() {
        return this.dropindex$listener;
    }

    @Override
    public void dropindex$setListener(Entry entry) {
        this.dropindex$listener = entry;
    }

    @Inject(method = "setCount", at = @At("RETURN"))
    private void dropindex$onCount(int count, CallbackInfo ci) {
        Entry entry = this.dropindex$listener;
        if (entry != null) {
            entry.onCountChanged((ItemStack) (Object) this);
        }
    }
}
