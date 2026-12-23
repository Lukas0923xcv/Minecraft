package io.github.lukas0923xcv.perfdash;

import io.github.lukas0923xcv.perfdash.mixin.LevelAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.phys.AABB;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The lag finder: which kinds of mobs and block entities, and which chunks, keep the server busy.
 *
 * Everyone sees the kinds. Places would give away bases, so chunks, teleport and measuring are for operators.
 */
final class LagFinder {
    static final int SECONDS = 10;
    private static final int KINDS = 8;
    private static final int CHUNKS = 8;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT);
    private static final int COUNT_X = 200;
    private static final int TIME_X = 250;

    /** One line of a list. count and millis are per tick; millis is NaN if nothing was measured. */
    private static final class Entry {
        double count;
        double millis;
        // chunks only
        final Map<Object, Entry> kinds = new HashMap<>();
        ServerLevel level;
        BlockPos at;

        void add(double count, double millis) {
            this.count += count;
            this.millis += millis;
        }

        double weight() {
            return Double.isNaN(millis) ? count : millis;
        }
    }

    private record Lists(Map<Object, Entry> kinds, Map<Object, Entry> chunks) {
        Lists() {
            this(new HashMap<>(), new HashMap<>());
        }

        void add(ServerLevel level, long chunk, Object what, BlockPos at, double count, double millis) {
            kinds.computeIfAbsent(what, k -> new Entry()).add(count, millis);
            Entry c = chunks.computeIfAbsent(new LagTimer.Key(level, chunk, null), k -> new Entry());
            Entry kind = c.kinds.computeIfAbsent(what, k -> new Entry());
            kind.add(count, millis);
            c.add(count, millis);
            // The link leads to the kind that matters most in this chunk.
            if (c.at == null || c.kinds.values().stream().noneMatch(k -> k.weight() > kind.weight())) {
                c.level = level;
                c.at = at;
            }
        }
    }

    private LagFinder() {
    }

    // ------------------------------------------------------------------ pages

    static Page counts(Component title, MinecraftServer server, boolean operator) {
        Lists lists = new Lists();
        for (ServerLevel level : server.getAllLevels()) {
            Map<LagTimer.Key, Entry> cells = new HashMap<>();
            for (Entity entity : level.getAllEntities()) {
                count(cells, level, entity.getType(), entity.blockPosition());
            }
            for (TickingBlockEntity ticker : ((LevelAccessor) level).perfdash$blockEntityTickers()) {
                // Lithium lets idle hoppers, furnaces and so on sleep. Those cost nothing and have no position.
                if (!ticker.isRemoved() && ticker.getPos() != null) count(cells, level, ticker.getType(), ticker.getPos());
            }
            cells.forEach((key, cell) -> lists.add(level, key.chunk(), key.what(), cell.at, cell.count, Double.NaN));
        }
        Page page = page(title, false);
        page.line(new Row().text("Mobs, items and working machines, right now.", ChatFormatting.GRAY)).blank();
        lists(page, lists, operator);
        buttons(page, operator, "/dashboard lag");
        return page;
    }

    private static void count(Map<LagTimer.Key, Entry> cells, ServerLevel level, Object what, BlockPos pos) {
        Entry cell = cells.computeIfAbsent(new LagTimer.Key(level, LagTimer.chunk(pos), what), k -> new Entry());
        cell.count++;
        if (cell.at == null) cell.at = pos.immutable();
    }

    /** result: null if nothing was measured since the start. */
    static Page measured(Component title, LagTimer.Result result, boolean operator) {
        Page page = page(title, true);
        if (LagTimer.isRunning()) {
            page.line(new Row().text("Measuring for " + SECONDS + " seconds.", ChatFormatting.YELLOW));
            page.line(new Row().text("The result opens here by itself.", ChatFormatting.GRAY));
        } else if (result == null) {
            page.line(new Row().text("Nothing measured since the last restart.", ChatFormatting.WHITE));
            page.line(new Row().text(operator ? "Click Measure to time everything for " + SECONDS + " seconds."
                    : "An operator can start a measurement here.", ChatFormatting.GRAY));
        } else {
            Lists lists = new Lists();
            double[] total = new double[1];
            result.cells().forEach((key, cell) -> {
                double millis = cell.nanos / 1e6 / result.ticks();
                total[0] += millis;
                lists.add(key.level(), key.chunk(), key.what(), cell.at, (double) cell.ticks / result.ticks(), millis);
            });
            String time = TIME.format(Instant.ofEpochMilli(result.endMillis()).atZone(ZoneId.systemDefault()));
            page.line(new Row().text("Measured at " + time + ". A tick took " + decimal(result.mspt()) + " ms.", ChatFormatting.WHITE));
            page.line(new Row().text("Mobs and machines: " + decimal(total[0]) + " ms, added up over all cores.", ChatFormatting.GRAY));
            page.line(new Row().text("Without redstone, plants and chunk loading.", ChatFormatting.GRAY)).blank();
            lists(page, lists, operator);
        }
        buttons(page, operator, "/dashboard lag time");
        return page;
    }

    private static Page page(Component title, boolean measured) {
        Page page = new Page(title, 3);
        Row tabs = new Row();
        tab(tabs, "How many", "/dashboard lag", "Count what is loaded", !measured);
        tabs.to(tabs.width() + 12);
        tab(tabs, "How long it takes", "/dashboard lag time", "The last measurement", measured);
        tabs.endingAt(Page.WIDTH, "Back", Page.link("/dashboard menu", "To the start page")
                .applyFormats(ChatFormatting.AQUA, ChatFormatting.UNDERLINE));
        return page.line(tabs).blank();
    }

    private static void tab(Row row, String label, String command, String tooltip, boolean current) {
        if (current) row.text("[" + label + "]", ChatFormatting.WHITE, ChatFormatting.BOLD);
        else row.text(label, Page.link(command, tooltip).applyFormats(ChatFormatting.AQUA, ChatFormatting.UNDERLINE));
    }

    private static void buttons(Page page, boolean operator, String refresh) {
        page.button("Back", "To the start page", "/dashboard menu");
        page.button("Refresh", "Load the current numbers", refresh);
        if (operator && !LagTimer.isRunning()) {
            page.button("Measure", "Time every mob and block entity for " + SECONDS + " seconds", "/dashboard lag measure");
        }
    }

    private static void lists(Page page, Lists lists, boolean operator) {
        double total = header(page, "Kind", lists.kinds());
        for (Map.Entry<Object, Entry> e : top(lists.kinds(), KINDS)) {
            numbers(page, new Row().text(shorten(LagTimer.name(e.getKey()), COUNT_X - 40), ChatFormatting.WHITE), e.getValue(), total);
        }
        page.blank();
        if (!operator) {
            page.line(new Row().text("Operators also see which chunks these are in.", ChatFormatting.GRAY));
            return;
        }
        double chunkTotal = header(page, "Chunk", lists.chunks());
        for (Map.Entry<Object, Entry> e : top(lists.chunks(), CHUNKS)) {
            Entry chunk = e.getValue();
            Object kind = top(chunk.kinds, 1).getFirst().getKey();
            String dimension = chunk.level.dimension().identifier().toString();
            String place = chunk.at.getX() + " " + chunk.at.getY() + " " + chunk.at.getZ();
            Style link = Page.link("/dashboard lag tp " + dimension + " " + place, "Teleport to " + place + " in " + dimension
                    + "\nMost of it: " + LagTimer.name(kind)).applyFormats(ChatFormatting.AQUA, ChatFormatting.UNDERLINE);
            Row row = new Row().text(place, link);
            String where = dimension.substring(dimension.indexOf(':') + 1).replace("the_", "").replace('_', ' ');
            row.to(row.width() + 8);
            row.text(shorten(where, COUNT_X - 40 - row.width()), ChatFormatting.GRAY);
            numbers(page, row, chunk, chunkTotal);
        }
        page.line(new Row().text("Click a place to teleport. Point at it for details.", ChatFormatting.GRAY));
    }

    /** Returns the sum that the shares refer to. */
    private static double header(Page page, String name, Map<Object, Entry> entries) {
        if (entries.isEmpty()) {
            page.line(new Row().text("Nothing is loaded.", ChatFormatting.GRAY));
            return 0;
        }
        Row row = new Row().text(name, ChatFormatting.GRAY).endingAt(COUNT_X, "Count", ChatFormatting.GRAY);
        if (measured(entries)) row.endingAt(TIME_X, "ms/tick", ChatFormatting.GRAY).endingAt(Page.WIDTH, "Share", ChatFormatting.GRAY);
        else row.endingAt(Page.WIDTH, "Share", ChatFormatting.GRAY);
        page.line(row);
        return entries.values().stream().mapToDouble(Entry::weight).sum();
    }

    private static void numbers(Page page, Row row, Entry e, double total) {
        row.endingAt(COUNT_X, String.valueOf(Math.round(e.count)), ChatFormatting.WHITE);
        if (!Double.isNaN(e.millis)) {
            row.endingAt(TIME_X, String.format(Locale.ROOT, "%.2f", e.millis), ChatFormatting.WHITE);
        }
        double share = total > 0 ? e.weight() / total : 0;
        row.endingAt(Page.WIDTH, Math.round(share * 100) + "%", share >= 0.5 ? ChatFormatting.YELLOW : ChatFormatting.WHITE);
        page.line(row);
    }

    private static boolean measured(Map<Object, Entry> entries) {
        return entries.values().stream().noneMatch(e -> Double.isNaN(e.millis));
    }

    private static List<Map.Entry<Object, Entry>> top(Map<Object, Entry> entries, int n) {
        return entries.entrySet().stream()
                .sorted(Comparator.comparingDouble((Map.Entry<Object, Entry> e) -> e.getValue().weight()).reversed()).limit(n).toList();
    }

    private static String shorten(String text, int width) {
        String s = text;
        while (!s.isEmpty() && Row.width(s, false) > width) s = s.substring(0, s.length() - 1);
        return s;
    }

    private static String decimal(double v) {
        return String.format(Locale.ROOT, "%.1f", v);
    }

    // ------------------------------------------------------------------ teleport

    /** Puts the player on the nearest solid spot straight above or below pos. False if there is none. */
    static boolean teleport(ServerPlayer player, ServerLevel level, BlockPos pos) {
        List<Integer> heights = new ArrayList<>();
        for (int d = 0; d < 64; d++) {
            heights.add(pos.getY() + d);
            if (d > 0) heights.add(pos.getY() - d);
        }
        for (int y : heights) {
            if (y <= level.getMinY() || y > level.getMaxY()) continue;
            BlockPos floor = new BlockPos(pos.getX(), y - 1, pos.getZ());
            AABB body = player.getDimensions(player.getPose()).makeBoundingBox(pos.getX() + 0.5, y, pos.getZ() + 0.5);
            if (level.getBlockState(floor).getCollisionShape(level, floor).isEmpty()
                    || !level.noCollision(body) || level.containsAnyLiquid(body)) continue;
            return player.teleportTo(level, pos.getX() + 0.5, y, pos.getZ() + 0.5, Set.of(), player.getYRot(), player.getXRot(), true);
        }
        return false;
    }
}
