package io.github.lukas0923xcv.perfdash;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.BlankFormat;
import net.minecraft.network.chat.numbers.FixedFormat;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundResetScorePacket;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Draws the dashboard into one player's sidebar using plain vanilla scoreboard
 * packets that are sent only to that player. The server's real scoreboard is
 * never touched, so nobody else sees it and vanilla clients need nothing.
 */
final class Sidebar {
    static final String OBJECTIVE = "perfdash";
    static final int MAX_LINES = 15; // vanilla sidebar limit

    private static final Scoreboard DUMMY_BOARD = new Scoreboard();
    /** The bar is the widest line, so it fixes the panel width. */
    private static final int BAR_CELLS = 20;
    private static final double IDLE_CORE_PCT = 5;

    /** One row: text on the left, value (may be null) in the right-aligned score column. */
    record Line(Component text, Component value) {
        NumberFormat format() {
            return value == null ? BlankFormat.INSTANCE : new FixedFormat(value);
        }

        Component asText() {
            return value == null ? text : Component.empty().append(text).append("  ").append(value);
        }
    }

    private Sidebar() {
    }

    private static Objective objective(Component title) {
        return new Objective(DUMMY_BOARD, OBJECTIVE, ObjectiveCriteria.DUMMY, title,
                ObjectiveCriteria.RenderType.INTEGER, false, BlankFormat.INSTANCE);
    }

    static void show(ServerPlayer player, List<Line> lines, Component title) {
        showPackets(lines, title).forEach(player.connection::send);
    }

    /** Sends the lines; removes leftover lines if the list got shorter. Returns the new line count. */
    static int update(ServerPlayer player, List<Line> lines, int previousCount, Component title) {
        updatePackets(lines, previousCount, title).forEach(player.connection::send);
        return Math.min(lines.size(), MAX_LINES);
    }

    static void hide(ServerPlayer player) {
        // Restore the server's own sidebar objective, if the server has one.
        Objective real = player.level().getServer().getScoreboard().getDisplayObjective(DisplaySlot.SIDEBAR);
        hidePackets(real).forEach(player.connection::send);
    }

    // Packet builders (separate so /dashboard selftest can round-trip them through the codecs)

    static List<Packet<?>> showPackets(List<Line> lines, Component title) {
        List<Packet<?>> out = new ArrayList<>();
        Objective obj = objective(title);
        out.add(new ClientboundSetObjectivePacket(obj, ClientboundSetObjectivePacket.METHOD_ADD));
        out.add(new ClientboundSetDisplayObjectivePacket(DisplaySlot.SIDEBAR, obj));
        out.addAll(updatePackets(lines, 0, title));
        return out;
    }

    static List<Packet<?>> updatePackets(List<Line> lines, int previousCount, Component title) {
        List<Packet<?>> out = new ArrayList<>();
        out.add(new ClientboundSetObjectivePacket(objective(title), ClientboundSetObjectivePacket.METHOD_CHANGE));
        int n = Math.min(lines.size(), MAX_LINES);
        for (int i = 0; i < n; i++) {
            // Sidebar sorts by score, highest first: line i gets score (MAX_LINES - i).
            out.add(new ClientboundSetScorePacket("l" + i, OBJECTIVE, MAX_LINES - i,
                    Optional.of(lines.get(i).text()), Optional.of(lines.get(i).format())));
        }
        for (int i = n; i < previousCount; i++) {
            out.add(new ClientboundResetScorePacket("l" + i, OBJECTIVE));
        }
        return out;
    }

    static List<Packet<?>> hidePackets(Objective serverSidebar) {
        List<Packet<?>> out = new ArrayList<>();
        out.add(new ClientboundSetObjectivePacket(objective(Component.empty()), ClientboundSetObjectivePacket.METHOD_REMOVE));
        if (serverSidebar != null) {
            out.add(new ClientboundSetDisplayObjectivePacket(DisplaySlot.SIDEBAR, serverSidebar));
        }
        return out;
    }

    // ------------------------------------------------------------------ rendering

    /** packVersion: release tag of the installed pack, empty if unknown. */
    static Component title(String packVersion) {
        MutableComponent title = Component.empty()
                .append(Component.literal("⚙ Server load").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        return packVersion.isEmpty() ? title : title.append(label("  " + packVersion));
    }

    /** corePercent: add the exact load per core (console print). */
    static List<Line> render(Sampler.Snapshot s, double tps, double mspt,
                             int entities, int chunks, int players, boolean corePercent) {
        List<Line> out = new ArrayList<>();

        // ---- overall
        boolean sampled = s.processPct() >= 0;
        String used = sampled ? decimal(s.processPct() / 100) + " / " + s.cpus() : "n/a";
        out.add(new Line(Component.literal("Cores").withStyle(ChatFormatting.GRAY, ChatFormatting.BOLD),
                Component.literal(used).withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD)));
        out.add(line(bar(sampled ? s.processPct() / Math.max(1, s.cpus()) : 0)));
        out.add(new Line(
                label("TPS ").append(Component.literal(decimal(tps)).withStyle(
                        tps >= 19.5 ? ChatFormatting.GREEN : tps >= 15 ? ChatFormatting.YELLOW : ChatFormatting.RED)),
                label("MSPT ").append(Component.literal(decimal(mspt)).withStyle(
                        mspt < 25 ? ChatFormatting.GREEN : mspt <= 50 ? ChatFormatting.YELLOW : ChatFormatting.RED))));
        out.add(line(Component.empty()));

        // ---- cores
        double[] cores = s.corePct();
        int perRow = corePercent ? 4 : cores.length <= 8 ? 8 : (cores.length + 1) / 2;
        for (int start = 0; start < cores.length; start += perRow) {
            MutableComponent row = Component.empty();
            for (int c = start; c < Math.min(cores.length, start + perRow); c++) {
                if (c > start) row.append(corePercent ? "   " : " ");
                if (corePercent) row.append(label(c + " "));
                row.append(Component.literal("█").withStyle(cores[c] < IDLE_CORE_PCT ? ChatFormatting.GRAY : loadColor(cores[c])));
                if (corePercent) row.append(Component.literal(String.format(Locale.ROOT, " %.0f%%", cores[c])).withStyle(ChatFormatting.WHITE));
            }
            out.add(line(row));
        }
        if (cores.length == 0) out.add(line(label("Per core: n/a")));
        out.add(line(Component.empty()));

        // ---- types
        for (Sampler.Workload w : Sampler.Workload.values()) {
            double load = s.workloadPct().getOrDefault(w, 0.0) / 100;
            if (load < 0.05) continue;
            out.add(new Line(label(typeName(w)), Component.literal(decimal(load)).withStyle(ChatFormatting.WHITE)));
        }

        // The client centers the sidebar vertically, so a changing line count would move the whole panel.
        while (out.size() < MAX_LINES - 1) out.add(line(Component.empty()));
        out.add(line(label(count(entities) + " entities · " + count(chunks) + " chunks · " + players + " on")));
        return out;
    }

    private static String typeName(Sampler.Workload w) {
        return switch (w) {
            case MAIN -> "Main thread";
            case ENTITIES -> "Mobs";
            case CHUNKS -> "World gen + light";
            default -> w.label;
        };
    }

    private static Line line(Component text) {
        return new Line(text, null);
    }

    private static MutableComponent label(String text) {
        return Component.literal(text).withStyle(ChatFormatting.GRAY);
    }

    private static String decimal(double v) {
        return String.format(Locale.ROOT, "%.1f", v);
    }

    /** Shortened from 10000 up, so the footer stays narrower than the bar. */
    private static String count(int n) {
        return n < 10_000 ? String.valueOf(n) : decimal(n / 1000.0) + "k";
    }

    private static ChatFormatting loadColor(double pct) {
        return pct < 60 ? ChatFormatting.GREEN : pct <= 85 ? ChatFormatting.YELLOW : ChatFormatting.RED;
    }

    private static Component bar(double pct) {
        int filled = (int) Math.round(Math.min(100, pct) / 100 * BAR_CELLS);
        // Both glyphs are 9 px wide in the vanilla font, so the bar length never changes.
        return Component.literal("█".repeat(filled)).withStyle(loadColor(pct))
                .append(Component.literal("▒".repeat(BAR_CELLS - filled)).withStyle(ChatFormatting.GRAY));
    }
}
