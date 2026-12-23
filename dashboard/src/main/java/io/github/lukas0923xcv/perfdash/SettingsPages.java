package io.github.lukas0923xcv.perfdash;

import com.mojang.serialization.JsonOps;
import com.google.gson.JsonPrimitive;
import io.github.lukas0923xcv.perfdash.Settings.Setting;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dialog.Input;
import net.minecraft.server.dialog.action.CommandTemplate;
import net.minecraft.server.dialog.action.ParsedTemplate;
import net.minecraft.server.dialog.input.NumberRangeInput;

import java.util.Optional;

/** The list of settings, and a page for each of them. Only for operators of the highest level. */
final class SettingsPages {
    private static final int NOW_X = 200;
    private static final int PACK_X = 250;

    private SettingsPages() {
    }

    static Page list(Component title, MinecraftServer server) {
        Page page = new Page(title, 3);
        page.line(new Row().text("Click a setting to change it. All of them apply at once.", ChatFormatting.GRAY)).blank();
        page.line(new Row().text("Setting", ChatFormatting.GRAY).endingAt(NOW_X, "Now", ChatFormatting.GRAY)
                .endingAt(PACK_X, "Pack", ChatFormatting.GRAY).endingAt(Page.WIDTH, "Vanilla", ChatFormatting.GRAY));
        boolean marked = false;
        for (Setting s : Settings.all()) {
            int now = s.get().apply(server);
            boolean mark = s.changesGameplay(now);
            marked |= mark;
            Row row = new Row().text(s.name(), Page.link("/dashboard settings " + s.id(), String.join("\n", s.effect()))
                    .applyFormats(ChatFormatting.AQUA, ChatFormatting.UNDERLINE));
            if (mark) row.text(" *", ChatFormatting.YELLOW, ChatFormatting.BOLD);
            row.endingAt(NOW_X, s.text(now), now == s.packDefault() ? ChatFormatting.WHITE : ChatFormatting.YELLOW)
                    .endingAt(PACK_X, s.text(s.packDefault()), ChatFormatting.GRAY)
                    .endingAt(Page.WIDTH, s.hasVanilla() ? s.text(s.vanilla()) : "-", ChatFormatting.GRAY);
            page.line(row);
        }
        page.blank();
        if (marked) {
            page.line(new Row().text("*", ChatFormatting.YELLOW, ChatFormatting.BOLD)
                    .text(" The game plays differently from vanilla with this value.", ChatFormatting.GRAY));
        }
        page.button("Back", "To the start page", "/dashboard menu");
        page.button("Refresh", "Load the current values", "/dashboard settings");
        return page;
    }

    static Page one(Component title, MinecraftServer server, Setting s) {
        int now = s.get().apply(server);
        Page page = new Page(title, 3);
        page.line(new Row().text(s.name(), ChatFormatting.WHITE, ChatFormatting.BOLD)).blank();
        for (String line : s.effect()) page.line(new Row().text(line, ChatFormatting.GRAY));
        page.blank();
        Row values = new Row().text("Now ", ChatFormatting.GRAY).text(s.text(now), ChatFormatting.WHITE)
                .to(100).text("Pack ", ChatFormatting.GRAY).text(s.text(s.packDefault()), ChatFormatting.WHITE);
        if (s.hasVanilla()) values.to(200).text("Vanilla ", ChatFormatting.GRAY).text(s.text(s.vanilla()), ChatFormatting.WHITE);
        page.line(values);
        if (s.gameplay()) {
            page.line(new Row().text(s.changesGameplay(now) ? "The game plays differently from vanilla with this value."
                    : "Any other value than vanilla's changes how the game plays.", ChatFormatting.YELLOW));
        }

        page.button("Back", "To all settings", "/dashboard settings");
        String set = "/dashboard settings " + s.id() + " ";
        if (s.isSwitch()) {
            boolean on = now == Settings.ON;
            page.button(on ? "Turn off" : "Turn on", "Applies at once", set + (on ? "off" : "on"));
        } else {
            // The slider snaps to steps counted from its start value, so that one has to be on a step itself.
            float start = Math.clamp(Math.round((float) (now - s.min()) / s.step()) * s.step() + s.min(), s.min(), s.max());
            page.input(new Input("value", new NumberRangeInput(Page.WIDTH, Component.literal(s.name()), "options.generic_value",
                    new NumberRangeInput.RangeInfo(s.min(), s.max(), Optional.of(start), Optional.of((float) s.step())))));
            page.button(Component.literal("Save"), "Applies at once", new CommandTemplate(template(set + "$(value)")));
        }
        page.button("Reset", "Back to the pack's default: " + s.text(s.packDefault()), set + "reset");
        return page;
    }

    private static ParsedTemplate template(String text) {
        return ParsedTemplate.CODEC.parse(JsonOps.INSTANCE, new JsonPrimitive(text)).getOrThrow();
    }

    /** Null if text is no allowed value. The slider sends numbers such as "12" or "12.0". */
    static Integer parse(Setting s, String text) {
        if (text.equals("reset")) return s.packDefault();
        if (s.isSwitch()) return text.equals("on") ? Integer.valueOf(Settings.ON) : text.equals("off") ? Integer.valueOf(Settings.OFF) : null;
        try {
            double value = Double.parseDouble(text);
            return value == Math.rint(value) && value >= s.min() && value <= s.max() ? (int) value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static String allowed(Setting s) {
        return s.isSwitch() ? "on, off or reset" : "a whole number from " + s.min() + " to " + s.max() + ", or reset";
    }
}
