package io.github.lukas0923xcv.perfdash;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * A column chart made of text. It uses Minecraft's "uniform" font, where all block characters from
 * one to eight eighths are equally wide.
 */
final class Chart {
    static final int COLUMN_PIXELS = 5;
    private static final Style FONT = Style.EMPTY.withFont(new FontDescription.Resource(Identifier.withDefaultNamespace("uniform")));
    private static final String EIGHTHS = "▁▂▃▄▅▆▇█";

    private Chart() {
    }

    /**
     * @param top   value of a full column
     * @param color color per column
     * @param hover text shown when the mouse is over a column, null for none
     * @return one line per row, top row first
     */
    static List<MutableComponent> render(double[] values, double top, int rows, IntFunction<ChatFormatting> color, IntFunction<Component> hover) {
        List<MutableComponent> lines = new ArrayList<>();
        for (int row = rows - 1; row >= 0; row--) {
            MutableComponent line = Component.empty().withStyle(FONT);
            for (int i = 0; i < values.length; i++) {
                boolean known = !Double.isNaN(values[i]);
                // A known value always shows at least one eighth, so zero differs from "no data".
                int eighths = known ? Math.max(1, (int) Math.round(Math.min(1, values[i] / top) * rows * 8)) : 0;
                int here = Math.clamp(eighths - row * 8L, 0, 8);
                // A bold space is 5 pixels wide, as wide as a block.
                MutableComponent cell = here == 0
                        ? Component.literal(" ").withStyle(ChatFormatting.BOLD)
                        : Component.literal(EIGHTHS.substring(here - 1, here)).withStyle(color.apply(i));
                if (hover != null) {
                    HoverEvent tip = new HoverEvent.ShowText(hover.apply(i));
                    cell.withStyle(style -> style.withHoverEvent(tip));
                }
                line.append(cell);
            }
            lines.add(line);
        }
        return lines;
    }
}
