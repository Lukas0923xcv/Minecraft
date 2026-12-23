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

    private long[] marks = new long[4];
    /** Where the hit with a given order is in the arrays above. */
    private int[] places = new int[this.marks.length * Long.SIZE];

    void clear() {
        Arrays.fill(this.bodies, 0, this.count, null);
        this.count = 0;
        this.accepted = 0;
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
     */
    void accept(int from, PushScope scope) {
        int firstWord = Integer.MAX_VALUE;
        int lastWord = -1;
        for (int i = from; i < this.count; i++) {
            if (!scope.accepts(this.bodies[i], this.tags[i], this.xs[i], this.zs[i])) {
                continue;
            }
            int order = this.tags[i] >>> Cell.FLAG_BITS;
            int word = order >> 6;
            if (word >= this.marks.length) {
                this.marks = Arrays.copyOf(this.marks, Math.max(word + 1, this.marks.length * 2));
                this.places = Arrays.copyOf(this.places, this.marks.length * Long.SIZE);
            }
            this.marks[word] |= 1L << order;
            this.places[order] = i;
            firstWord = Math.min(firstWord, word);
            lastWord = Math.max(lastWord, word);
        }
        int accepted = this.accepted;
        for (int word = firstWord; word <= lastWord; word++) {
            long marked = this.marks[word];
            this.marks[word] = 0L;
            for (; marked != 0L; marked &= marked - 1) {
                this.sequence[accepted++] = this.places[(word << 6) + Long.numberOfTrailingZeros(marked)];
            }
        }
        this.accepted = accepted;
    }

    /** For a hit that already comes in the right order. */
    void addAccepted(Body body, int tag, double x, double z) {
        this.ensureRoom(1);
        this.sequence[this.accepted++] = this.count;
        this.add(body, tag, x, z);
    }
}
