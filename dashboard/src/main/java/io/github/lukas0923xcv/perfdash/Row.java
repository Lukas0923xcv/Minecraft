package io.github.lukas0923xcv.perfdash;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

/**
 * One line of a dashboard page with columns at exact pixel positions.
 *
 * Dialogs center every line on its own, and the default font is proportional. So each row is padded to the same
 * width with spaces: a normal one is 4 pixels wide, a bold one 5, which adds up to every width from 12 on.
 */
final class Row {
    /** Advance widths of ' ' to '~' in the vanilla default font. */
    private static final String WIDTHS =
            "42466662444626266666666666225656766666666466666666666666666464663666665662653666666646666664247";

    private final MutableComponent out = Component.empty();
    private int width;

    static int width(String text, boolean bold) {
        int w = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < ' ' || c > '~') throw new IllegalArgumentException("no known width for '" + c + "' in: " + text);
            w += WIDTHS.charAt(c - ' ') - '0' + (bold ? 1 : 0);
        }
        return w;
    }

    Row text(String text, ChatFormatting... format) {
        return text(text, Style.EMPTY.applyFormats(format));
    }

    Row text(String text, Style style) {
        out.append(Component.literal(text).withStyle(style));
        width += width(text, style.isBold());
        return this;
    }

    /** Moves to a pixel position. If the text is already there, only a normal space is added. */
    Row to(int x) {
        int gap = x - width;
        int bold = Math.floorMod(gap, 4);
        int normal = (gap - 5 * bold) / 4;
        if (gap < 4 || gap < 5 * bold) {
            bold = 0;
            normal = Math.max(1, gap / 4);
        }
        if (normal > 0) out.append(" ".repeat(normal));
        if (bold > 0) out.append(Component.literal(" ".repeat(bold)).withStyle(ChatFormatting.BOLD));
        width += 4 * normal + 5 * bold;
        return this;
    }

    /** Right-aligned text that ends at x. */
    Row endingAt(int x, String text, ChatFormatting... format) {
        return endingAt(x, text, Style.EMPTY.applyFormats(format));
    }

    Row endingAt(int x, String text, Style style) {
        return to(x - width(text, style.isBold())).text(text, style);
    }

    int width() {
        return width;
    }

    MutableComponent build() {
        return out;
    }

    /** Pads to the full line width, which keeps the row left-aligned. */
    MutableComponent build(int lineWidth) {
        if (width < lineWidth) to(lineWidth);
        return out;
    }
}
