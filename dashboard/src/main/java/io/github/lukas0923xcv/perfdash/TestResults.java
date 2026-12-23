package io.github.lukas0923xcv.perfdash;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

/** One line per finished load test in config/perfdash-loadtests.csv, so runs can be compared later. */
final class TestResults {
    private static final String HEADER = "time,test,target_tps,maximum,count,ms_per_tick,tps,search_count,outcome,pack,cores,with_player,time_of_day";

    private TestResults() {
    }

    static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("perfdash-loadtests.csv");
    }

    static int cores() {
        return Runtime.getRuntime().availableProcessors();
    }

    /** held is null if no count got through the 90 seconds; search is the count that held only for seconds. */
    static void add(LoadTest test, String outcome, LoadTest.Sample held, LoadTest.Sample search) {
        String line = String.join(",",
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString(),
                test.scenario(), Integer.toString(test.targetTps), Integer.toString(test.max),
                held == null ? "" : Integer.toString(held.count()),
                held == null ? "" : String.format(Locale.ROOT, "%.1f", held.mspt()),
                held == null ? "" : String.format(Locale.ROOT, "%.1f", held.tps()),
                search == null ? "" : Integer.toString(search.count()),
                '"' + outcome.replace('"', '\'').replace('\n', ' ') + '"',
                PerfDash.packVersion(), Integer.toString(cores()), test.withPlayer() ? "yes" : "no",
                Long.toString(test.level.getDefaultClockTime() % 24000));
        try {
            Path file = file();
            boolean fresh = !Files.isRegularFile(file);
            Files.writeString(file, (fresh ? HEADER + "\n" : "") + line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            PerfDash.LOGGER.warn("perfdash: could not write the load test result", e);
        }
    }

    /** The newest lines, oldest first, without the header. */
    static List<String> last(int count) throws IOException {
        if (!Files.isRegularFile(file())) return List.of();
        List<String> lines = Files.readAllLines(file());
        return List.copyOf(lines.subList(Math.max(1, lines.size() - count), lines.size()));
    }

    /** One line of the file for the chat. The outcome is the only field that can hold a comma. */
    static String readable(String line) {
        int open = line.indexOf('"');
        int close = line.lastIndexOf('"');
        if (open < 0 || close <= open) return line;
        String[] run = line.substring(0, open).split(",", -1);
        String[] server = line.substring(close + 2).split(",", -1);
        if (run.length < 8 || server.length < 3) return line;
        return String.format(Locale.ROOT, "%s  %s, %s TPS: %s, %s (%s, %s cores, %s)", run[0].replace('T', ' '), run[1], run[2],
                run[4].isEmpty() ? "no result" : run[4] + " at " + run[5] + " ms", line.substring(open + 1, close),
                server[0].isEmpty() ? "no pack version" : server[0], server[1], server[2].equals("yes") ? "with a player" : "without a player");
    }
}
