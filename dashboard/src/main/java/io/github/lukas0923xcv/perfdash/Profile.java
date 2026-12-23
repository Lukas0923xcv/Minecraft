package io.github.lukas0923xcv.perfdash;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordedFrame;
import jdk.jfr.consumer.RecordedMethod;
import jdk.jfr.consumer.RecordedThread;
import jdk.jfr.consumer.RecordingFile;

/**
 * /dashboard profile: records the server with Java's Flight Recorder and writes which methods took the
 * time as a text file. spark's own files are binary and need its website to be read.
 */
final class Profile {
    static final Path FILE = Path.of("config", "perfdash-profile.txt");
    private static final AtomicBoolean RUNNING = new AtomicBoolean();
    private static final int ROWS = 45;
    private static final int DEPTH = 128;

    private Profile() {
    }

    /** @return false if a profile is being recorded already */
    static boolean start(int seconds, Consumer<String> done) {
        if (!RUNNING.compareAndSet(false, true)) {
            return false;
        }
        Thread thread = new Thread(() -> {
            String result;
            try {
                result = record(seconds);
            } catch (Exception e) {
                PerfDash.LOGGER.error("Profile failed", e);
                result = "Profile failed: " + e;
            } finally {
                RUNNING.set(false);
            }
            done.accept(result);
        }, "perfdash-profile");
        thread.setDaemon(true);
        thread.start();
        return true;
    }

    private static String record(int seconds) throws IOException, InterruptedException {
        Path file = Files.createTempFile("perfdash", ".jfr");
        try (Recording recording = new Recording()) {
            recording.enable("jdk.ExecutionSample").withPeriod(Duration.ofMillis(10));
            recording.enable("jdk.JavaMonitorEnter").withThreshold(Duration.ofNanos(20_000)).withStackTrace();
            recording.enable("jdk.ThreadPark").withThreshold(Duration.ofMillis(1)).withStackTrace();
            recording.start();
            Thread.sleep(seconds * 1000L);
            recording.stop();
            recording.dump(file);
        }
        try {
            return write(file, seconds);
        } finally {
            Files.deleteIfExists(file);
        }
    }

    private static String write(Path file, int seconds) throws IOException {
        Map<String, Group> groups = new HashMap<>();
        try (RecordingFile events = new RecordingFile(file)) {
            while (events.hasMoreEvents()) {
                RecordedEvent event = events.readEvent();
                boolean sample = event.getEventType().getName().equals("jdk.ExecutionSample");
                RecordedThread thread = sample ? event.getThread("sampledThread") : event.getThread();
                if (thread == null || thread.getJavaName() == null || event.getStackTrace() == null) {
                    continue;
                }
                Group group = groups.computeIfAbsent(thread.getJavaName().replaceAll("[-#\\s]*\\d+$", ""), name -> new Group());
                List<RecordedFrame> frames = event.getStackTrace().getFrames();
                if (sample) {
                    group.addSample(frames);
                } else {
                    group.addWait(event.getEventType().getLabel(), frames, event.getDuration().toNanos() / 1e6);
                }
            }
        }
        List<String> out = new ArrayList<>();
        out.add(seconds + " seconds, one sample every 10 ms per running thread");
        groups.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue().samples, a.getValue().samples))
                .limit(8)
                .forEach(entry -> entry.getValue().print(entry.getKey(), out));
        Files.createDirectories(FILE.getParent());
        Files.write(FILE, out);
        return "Profile written to " + FILE;
    }

    private static final class Group {
        private int samples;
        private final Map<String, Double> self = new HashMap<>();
        private final Map<String, Double> lines = new HashMap<>();
        private final Map<String, Double> total = new HashMap<>();
        private final Map<String, Double> waits = new HashMap<>();

        void addSample(List<RecordedFrame> frames) {
            this.samples++;
            if (frames.isEmpty()) {
                return;
            }
            this.self.merge(name(frames.getFirst()), 1.0, Double::sum);
            this.lines.merge(name(frames.getFirst()) + ":" + frames.getFirst().getLineNumber(), 1.0, Double::sum);
            Set<String> seen = new HashSet<>();
            for (RecordedFrame frame : frames.subList(0, Math.min(DEPTH, frames.size()))) {
                String name = name(frame);
                if (seen.add(name)) {
                    this.total.merge(name, 1.0, Double::sum);
                }
            }
        }

        void addWait(String kind, List<RecordedFrame> frames, double millis) {
            StringBuilder where = new StringBuilder(kind);
            int shown = 0;
            for (RecordedFrame frame : frames) {
                String name = name(frame);
                if (!name.startsWith("Unsafe.") && !name.startsWith("LockSupport.") && shown++ < 5) {
                    where.append(" < ").append(name);
                }
            }
            this.waits.merge(where.toString(), millis, Double::sum);
        }

        void print(String name, List<String> out) {
            out.add("");
            out.add("== " + name + ": " + this.samples + " samples");
            print("  % in the method itself", this.self, 100.0 / Math.max(1, this.samples), ROWS, out);
            print("  % by line", this.lines, 100.0 / Math.max(1, this.samples), ROWS / 2, out);
            print("  % with everything it calls", this.total, 100.0 / Math.max(1, this.samples), ROWS * 2, out);
            print("  ms waited, all threads together", this.waits, 1, 12, out);
        }

        private static void print(String title, Map<String, Double> rows, double scale, int limit, List<String> out) {
            if (rows.isEmpty()) {
                return;
            }
            out.add(title);
            rows.entrySet().stream()
                    .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                    .limit(limit)
                    .forEach(row -> out.add(String.format(Locale.ROOT, "%9.1f  %s", row.getValue() * scale, row.getKey())));
        }

        private static String name(RecordedFrame frame) {
            RecordedMethod method = frame.getMethod();
            String type = method.getType().getName();
            return type.substring(type.lastIndexOf('.') + 1) + "." + method.getName();
        }
    }
}
