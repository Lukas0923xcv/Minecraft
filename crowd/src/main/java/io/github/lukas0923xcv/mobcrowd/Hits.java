package io.github.lukas0923xcv.mobcrowd;

import java.util.Arrays;

/**
 * The neighbours one search found. They are stored as they were found, cell by cell, and {@link #sequence}
 * has the order of the list that vanilla would get.
 */
final class Hits {
    private int count;
    int[] tags = new int[64];
    double[] xs = new double[64];
    double[] zs = new double[64];
    Body[] bodies = new Body[64];

    int accepted;
    int[] sequence = new int[64];
    /** The flags that all accepted hits have. */
    int commonFlags = -1;

    private long[] marks = new long[4];
    /** Where the hit with a given order is in the arrays above. */
    private int[] places = new int[this.marks.length * Long.SIZE];

    void clear() {
        Arrays.fill(this.bodies, 0, this.count, null);
        this.count = 0;
        this.accepted = 0;
        this.commonFlags = -1;
    }

    int count() {
        return this.count;
    }

    void setCount(int count) {
        this.count = count;
    }

    void ensureRoom(int more) {
        int needed = this.count + more;
        if (needed > this.tags.length) {
            int length = Math.max(needed, this.tags.length * 2);
            this.tags = Arrays.copyOf(this.tags, length);
            this.xs = Arrays.copyOf(this.xs, length);
            this.zs = Arrays.copyOf(this.zs, length);
            this.bodies = Arrays.copyOf(this.bodies, length);
            this.sequence = Arrays.copyOf(this.sequence, length);
        }
    }

    /** The mob with this order has left; any earlier hit of it no longer counts. */
    void addGone(int order) {
        this.ensureRoom(1);
        this.add(null, order << Cell.FLAG_BITS | Cell.GONE, 0.0, 0.0);
    }

    void add(Body body, int tag, double x, double z) {
        int i = this.count++;
        this.tags[i] = tag;
        this.xs[i] = x;
        this.zs[i] = z;
        this.bodies[i] = body;
    }

    /**
     * Keeps the hits from {@code from} on that the scope accepts, in the order of the section list. That
     * order is known from the tags, so this sorts by marking one bit per hit and reading the bits back.
     *
     * @param orders one more than the highest order there can be
     */
    void accept(int from, int orders, PushScope scope) {
        int words = (orders + Long.SIZE - 1) / Long.SIZE;
        if (words > this.marks.length) {
            this.marks = new long[Math.max(words, this.marks.length * 2)]; // all marks are cleared at this point
            this.places = new int[this.marks.length * Long.SIZE];
        }
        // local copies, because the compiler reads fields again after every call it can't look into
        long[] marks = this.marks;
        int[] places = this.places;
        int[] tags = this.tags;
        double[] xs = this.xs;
        double[] zs = this.zs;
        int count = this.count;
        int common = this.commonFlags;
        for (int i = from; i < count; i++) {
            int tag = tags[i];
            int order = tag >>> Cell.FLAG_BITS;
            if ((tag & Cell.GONE) == 0 && scope.accepts(this.bodies[i], tag, xs[i], zs[i])) {
                common &= tag;
                marks[order >> 6] |= 1L << order;
                places[order] = i;
            } else {
                marks[order >> 6] &= ~(1L << order); // an earlier hit of a mob that moved meanwhile
            }
        }
        this.commonFlags = common;
        int[] sequence = this.sequence;
        int accepted = this.accepted;
        for (int word = 0; word < words; word++) {
            long marked = marks[word];
            if (marked != 0L) {
                marks[word] = 0L;
                int base = word << 6;
                do {
                    sequence[accepted++] = places[base + Long.numberOfTrailingZeros(marked)];
                    marked &= marked - 1;
                } while (marked != 0L);
            }
        }
        this.accepted = accepted;
    }

    /** For a hit that already comes in the right order. */
    void addAccepted(Body body, int tag, double x, double z) {
        this.ensureRoom(1);
        this.commonFlags &= tag;
        this.sequence[this.accepted++] = this.count;
        this.add(body, tag, x, z);
    }
}
