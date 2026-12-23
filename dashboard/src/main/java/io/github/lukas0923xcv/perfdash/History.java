package io.github.lukas0923xcv.perfdash;

import java.util.Arrays;
import java.util.List;

/**
 * Server load over the last 10 minutes, hour and day.
 *
 * One {@link Sample} arrives every {@link #SAMPLE_SECONDS}. Each range has {@link #COLUMNS} columns with a
 * sum, a count and the worst value per metric, so the memory use is fixed (about 40 KB) no matter how long the
 * server runs. A column belongs to a fixed piece of wall-clock time; columns nothing was written to
 * (server off or paused) stay empty.
 *
 * Load tests are kept apart: they would drown the normal load, and their results should not surprise anybody who
 * wants to run the test first. Without them, their columns are only marked.
 */
final class History {
    static final int SAMPLE_SECONDS = 10;
    static final int COLUMNS = 60;

    enum Range {
        TEN_MINUTES("10m", "10 minutes", 10),
        HOUR("1h", "1 hour", 60),
        DAY("24h", "24 hours", 24 * 60);

        final String id;
        final String label;
        final int columnSeconds;

        Range(String id, String label, int columnSeconds) {
            this.id = id;
            this.label = label;
            this.columnSeconds = columnSeconds;
        }

        static Range byId(String id) {
            return Arrays.stream(values()).filter(r -> r.id.equals(id)).findFirst().orElse(null);
        }
    }

    enum Metric {
        TPS, MSPT, CPU, MEMORY, MOBS, PLAYERS;

        /** Low TPS is bad, everything else gets worse upwards. */
        double worse(double a, double b) {
            return this == TPS ? Math.min(a, b) : Math.max(a, b);
        }
    }

    /**
     * Averages over {@link #SAMPLE_SECONDS}. NaN = unknown; tps, mspt and msptMax are unknown while the server is paused.
     *
     * @param time    start, Unix seconds
     * @param cpu     server process, percent of one core
     * @param cpuHost whole machine, percent of all cores
     * @param test    a load test ran in this time
     */
    record Sample(long time, double tps, double mspt, double msptMax, double cpu, double cpuHost,
                  double heapUsedMb, double heapMaxMb, int mobs, int entities, int chunks, int players, boolean test) {
        double average(Metric m) {
            return switch (m) {
                case TPS -> tps;
                case MSPT -> mspt;
                case CPU -> cpu;
                case MEMORY -> heapUsedMb;
                case MOBS -> mobs;
                case PLAYERS -> players;
            };
        }

        double worst(Metric m) {
            return m == Metric.MSPT ? msptMax : average(m);
        }
    }

    /**
     * One metric of one range, oldest column first. NaN = no data. startTime: Unix seconds of the first column.
     * hiddenTest: a load test ran in this column and its values were left out.
     */
    record Series(Range range, Metric metric, long startTime, double[] average, double[] worst, boolean[] hiddenTest) {
        double latest() {
            for (int i = average.length - 1; i >= 0; i--) {
                if (!Double.isNaN(average[i])) return average[i];
            }
            return Double.NaN;
        }

        double overallAverage() {
            return Arrays.stream(average).filter(v -> !Double.isNaN(v)).average().orElse(Double.NaN);
        }

        double overallWorst() {
            double result = Double.NaN;
            for (double v : worst) {
                if (!Double.isNaN(v)) result = Double.isNaN(result) ? v : metric.worse(result, v);
            }
            return result;
        }
    }

    private static final class Ring {
        private final int columnSeconds;
        private final long[] column = new long[COLUMNS]; // which piece of time the slot holds
        private final float[][] sum = new float[Metric.values().length][COLUMNS];
        private final float[][] worst = new float[Metric.values().length][COLUMNS];
        private final short[][] count = new short[Metric.values().length][COLUMNS];
        private final boolean[] hiddenTest = new boolean[COLUMNS];

        Ring(int columnSeconds) {
            this.columnSeconds = columnSeconds;
            Arrays.fill(column, -1);
        }

        /** hide: only note that a load test ran. */
        void add(Sample s, boolean hide) {
            long id = s.time() / columnSeconds;
            int slot = (int) (id % COLUMNS);
            if (id < column[slot]) return; // the clock was set back
            if (id > column[slot]) {
                column[slot] = id;
                for (short[] c : count) c[slot] = 0;
                hiddenTest[slot] = false;
            }
            if (hide) {
                hiddenTest[slot] = true;
                return;
            }
            for (Metric m : Metric.values()) {
                double average = s.average(m);
                if (Double.isNaN(average)) continue;
                int i = m.ordinal();
                boolean first = count[i][slot]++ == 0;
                sum[i][slot] = first ? (float) average : sum[i][slot] + (float) average;
                worst[i][slot] = (float) (first ? s.worst(m) : m.worse(worst[i][slot], s.worst(m)));
            }
        }

        Series series(Range range, Metric metric, long now) {
            long last = now / columnSeconds;
            double[] averages = new double[COLUMNS];
            double[] worsts = new double[COLUMNS];
            boolean[] hidden = new boolean[COLUMNS];
            int m = metric.ordinal();
            for (int i = 0; i < COLUMNS; i++) {
                long id = last - COLUMNS + 1 + i;
                int slot = (int) Math.floorMod(id, (long) COLUMNS);
                boolean known = column[slot] == id && count[m][slot] > 0;
                averages[i] = known ? sum[m][slot] / count[m][slot] : Double.NaN;
                worsts[i] = known ? worst[m][slot] : Double.NaN;
                hidden[i] = column[slot] == id && hiddenTest[slot];
            }
            return new Series(range, metric, (last - COLUMNS + 1) * columnSeconds, averages, worsts, hidden);
        }
    }

    private final Ring[] everything = rings();
    private final Ring[] withoutTests = rings();
    private Sample latest;

    private static Ring[] rings() {
        return Arrays.stream(Range.values()).map(r -> new Ring(r.columnSeconds)).toArray(Ring[]::new);
    }

    synchronized void add(Sample sample) {
        for (Ring ring : everything) ring.add(sample, false);
        for (Ring ring : withoutTests) ring.add(sample, sample.test());
        latest = sample;
    }

    synchronized void addAll(List<Sample> samples) {
        samples.forEach(this::add);
    }

    /** Newest sample, null before the first one. */
    synchronized Sample latest() {
        return latest;
    }

    /** now: Unix seconds. Ends at the newest sample if that one is recent, so the last column has data. */
    synchronized Series series(Range range, Metric metric, long now, boolean tests) {
        boolean recent = latest != null && now - latest.time() < 3 * SAMPLE_SECONDS;
        return (tests ? everything : withoutTests)[range.ordinal()].series(range, metric, recent ? latest.time() : now - SAMPLE_SECONDS);
    }
}
