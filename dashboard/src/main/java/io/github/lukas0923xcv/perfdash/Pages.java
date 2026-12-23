package io.github.lukas0923xcv.perfdash;

import io.github.lukas0923xcv.perfdash.History.Metric;
import io.github.lukas0923xcv.perfdash.History.Range;
import io.github.lukas0923xcv.perfdash.History.Series;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The pages behind /dashboard menu: start page and history. */
final class Pages {
    /** What the server is doing right now, collected on the server thread. */
    record Now(double tps, double mspt, Sampler.Snapshot load, int mobs, int entities, int chunks, int players, int maxPlayers) {
    }

    private static final int CHART_ROWS = 2;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT);
    private static final DateTimeFormatter TIME_SECONDS = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT);

    private Pages() {
    }

    // ------------------------------------------------------------------ start page

    static Page start(Component title, Now now, History history, boolean panelOpen, boolean settings) {
        Page page = new Page(title, settings ? 3 : 2);
        page.line(verdict(now.tps(), now.mspt())).blank();

        Sampler.Snapshot load = now.load();
        boolean sampled = load.processPct() >= 0;
        Runtime runtime = Runtime.getRuntime();
        double used = (runtime.totalMemory() - runtime.freeMemory()) / (double) (1L << 30);
        double max = runtime.maxMemory() / (double) (1L << 30);
        page.line(pair("TPS", decimal(now.tps()), " of 20", tpsColor(now.tps()), "Mobs", String.valueOf(now.mobs()), ""));
        page.line(pair("Tick time", decimal(now.mspt()), " of 50 ms", msptColor(now.mspt()), "Entities", String.valueOf(now.entities()), ""));
        page.line(pair("CPU", sampled ? decimal(load.processPct() / 100) : "?", " of " + load.cpus() + " cores", ChatFormatting.WHITE,
                "Chunks", String.valueOf(now.chunks()), ""));
        page.line(pair("Memory", decimal(used), " of " + decimal(max) + " GB", ChatFormatting.WHITE,
                "Players", String.valueOf(now.players()), " of " + now.maxPlayers()));
        page.blank();

        Row busiest = new Row().text("Busiest", ChatFormatting.GRAY).to(60);
        List<Map.Entry<Sampler.Workload, Double>> loads = load.workloadPct().entrySet().stream()
                .filter(e -> e.getValue() >= 5)
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).limit(2).toList();
        for (Map.Entry<Sampler.Workload, Double> e : loads) {
            busiest.text(Sidebar.typeName(e.getKey()) + " ", ChatFormatting.GRAY)
                    .text(decimal(e.getValue() / 100), ChatFormatting.WHITE).text("  ", ChatFormatting.GRAY);
        }
        // The unit stands once at the end: two long names with one each don't fit on a line.
        busiest.text(loads.isEmpty() ? "nothing, the server is idle" : "cores", ChatFormatting.GRAY);
        page.line(busiest).blank();

        chart(page, history.series(Range.TEN_MINUTES, Metric.MSPT, epoch(), false));
        page.line(axis(Range.TEN_MINUTES));

        page.button("History", "Graphs of the last 10 minutes, hour and day", "/dashboard history 10m");
        page.button("Lag finder", "Which mobs, machines and chunks keep the server busy", "/dashboard lag");
        if (settings) page.button("Settings", "Change how the server runs", "/dashboard settings");
        page.button(panelOpen ? "Hide live panel" : "Show live panel",
                "The small panel on the right side of the screen. Sneak + swap hands does the same.", "/dashboard panel");
        page.button("Refresh", "Load the current numbers", "/dashboard menu");
        return page;
    }

    private static Row verdict(double tps, double mspt) {
        if (tps >= 19.5 && mspt < 40) return new Row().text("The server is running smoothly.", ChatFormatting.GREEN, ChatFormatting.BOLD);
        if (tps >= 19.5) return new Row().text("Full speed, but close to the limit.", ChatFormatting.YELLOW, ChatFormatting.BOLD);
        String behind = "Too much to do: the game runs at " + Math.round(tps / 20 * 100) + "% speed.";
        return new Row().text(behind, tps >= 15 ? ChatFormatting.YELLOW : ChatFormatting.RED, ChatFormatting.BOLD);
    }

    private static Row pair(String name, String value, String unit, ChatFormatting color, String name2, String value2, String unit2) {
        return new Row().text(name, ChatFormatting.GRAY).to(60).text(value, color).text(unit, ChatFormatting.GRAY)
                .to(180).text(name2, ChatFormatting.GRAY).to(235).text(value2, ChatFormatting.WHITE).text(unit2, ChatFormatting.GRAY);
    }

    // ------------------------------------------------------------------ history

    /** tests: include the load tests, which are only marked otherwise. */
    static Page history(Component title, History history, Range range, boolean tests) {
        Page page = new Page(title, 3);
        Row ranges = new Row().text("Last", ChatFormatting.GRAY);
        for (Range r : Range.values()) {
            ranges.to(ranges.width() + 12);
            if (r == range) ranges.text("[" + r.label + "]", ChatFormatting.WHITE, ChatFormatting.BOLD);
            else ranges.text(r.label, Page.link("/dashboard history " + r.id + (tests ? " tests" : ""), "Show the last " + r.label)
                    .applyFormats(ChatFormatting.AQUA, ChatFormatting.UNDERLINE));
        }
        ranges.endingAt(Page.WIDTH, "Back", Page.link("/dashboard menu", "To the start page")
                .applyFormats(ChatFormatting.AQUA, ChatFormatting.UNDERLINE));
        page.line(ranges).line(new Row().text("Point at a column to see its time and values.", ChatFormatting.GRAY)).blank();

        long now = epoch();
        boolean hidden = false;
        for (Metric metric : Metric.values()) {
            Series series = history.series(range, metric, now, tests);
            for (boolean h : series.hiddenTest()) hidden |= h;
            chart(page, series);
            page.blank();
        }
        page.line(axis(range)); // the same for all graphs
        if (hidden) page.line(new Row().text("Gray: a load test ran. Its numbers are hidden.", ChatFormatting.GRAY));

        page.button("Back", "To the start page", "/dashboard menu");
        page.button("Refresh", "Load the newest values", "/dashboard history " + range.id + (tests ? " tests" : ""));
        if (tests || hidden) {
            page.button(tests ? "Hide load tests" : "Show load tests", "Load tests such as /mobtest",
                    "/dashboard history " + range.id + (tests ? "" : " tests"));
        }
        return page;
    }

    private static Row axis(Range range) {
        return new Row().text(range.label + " ago", ChatFormatting.GRAY).endingAt(Page.WIDTH, "now", ChatFormatting.GRAY);
    }

    /** Caption line plus the chart. */
    private static void chart(Page page, Series s) {
        Metric m = s.metric();
        double latest = s.latest();
        double worst = s.overallWorst();
        Row caption = new Row().text(name(m), ChatFormatting.WHITE);
        if (Double.isNaN(latest)) {
            caption.endingAt(Page.WIDTH, "no data yet", ChatFormatting.GRAY);
        } else {
            String right = "average " + value(m, s.overallAverage()) + "   " + worstWord(m) + " " + value(m, worst);
            caption.endingAt(Page.WIDTH, right, ChatFormatting.GRAY);
        }
        page.line(caption);
        double[] average = s.average();
        double top = top(m, average);
        double[] shown = average.clone();
        for (int i = 0; i < shown.length; i++) {
            if (Double.isNaN(shown[i]) && s.hiddenTest()[i]) shown[i] = 0; // the lowest column, in gray
        }
        page.lines(Chart.render(shown, top, CHART_ROWS,
                i -> Double.isNaN(average[i]) ? ChatFormatting.GRAY : color(m, average[i], s.worst()[i]), i -> tip(s, i)));
    }

    private static Component tip(Series s, int i) {
        long start = s.startTime() + (long) i * s.range().columnSeconds;
        DateTimeFormatter format = s.range() == Range.TEN_MINUTES ? TIME_SECONDS : TIME;
        ZoneId zone = ZoneId.systemDefault();
        MutableComponent tip = Component.literal(format.format(Instant.ofEpochSecond(start).atZone(zone)));
        if (s.range() != Range.TEN_MINUTES) {
            tip.append(" to " + format.format(Instant.ofEpochSecond(start + s.range().columnSeconds).atZone(zone)));
        }
        tip.withStyle(ChatFormatting.GRAY);
        if (s.hiddenTest()[i]) tip.append("\nA load test ran, its numbers are hidden");
        if (Double.isNaN(s.average()[i])) {
            if (s.hiddenTest()[i]) return tip;
            return tip.append(Component.literal("\nNo data: the server was off or paused").withStyle(ChatFormatting.WHITE));
        }
        tip.append(Component.literal("\n" + name(s.metric()) + " " + value(s.metric(), s.average()[i])).withStyle(ChatFormatting.WHITE));
        if (!value(s.metric(), s.worst()[i]).equals(value(s.metric(), s.average()[i]))) {
            tip.append(Component.literal("\n" + worstWord(s.metric()) + " " + value(s.metric(), s.worst()[i])).withStyle(ChatFormatting.GRAY));
        }
        return tip;
    }

    private static String name(Metric m) {
        return switch (m) {
            case TPS -> "TPS";
            case MSPT -> "Tick time";
            case CPU -> "CPU";
            case MEMORY -> "Memory";
            case MOBS -> "Mobs";
            case PLAYERS -> "Players";
        };
    }

    private static String worstWord(Metric m) {
        return switch (m) {
            case TPS -> "lowest";
            case MSPT -> "slowest tick";
            default -> "highest";
        };
    }

    private static String value(Metric m, double v) {
        return switch (m) {
            case TPS -> decimal(v);
            case MSPT -> decimal(v) + " ms";
            case CPU -> decimal(v / 100) + " cores";
            case MEMORY -> decimal(v / 1024) + " GB";
            case MOBS -> String.valueOf(Math.round(v));
            case PLAYERS -> v == Math.rint(v) ? String.valueOf((long) v) : decimal(v);
        };
    }

    /** Value of a full column. Fixed where there is a natural limit, otherwise a bit above the highest column. */
    private static double top(Metric m, double[] values) {
        double highest = Arrays.stream(values).filter(v -> !Double.isNaN(v)).max().orElse(0);
        return switch (m) {
            case TPS -> 20;
            case MSPT -> Math.max(50, highest);
            case CPU -> Math.max(100.0 * Runtime.getRuntime().availableProcessors(), 1);
            case MEMORY -> Runtime.getRuntime().maxMemory() / (double) (1 << 20);
            case MOBS, PLAYERS -> Math.max(1, highest);
        };
    }

    private static ChatFormatting color(Metric m, double average, double worst) {
        return switch (m) {
            case TPS -> tpsColor(worst); // a short drop must stay visible in a wide column
            case MSPT -> msptColor(average);
            default -> ChatFormatting.AQUA;
        };
    }

    static ChatFormatting tpsColor(double tps) {
        return tps >= 19.5 ? ChatFormatting.GREEN : tps >= 15 ? ChatFormatting.YELLOW : ChatFormatting.RED;
    }

    static ChatFormatting msptColor(double mspt) {
        return mspt < 25 ? ChatFormatting.GREEN : mspt <= 50 ? ChatFormatting.YELLOW : ChatFormatting.RED;
    }

    private static String decimal(double v) {
        return String.format(Locale.ROOT, "%.1f", v);
    }

    private static long epoch() {
        return System.currentTimeMillis() / 1000;
    }
}
