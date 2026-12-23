package io.github.lukas0923xcv.exactmobs;

import java.util.Arrays;

/** The working memory of one thread, and the arithmetic. */
final class Scratch {
    private int count;
    private double[] overlaps = new double[256];
    private double[] xs = new double[256];
    private double[] zs = new double[256];
    private double[] pushX = new double[256];
    private double[] pushZ = new double[256];
    private double[] distance = new double[256];
    private int[] ranks = new int[256];
    private long[] marks = new long[8];
    private int[] places = new int[512];

    /** Adds all pushes of the events before {@code end}. The caller has the lock. */
    void advance(Rec rec, int end) {
        if (rec.ownTime >= 0) {
            this.own(rec);
        }
        if (rec.epoch < end) {
            this.fold(rec, end);
        }
    }

    /** Adds the pushes that {@code rec} hands out and gets back in its own event. */
    void own(Rec rec) {
        int time = rec.ownTime;
        this.count = 0;
        Phase phase = rec.phase;
        for (int cx = phase.firstCellX(rec), lastX = phase.lastCellX(rec); cx <= lastX; cx++) {
            for (int cz = phase.firstCellZ(rec), lastZ = phase.lastCellZ(rec); cz <= lastZ; cz++) {
                Cell cell = phase.cell(cx, cz);
                if (cell != null) {
                    Rows rows = cell.mobs;
                    this.scanMobs(rec, rows, rows.size(), time);
                }
            }
        }
        if (this.count != 0) {
            // the rank of a mob that changed its section follows no order, so always sort
            this.push(rec, true, 0, phase.ranks);
        }
        rec.ownTime = -1;
        rec.epoch = time + 1;
    }

    /** Adds the pushes of all events from the epoch of {@code rec} to before {@code end}. */
    void fold(Rec rec, int end) {
        int start = rec.epoch;
        Phase phase = rec.phase;
        this.count = 0;
        if (end - start <= Phase.SHORT) {
            this.scanFew(rec, phase.events, start, end);
            if (this.count != 0) {
                this.push(rec, false, start, 0);
            }
        } else {
            int parts = 0;
            for (int cx = phase.firstCellX(rec), lastX = phase.lastCellX(rec); cx <= lastX; cx++) {
                for (int cz = phase.firstCellZ(rec), lastZ = phase.lastCellZ(rec); cz <= lastZ; cz++) {
                    Cell cell = phase.cell(cx, cz);
                    if (cell != null) {
                        Rows rows = cell.events;
                        int size = rows.size();
                        // events that happened since
                        while (size > 0 && rows.from[size - 1] >= end) {
                            size--;
                        }
                        int first = rows.firstNotBefore(start, size);
                        int before = this.count;
                        this.scanEvents(rec, rows, first, size, start);
                        parts += this.count != before ? 1 : 0;
                    }
                }
            }
            if (this.count != 0) {
                this.push(rec, false, start, parts > 1 ? end - start : 0);
            }
        }
        rec.epoch = end;
    }

    private void ensureRoom(int more) {
        int needed = this.count + more;
        if (needed > this.xs.length) {
            int length = Math.max(needed, this.xs.length * 2);
            this.xs = Arrays.copyOf(this.xs, length);
            this.zs = Arrays.copyOf(this.zs, length);
            this.ranks = Arrays.copyOf(this.ranks, length);
            this.pushX = new double[length];
            this.pushZ = new double[length];
            this.distance = new double[length];
            this.overlaps = new double[length];
        }
    }

    private void scanFew(Rec rec, Rows rows, int start, int end) {
        this.ensureRoom(end - start);
        for (int i = start; i < end; i++) {
            if (rows.touches(i, rec)) {
                int hit = this.count++;
                this.xs[hit] = rows.x[i];
                this.zs[hit] = rows.z[i];
                this.ranks[hit] = i - start;
            }
        }
    }

    private void scanMobs(Rec rec, Rows rows, int size, int time) {
        this.ensureRoom(size);
        double[] overlaps = this.overlaps;
        compare(rec, rows, overlaps, 0, size);
        checkTime(rows.from, rows.to, overlaps, size, time);
        double[] x = rows.x;
        double[] z = rows.z;
        int[] rank = rows.rank;
        int[] ids = rows.id;
        double[] xs = this.xs;
        double[] zs = this.zs;
        int[] ranks = this.ranks;
        int self = rec.id;
        int count = this.count;
        for (int i = 0; i < size; i++) {
            // always written and only sometimes counted: at the edge of a crowd a branch would be guesswork
            xs[count] = x[i];
            zs[count] = z[i];
            ranks[count] = rank[i];
            count += isPositive(overlaps[i]) & (ids[i] != self ? 1 : 0);
        }
        this.count = count;
    }

    private void scanEvents(Rec rec, Rows rows, int first, int end, int start) {
        int size = end - first;
        if (size <= 0) {
            return;
        }
        this.ensureRoom(size);
        double[] overlaps = this.overlaps;
        compare(rec, rows, overlaps, first, size);
        double[] x = rows.x;
        double[] z = rows.z;
        double[] time = rows.from;
        double[] xs = this.xs;
        double[] zs = this.zs;
        int[] ranks = this.ranks;
        int count = this.count;
        for (int i = 0; i < size; i++) {
            xs[count] = x[first + i];
            zs[count] = z[first + i];
            ranks[count] = (int) time[first + i] - start;
            count += isPositive(overlaps[i]);
        }
        this.count = count;
    }

    /**
     * Writes a number above 0 for every box that touches the one of {@code rec}. {@code a < b} and {@code b - a > 0}
     * are the same for all doubles. Without branches the compiler can do several boxes at once.
     */
    private static void compare(Rec rec, Rows rows, double[] overlaps, int first, int size) {
        double recMinX = rec.minX;
        double recMinY = rec.minY;
        double recMinZ = rec.minZ;
        double recMaxX = rec.maxX;
        double recMaxY = rec.maxY;
        double recMaxZ = rec.maxZ;
        double[] minX = rows.minX;
        double[] minY = rows.minY;
        double[] minZ = rows.minZ;
        double[] maxX = rows.maxX;
        double[] maxY = rows.maxY;
        double[] maxZ = rows.maxZ;
        for (int i = 0; i < size; i++) {
            double x = Math.min(recMaxX - minX[first + i], maxX[first + i] - recMinX);
            double y = Math.min(recMaxY - minY[first + i], maxY[first + i] - recMinY);
            double z = Math.min(recMaxZ - minZ[first + i], maxZ[first + i] - recMinZ);
            overlaps[i] = Math.min(Math.min(x, z), y);
        }
    }

    /** Leaves out rows that don't count at that time: {@code from <= time < to}. */
    private static void checkTime(double[] from, double[] to, double[] overlaps, int size, double time) {
        for (int i = 0; i < size; i++) {
            overlaps[i] = Math.min(overlaps[i], Math.min(time + 1.0 - from[i], to[i] - time));
        }
    }

    private static final long INFINITY = Double.doubleToRawLongBits(Double.POSITIVE_INFINITY);

    /** 1 if {@code value > 0.0} and otherwise 0, also for NaN. The bits of positive doubles are 1 to INFINITY. */
    private static int isPositive(double value) {
        long bits = Double.doubleToRawLongBits(value) - 1;
        return (int) ((~bits & bits - INFINITY) >>> 63);
    }

    /**
     * Adds the push of every hit to the motion.
     *
     * @param own whether {@code rec} is the pusher. Vanilla calculates "pusher minus neighbour" and adds that to
     *     the pusher, and its negative to the neighbour
     * @param ranks the number of ranks if the hits have to be sorted by them, or 0
     */
    private void push(Rec rec, boolean own, int start, int ranks) {
        int count = this.count;
        double[] pushX = this.pushX;
        double[] pushZ = this.pushZ;
        double[] distance = this.distance;
        this.calculate(rec.x, rec.z, own ? 1.0 : -1.0, count);
        int[] places = null;
        if (ranks != 0) {
            places = this.sort(count, ranks);
        }
        double mx = rec.mx;
        double mz = rec.mz;
        boolean pushed = false;
        for (int i = 0; i < count; i++) {
            int hit = places == null ? i : places[i];
            if (distance[hit] >= 0.01F) {
                mx += pushX[hit];
                mz += pushZ[hit];
                pushed = true;
            }
        }
        if (own) {
            // its own feet are only looked up for a neighbour that is not at the same place
            rec.asked |= pushed;
        } else {
            rec.asked = true;
        }
        if (pushed) {
            rec.pushed = true;
            double my = rec.my + 0.0;
            if (Double.isFinite(mx) && Double.isFinite(mz)) {
                rec.mx = mx;
                rec.my = my;
                rec.mz = mz;
            } else {
                this.pushOneByOne(rec, places, count);
            }
        }
    }

    /** Vanilla ignores a push after which the motion isn't finite. The pushes themselves always are. */
    private void pushOneByOne(Rec rec, int[] places, int count) {
        for (int i = 0; i < count; i++) {
            int hit = places == null ? i : places[i];
            if (this.distance[hit] >= 0.01F) {
                double mx = rec.mx + this.pushX[hit];
                double my = rec.my + 0.0;
                double mz = rec.mz + this.pushZ[hit];
                if (Double.isFinite(mx) && Double.isFinite(my) && Double.isFinite(mz)) {
                    rec.mx = mx;
                    rec.my = my;
                    rec.mz = mz;
                }
            }
        }
    }

    /**
     * The arithmetic of {@code Entity.push(Entity)}. {@code sign} is 1 for the pusher. For its neighbour the
     * difference is calculated the other way round and the result is negated, which also gives the
     * same zeros as vanilla.
     */
    private void calculate(double x, double z, double sign, int count) {
        double[] xs = this.xs;
        double[] zs = this.zs;
        double[] pushX = this.pushX;
        double[] pushZ = this.pushZ;
        double[] distance = this.distance;
        double signedX = x * sign;
        double signedZ = z * sign;
        for (int i = 0; i < count; i++) {
            double xa = signedX - xs[i] * sign;
            double za = signedZ - zs[i] * sign;
            double dd = Math.max(Math.abs(xa), Math.abs(za));
            distance[i] = dd;
            dd = Math.sqrt(dd);
            xa /= dd;
            za /= dd;
            double pow = Math.min(1.0 / dd, 1.0);
            xa *= pow;
            za *= pow;
            pushX[i] = xa * 0.05F * sign;
            pushZ[i] = za * 0.05F * sign;
        }
    }

    /** The hits in the order of their ranks, sorted by marking one bit per hit and reading the bits back. */
    private int[] sort(int count, int ranks) {
        int words = (ranks >>> 6) + 1;
        if (words > this.marks.length) {
            this.marks = new long[words * 2];
        }
        int room = Math.max(count, words * Long.SIZE);
        if (this.places.length < room * 2) {
            this.places = new int[room * 2];
        }
        long[] marks = this.marks;
        int[] places = this.places;
        int[] hitRanks = this.ranks;
        int half = places.length / 2; // the second half finds the hit with a rank
        for (int i = 0; i < count; i++) {
            int rank = hitRanks[i];
            marks[rank >> 6] |= 1L << rank;
            places[half + rank] = i;
        }
        int n = 0;
        for (int word = 0; word < words; word++) {
            long marked = marks[word];
            if (marked != 0L) {
                marks[word] = 0L;
                int base = half + (word << 6);
                do {
                    places[n++] = places[base + Long.numberOfTrailingZeros(marked)];
                    marked &= marked - 1;
                } while (marked != 0L);
            }
        }
        return places;
    }
}
