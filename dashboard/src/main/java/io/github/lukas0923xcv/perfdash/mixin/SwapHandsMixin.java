package io.github.lukas0923xcv.perfdash.mixin;

import io.github.lukas0923xcv.perfdash.PerfDash;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Key combination for vanilla clients: Sneak + "Swap item with offhand" (Shift+F
 * by default). The client sends the swap as a player-action packet, so the
 * server can see it without any client mod. While sneaking, the swap is
 * cancelled and the dashboard is toggled instead.
 *
 * Within one tick the client sends the swap before the sneak state, so pressing
 * both keys together (or at a low frame rate, where key presses arrive in one
 * batch) looks like a plain swap followed by a sneak. When sneak follows a swap
 * within the same or the next client tick, the swap is undone and counted as the
 * key combination.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class SwapHandsMixin {
    @Shadow
    public ServerPlayer player;

    /** Client ticks in which a sneak still turns the last swap into the key combination. */
    @Unique
    private static final int PERFDASH$COMBO_TICKS = 2;

    @Unique
    private int perfdash$comboTicksLeft;
    @Unique
    private int perfdash$swapSlot;
    @Unique
    private ItemStack perfdash$mainBeforeSwap = ItemStack.EMPTY;
    @Unique
    private ItemStack perfdash$offBeforeSwap = ItemStack.EMPTY;

    @Inject(method = "handlePlayerAction", at = @At("HEAD"), cancellable = true)
    private void perfdash$toggleOnSneakSwap(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
        if (packet.getAction() != ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND) return;
        // Vanilla first receives the packet on a network thread and re-queues it
        // onto the server thread; only act on the server thread.
        if (!this.player.level().getServer().isSameThread()) return;
        if (!this.player.isShiftKeyDown()) {
            this.perfdash$comboTicksLeft = PERFDASH$COMBO_TICKS;
            this.perfdash$swapSlot = this.player.getInventory().getSelectedSlot();
            this.perfdash$mainBeforeSwap = this.player.getMainHandItem();
            this.perfdash$offBeforeSwap = this.player.getOffhandItem();
            return;
        }
        ci.cancel();
        PerfDash.toggle(this.player);
    }

    // The TAIL hooks only run on the server thread: on the network thread vanilla
    // leaves these methods with an exception after re-queueing the packet.

    @Inject(method = "handlePlayerInput", at = @At("TAIL"))
    private void perfdash$toggleOnSwapThenSneak(ServerboundPlayerInputPacket packet, CallbackInfo ci) {
        if (this.perfdash$comboTicksLeft == 0 || !packet.input().shift()) return;
        ItemStack main = this.perfdash$mainBeforeSwap;
        ItemStack off = this.perfdash$offBeforeSwap;
        perfdash$forgetSwap();
        if (this.player.isSpectator()) return;
        // Undo only if both hands still hold exactly what the swap put there.
        if (this.player.getInventory().getSelectedSlot() != this.perfdash$swapSlot
                || this.player.getMainHandItem() != off || this.player.getOffhandItem() != main) return;
        this.player.setItemInHand(InteractionHand.MAIN_HAND, main);
        this.player.setItemInHand(InteractionHand.OFF_HAND, off);
        PerfDash.toggle(this.player);
    }

    @Inject(method = "handleClientTickEnd", at = @At("TAIL"))
    private void perfdash$countComboTicks(ServerboundClientTickEndPacket packet, CallbackInfo ci) {
        if (this.perfdash$comboTicksLeft > 0 && --this.perfdash$comboTicksLeft == 0) perfdash$forgetSwap();
    }

    @Unique
    private void perfdash$forgetSwap() {
        this.perfdash$comboTicksLeft = 0;
        this.perfdash$mainBeforeSwap = ItemStack.EMPTY;
        this.perfdash$offBeforeSwap = ItemStack.EMPTY;
    }
}
