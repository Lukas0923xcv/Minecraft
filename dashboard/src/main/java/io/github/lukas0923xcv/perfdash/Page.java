package io.github.lukas0923xcv.perfdash;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.common.ClientboundClearDialogPacket;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.CommonButtonData;
import net.minecraft.server.dialog.CommonDialogData;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.DialogAction;
import net.minecraft.server.dialog.Input;
import net.minecraft.server.dialog.MultiActionDialog;
import net.minecraft.server.dialog.action.Action;
import net.minecraft.server.dialog.action.StaticAction;
import net.minecraft.server.dialog.body.DialogBody;
import net.minecraft.server.dialog.body.PlainMessage;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A full-screen page of the dashboard, shown with vanilla's own dialog screen, so no client mod is needed.
 *
 * Every link and button runs a /dashboard command and the server answers with the next page. None of these
 * commands may be hidden behind requires(): the client would then ask "run this command?" on every click. Pages for
 * operators check the permission when they run instead.
 */
final class Page {
    /** Text width in pixels. The smallest window Minecraft allows is 320 wide. */
    static final int WIDTH = 300;
    private static final int PADDING = 4; // the client adds this around each text block

    private final Component title;
    private final List<Component> lines = new ArrayList<>();
    private final List<DialogBody> body = new ArrayList<>();
    private final List<Input> inputs = new ArrayList<>();
    private final List<ActionButton> buttons = new ArrayList<>();
    private final int columns;
    private int widest;

    Page(Component title, int columns) {
        this.title = title;
        this.columns = columns;
    }

    Page line(Component line) {
        lines.add(line);
        return this;
    }

    Page line(Row row) {
        widest = Math.max(widest, row.width());
        return line(row.build(WIDTH));
    }

    Page lines(List<? extends Component> more) {
        lines.addAll(more);
        return this;
    }

    /** Width of the widest row. More than {@link #WIDTH} would wrap. */
    int widest() {
        return widest;
    }

    Page blank() {
        return line(Component.empty());
    }

    /** Ends the text block. The client leaves a gap of about two lines before whatever follows. */
    Page endBlock() {
        if (lines.isEmpty()) return this;
        MutableComponent text = Component.empty();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) text.append("\n");
            text.append(lines.get(i));
        }
        body.add(new PlainMessage(text, WIDTH + 2 * PADDING));
        lines.clear();
        return this;
    }

    Page input(Input input) {
        inputs.add(input);
        return this;
    }

    Page button(String label, String tooltip, String command) {
        return button(Component.literal(label), tooltip, new StaticAction(new ClickEvent.RunCommand(command)));
    }

    Page button(Component label, String tooltip, Action action) {
        int width = (WIDTH - 2 * (columns - 1)) / columns;
        buttons.add(new ActionButton(new CommonButtonData(label, Optional.of(Component.literal(tooltip)), width), Optional.of(action)));
        return this;
    }

    /** Clickable text. */
    static Style link(String command, String tooltip) {
        return Style.EMPTY.withClickEvent(new ClickEvent.RunCommand(command))
                .withHoverEvent(new HoverEvent.ShowText(Component.literal(tooltip)));
    }

    Dialog toDialog() {
        endBlock();
        // NONE keeps the page open until the server sends the next one, so nothing flickers in between.
        CommonDialogData common = new CommonDialogData(title, Optional.empty(), true, false, DialogAction.NONE,
                List.copyOf(body), List.copyOf(inputs));
        // NONE also applies to this button, so without a command it would do nothing.
        ActionButton close = new ActionButton(new CommonButtonData(CommonComponents.GUI_DONE, 150),
                Optional.of(new StaticAction(new ClickEvent.RunCommand("/dashboard close"))));
        return new MultiActionDialog(common, List.copyOf(buttons), Optional.of(close), columns);
    }

    void show(ServerPlayer player) {
        player.openDialog(Holder.direct(toDialog()));
    }

    static void close(ServerPlayer player) {
        player.connection.send(ClientboundClearDialogPacket.INSTANCE);
    }

    /** The same page as text, for the console. */
    List<String> toText() {
        endBlock();
        List<String> out = new ArrayList<>();
        out.add(title.getString());
        for (DialogBody block : body) {
            if (block instanceof PlainMessage(Component contents, int ignored)) {
                contents.getString().lines().map(String::stripTrailing).forEach(out::add);
            }
        }
        return out;
    }
}
