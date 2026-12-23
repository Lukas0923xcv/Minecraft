package io.github.lukas0923xcv.perfdash;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * The history as CSV files, one per UTC day, so the graphs survive a restart and other programs can read them
 * (the Crafty performance page does). Readers look columns up by name: new columns go to the end, existing
 * ones keep their name and meaning. Each line is written in one go. A file with an older header is left alone and the
 * day continues in a new file, 2026-12-23-2.csv.
 *
 * Only used from the sampler thread.
 */
final class HistoryFile {
    static final String HEADER = "time,tps,mspt,mspt_max,cpu,cpu_host,heap_used,heap_max,mobs,entities,chunks,players,test";
    private static final int KEEP_DAYS = 14;
    private static final Pattern NAME = Pattern.compile("(\\d{4}-\\d{2}-\\d{2})(?:-(\\d+))?\\.csv");

    private final Path dir;
    private LocalDate day;
    private Path file;
    private boolean warned;

    HistoryFile(Path dir) {
        this.dir = dir;
    }

    static String line(History.Sample s) {
        return String.join(",", String.valueOf(s.time()), number(s.tps(), 2), number(s.mspt(), 2), number(s.msptMax(), 2),
                number(s.cpu(), 1), number(s.cpuHost(), 1), number(s.heapUsedMb(), 0), number(s.heapMaxMb(), 0),
                String.valueOf(s.mobs()), String.valueOf(s.entities()), String.valueOf(s.chunks()),
                String.valueOf(s.players()), s.test() ? "1" : "0");
    }

    /** Null if the line is damaged, for example cut off by a crash. */
    static History.Sample parse(String line) {
        String[] f = line.split(",", -1);
        if (f.length != 13) return null;
        try {
            return new History.Sample(Long.parseLong(f[0]), number(f[1]), number(f[2]), number(f[3]), number(f[4]),
                    number(f[5]), number(f[6]), number(f[7]), Integer.parseInt(f[8]), Integer.parseInt(f[9]),
                    Integer.parseInt(f[10]), Integer.parseInt(f[11]), f[12].equals("1"));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String number(double v, int decimals) {
        return Double.isNaN(v) ? "" : String.format(Locale.ROOT, "%." + decimals + "f", v);
    }

    private static double number(String s) {
        return s.isEmpty() ? Double.NaN : Double.parseDouble(s);
    }

    void append(History.Sample sample) {
        try {
            LocalDate today = Instant.ofEpochSecond(sample.time()).atZone(ZoneOffset.UTC).toLocalDate();
            String text = line(sample) + "\n";
            if (!today.equals(day) || !Files.exists(file)) {
                Files.createDirectories(dir);
                file = fileFor(today);
                day = today;
                deleteOld(today);
                if (!Files.exists(file)) text = HEADER + "\n" + text;
                else if (!endsWithNewline(file)) text = "\n" + text; // the last write was cut off
            }
            Files.write(file, text.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            warned = false;
        } catch (IOException e) {
            if (!warned) PerfDash.LOGGER.warn("perfdash: could not write the history to {} ({})", dir, e.toString());
            warned = true;
        }
    }

    /** Samples of the last 24 hours, oldest first. */
    List<History.Sample> read(long now) {
        List<History.Sample> out = new ArrayList<>();
        long from = now - 24 * 60 * 60;
        LocalDate today = Instant.ofEpochSecond(now).atZone(ZoneOffset.UTC).toLocalDate();
        try {
            for (LocalDate d : List.of(today.minusDays(1), today)) {
                for (Path p : filesOf(d)) {
                    List<String> lines = Files.readAllLines(p, StandardCharsets.ISO_8859_1);
                    if (lines.isEmpty() || !lines.getFirst().equals(HEADER)) continue;
                    for (String line : lines) {
                        History.Sample s = parse(line);
                        if (s != null && s.time() >= from && s.time() <= now) out.add(s);
                    }
                }
            }
        } catch (IOException e) {
            PerfDash.LOGGER.warn("perfdash: could not read the history in {} ({})", dir, e.toString());
        }
        out.sort(Comparator.comparingLong(History.Sample::time));
        return out;
    }

    private Path fileFor(LocalDate d) throws IOException {
        for (int n = 1; ; n++) {
            Path p = dir.resolve(n == 1 ? d + ".csv" : d + "-" + n + ".csv");
            if (!Files.exists(p) || Files.size(p) == 0) {
                Files.deleteIfExists(p);
                return p;
            }
            try (var in = Files.newBufferedReader(p, StandardCharsets.ISO_8859_1)) {
                if (HEADER.equals(in.readLine())) return p;
            }
        }
    }

    private static boolean endsWithNewline(Path p) throws IOException {
        try (var in = Files.newByteChannel(p)) {
            in.position(in.size() - 1);
            var last = java.nio.ByteBuffer.allocate(1);
            in.read(last);
            return last.get(0) == '\n';
        }
    }

    private List<Path> filesOf(LocalDate d) throws IOException {
        if (!Files.isDirectory(dir)) return List.of();
        try (Stream<Path> files = Files.list(dir)) {
            return files.filter(p -> {
                Matcher m = NAME.matcher(p.getFileName().toString());
                return m.matches() && m.group(1).equals(d.toString());
            }).sorted().toList();
        }
    }

    private void deleteOld(LocalDate today) throws IOException {
        String oldest = today.minusDays(KEEP_DAYS - 1).toString();
        List<Path> old;
        try (Stream<Path> files = Files.list(dir)) {
            old = files.filter(p -> {
                Matcher m = NAME.matcher(p.getFileName().toString());
                return m.matches() && m.group(1).compareTo(oldest) < 0; // ISO dates sort as text
            }).toList();
        }
        for (Path p : old) Files.deleteIfExists(p);
    }
}
