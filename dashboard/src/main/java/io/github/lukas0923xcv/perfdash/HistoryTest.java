package io.github.lukas0923xcv.perfdash;

import io.github.lukas0923xcv.perfdash.History.Metric;
import io.github.lukas0923xcv.perfdash.History.Range;
import io.github.lukas0923xcv.perfdash.History.Sample;
import io.github.lukas0923xcv.perfdash.History.Series;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Part of /dashboard selftest: the history and its files, with made-up samples in a temporary folder. */
final class HistoryTest {
    private static final long MIDNIGHT = 1_800_057_600; // 2027-01-16 00:00 UTC

    private HistoryTest() {
    }

    static void run() throws IOException {
        graphs();
        Path dir = Files.createTempDirectory("perfdash-history");
        try {
            files(dir);
        } finally {
            try (Stream<Path> all = Files.walk(dir)) {
                for (Path p : all.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);
            }
        }
    }

    private static void graphs() {
        History history = new History();
        for (int i = 0; i < 12; i++) {
            if (i != 9) history.add(sample(MIDNIGHT + i * 10, i == 3 ? 12 : 20)); // 9 is missing
        }
        history.add(sample(MIDNIGHT + 120, Double.NaN)); // paused

        Series fine = history.series(Range.TEN_MINUTES, Metric.TPS, MIDNIGHT + 125, false);
        int last = History.COLUMNS - 1;
        check(fine.startTime() + 10L * last == MIDNIGHT + 120, "last column is the newest sample");
        check(Double.isNaN(fine.average()[last]), "a pause has no TPS");
        check(Double.isNaN(fine.average()[last - 3]), "a missing sample stays empty");
        check(fine.average()[last - 9] == 12 && fine.average()[last - 8] == 20, "one column per sample");
        check(Double.isNaN(fine.average()[last - 13]), "nothing before the first sample");

        Series hour = history.series(Range.HOUR, Metric.TPS, MIDNIGHT + 125, false);
        check(Math.abs(hour.average()[last - 2] - (5 * 20 + 12) / 6.0) < 0.001, "a minute is the average of its samples");
        check(hour.worst()[last - 2] == 12, "the lowest TPS of a minute is kept");
        check(history.series(Range.HOUR, Metric.MSPT, MIDNIGHT + 125, false).worst()[last - 1] == 90, "the slowest tick is kept");

        history.add(new Sample(MIDNIGHT + 130, 5, 200, 400, 150, 40, 2048, 6144, 9999, 9999, 30, 1, true));
        for (Metric metric : List.of(Metric.MOBS, Metric.TPS, Metric.MSPT)) {
            Series without = history.series(Range.HOUR, metric, MIDNIGHT + 135, false);
            Series with = history.series(Range.HOUR, metric, MIDNIGHT + 135, true);
            check(without.hiddenTest()[last] && !without.hiddenTest()[last - 1], "a load test is marked");
            check(without.overallWorst() != with.overallWorst(), "a load test does not count unless asked for: " + metric);
        }

        Series later = history.series(Range.TEN_MINUTES, Metric.TPS, MIDNIGHT + 7200, false);
        check(Double.isNaN(later.latest()), "old columns do not come back when the ring wraps around");
    }

    private static void files(Path dir) throws IOException {
        Path yesterday = dir.resolve("2027-01-15.csv");
        Path today = dir.resolve("2027-01-16.csv");
        Files.writeString(dir.resolve("2027-01-02.csv"), "old\n");
        Files.writeString(dir.resolve("2027-01-03.csv"), "still kept\n");
        Files.writeString(dir.resolve("notes.txt"), "not ours\n");

        HistoryFile file = new HistoryFile(dir);
        file.append(sample(MIDNIGHT - 10, 20));
        file.append(sample(MIDNIGHT, Double.NaN));
        check(Files.readAllLines(yesterday).size() == 2 && Files.readAllLines(today).size() == 2, "a new file per UTC day");
        check(!Files.exists(dir.resolve("2027-01-02.csv")) && Files.exists(dir.resolve("2027-01-03.csv"))
                && Files.exists(dir.resolve("notes.txt")), "14 days are kept, other files are left alone");

        // A crash cut off the last line.
        Files.writeString(today, Files.readString(today) + "1800057610,20.0");
        file = new HistoryFile(dir);
        file.append(sample(MIDNIGHT + 20, 20));
        List<Sample> read = file.read(MIDNIGHT + 30);
        check(read.stream().map(Sample::time).toList().equals(List.of(MIDNIGHT - 10, MIDNIGHT, MIDNIGHT + 20)), "only the cut-off line is lost");
        check(read.getFirst().equals(sample(MIDNIGHT - 10, 20)) && Double.isNaN(read.get(1).tps()), "samples come back unchanged");
        check(file.read(MIDNIGHT + 24 * 60 * 60 + 5).size() == 1, "only the last 24 hours are read");

        // The columns changed in an update.
        Files.writeString(today, "time,tps\n1800057600,20\n");
        file = new HistoryFile(dir);
        file.append(sample(MIDNIGHT + 40, 20));
        check(Files.readAllLines(today).size() == 2 && Files.readAllLines(dir.resolve("2027-01-16-2.csv")).size() == 2,
                "a file with other columns is left alone");
    }

    private static Sample sample(long time, double tps) {
        double mspt = Double.isNaN(tps) ? Double.NaN : 30;
        return new Sample(time, tps, mspt, mspt * 3, 150, 40, 2048, 6144, 10, 20, 30, 1, false);
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new IllegalStateException("history: " + what);
    }
}
