package io.github.lukas0923xcv.mobcrowd;

import java.util.Arrays;

/**
 * The mobs one search looked at. They are stored as they were found, cell by cell, and {@link #sequence}
 * has the order of the list that vanilla would get.
 */
final class Hits {
    private static final long INFINITY = Double.doubleToRawLongBits(Double.POSITIVE_INFINITY);

    private int count;
    int[] tags = new int[64];
    double[] xs = new double[64];
    double[] zs = new double[64];
    Body[] bodies = new Body[64];
    /** The lower edges of the boxes. Only filled in for cells with boats, unless {@link #withHeights} is set. */
    double[] heights = new double[64];
    boolean withHeights;
    /** Above 0 if the boxes touch. */
    double[] overlaps = new double[64];

    int accepted;
    int[] sequence = new int[64];
    /** The flags that all accepted hits have. */
    int commonFlags = -1;

    private double[] scratch = new double[64];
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

    /** Makes room for this many more. @return the place of the first one */
    int append(int more) {
        this.ensureRoom(more);
        int at = this.count;
        this.count += more;
        return at;
    }

    double[] scratch(int size) {
        if (size > this.scratch.length) {
            this.scratch = new double[Math.max(size, this.scratch.length * 2)];
        }
        return this.scratch;
    }

    void ensureRoom(int more) {
        int needed = this.count + more;
        if (needed > this.tags.length) {
            int length = Math.max(needed, this.tags.length * 2);
            this.tags = Arrays.copyOf(this.tags, length);
            this.xs = Arrays.copyOf(this.xs, length);
            this.zs = Arrays.copyOf(this.zs, length);
            this.bodies = Arrays.copyOf(this.bodies, length);
            this.heights = Arrays.copyOf(this.heights, length);
            this.overlaps = Arrays.copyOf(this.overlaps, length);
            this.sequence = Arrays.copyOf(this.sequence, length);
        }
    }

    /** The mob with this order has left; any earlier hit of it no longer counts. */
    void addGone(int order) {
        this.ensureRoom(1);
        this.add(null, order << Cell.FLAG_BITS | Cell.GONE, 0.0, 0.0, 0.0);
    }

    void add(Body body, int tag, double x, double z, double height) {
        int i = this.count++;
        this.tags[i] = tag;
        this.xs[i] = x;
        this.zs[i] = z;
        this.bodies[i] = body;
        this.heights[i] = height;
        this.overlaps[i] = 1.0;
    }

    /**
     * Keeps the hits from {@code from} on that the scope accepts, in the order of the section list. That
     * order is known from the tags, so this sorts by marking one bit per hit and reading the bits back.
     *
     * @param except the mob that searches
     */
    void accept(int from, Body except, PushScope scope) {
        int common = -1;
        int combined = 0; // at least as high as the highest tag
        int settled = Body.TARGET;
        for (int i = from; i < this.count; i++) {
            common &= this.tags[i];
            combined |= this.tags[i];
            settled &= this.tags[i] | isNever(this.tags[i]);
        }
        int words = (combined >>> Cell.FLAG_BITS + 6) + 1;
        if (words > this.marks.length) {
            this.marks = new long[Math.max(words, this.marks.length * 2)]; // all marks are cleared at this point
            this.places = new int[this.marks.length * Long.SIZE];
        }
        if (scope.isQuick() && this.areInTickingChunk(from, scope)) {
            this.commonFlags &= common;
            this.markQuickly(from, except, scope, settled == 0 || (combined & Cell.GONE) != 0);
        } else {
            this.markOneByOne(from, except, scope);
        }
        long[] marks = this.marks;
        int[] places = this.places;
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

    /**
     * Whether all hits are in one chunk that ticks. As long as {@code x - minX} and {@code maxX - x} aren't
     * negative, their sign bits are 0; that way the loop has no branches.
     */
    private boolean areInTickingChunk(int from, PushScope scope) {
        if (from == this.count) {
            return false;
        }
        if (scope.tickingMinX == Double.POSITIVE_INFINITY) {
            Body first = this.bodies[from];
            if (first == null || !scope.isTicking(first.entity, this.xs[from], this.zs[from])) {
                return false;
            }
        }
        double minX = scope.tickingMinX;
        double maxX = Math.nextDown(scope.tickingMaxX);
        double minZ = scope.tickingMinZ;
        double maxZ = Math.nextDown(scope.tickingMaxZ);
        double[] xs = this.xs;
        double[] zs = this.zs;
        int count = this.count;
        long signs = 0L;
        for (int i = from; i < count; i++) {
            signs |= Double.doubleToRawLongBits(xs[i] - minX) | Double.doubleToRawLongBits(maxX - xs[i])
                | Double.doubleToRawLongBits(zs[i] - minZ) | Double.doubleToRawLongBits(maxZ - zs[i]);
        }
        return signs >= 0L;
    }

    /**
     * The same as {@link #markOneByOne}, for hits that are nearly all ordinary mobs in one ticking chunk. Marks
     * them all first and corrects the others afterwards.
     *
     * @param others whether any hit is neither {@link Body#TARGET} nor {@link Body#NEVER}, or has left
     */
    private void markQuickly(int from, Body except, PushScope scope, boolean others) {
        long[] marks = this.marks;
        int[] places = this.places;
        int[] tags = this.tags;
        Body[] bodies = this.bodies;
        double[] overlaps = this.overlaps;
        int count = this.count;
        for (int i = from; i < count; i++) {
            int order = tags[i] >>> Cell.FLAG_BITS;
            marks[order >> 6] = marks[order >> 6] & ~(1L << order)
                | (isPositive(overlaps[i]) & ~isNever(tags[i])) << order;
            places[order] = i;
        }
        for (int i = from; i < count; i++) {
            // null: it left while the cell was copied
            if (bodies[i] == except || bodies[i] == null) {
                this.unmark(i);
            }
        }
        for (int i = from; others && i < count; i++) {
            int tag = tags[i];
            int kind = tag & (Body.TARGET | Body.NEVER | Cell.GONE);
            if (kind != Body.TARGET && kind != Body.NEVER && ((tag & Cell.GONE) != 0
                || !(overlaps[i] > 0.0) || bodies[i] == except || bodies[i] == null
                || places[tag >>> Cell.FLAG_BITS] == i && !scope.accepts(bodies[i], tag, this.xs[i], this.zs[i]))) {
                this.unmark(i);
            }
        }
    }

    /** Unless the mob was found again later: its last hit counts. */
    private void unmark(int hit) {
        int order = this.tags[hit] >>> Cell.FLAG_BITS;
        if (this.places[order] == hit) {
            this.marks[order >> 6] &= ~(1L << order);
        }
    }

    private void markOneByOne(int from, Body except, PushScope scope) {
        // local copies, because the compiler reads fields again after every call it can't look into
        long[] marks = this.marks;
        int[] places = this.places;
        int[] tags = this.tags;
        double[] xs = this.xs;
        double[] zs = this.zs;
        Body[] bodies = this.bodies;
        double[] overlaps = this.overlaps;
        int count = this.count;
        int common = this.commonFlags;
        boolean quick = scope.isQuick();
        double minX = scope.tickingMinX;
        double maxX = scope.tickingMaxX;
        double minZ = scope.tickingMinZ;
        double maxZ = scope.tickingMaxZ;
        for (int i = from; i < count; i++) {
            int tag = tags[i];
            int order = tag >>> Cell.FLAG_BITS;
            Body body = bodies[i];
            double x = xs[i];
            double z = zs[i];
            long accepted = isPositive(overlaps[i]);
            // Nearly every mob is an ordinary one in the same chunk, so the CPU predicts this branch. Whether
            // the boxes touch is close to random at the edge of a crowd, so that has no branch.
            // null: it left while the cell was copied
            if (!quick || (tag & (Body.TARGET | Cell.GONE)) != Body.TARGET || body == null || body == except
                || !(x >= minX && x < maxX && z >= minZ && z < maxZ)) {
                if (accepted != 0 && (body == null || body == except || (tag & Cell.GONE) != 0
                    || !scope.accepts(body, tag, x, z))) {
                    accepted = 0;
                }
                minX = scope.tickingMinX;
                maxX = scope.tickingMaxX;
                minZ = scope.tickingMinZ;
                maxZ = scope.tickingMaxZ;
            }
            // a mob that moved meanwhile was found before, so its mark is cleared as well as set
            marks[order >> 6] = marks[order >> 6] & ~(1L << order) | accepted << order;
            places[order] = i;
            common &= tag | (int) accepted - 1;
        }
        this.commonFlags = common;
    }

    /** 1 if the tag has the flag {@link Body#NEVER} and otherwise 0. */
    private static int isNever(int tag) {
        return tag >>> 5 & 1;
    }

    /** 1 if {@code value > 0.0} and otherwise 0, also for NaN. The bits of positive doubles are 1 to INFINITY. */
    private static long isPositive(double value) {
        long bits = Double.doubleToRawLongBits(value) - 1;
        return (~bits & bits - INFINITY) >>> 63;
    }

    /** For a hit that already comes in the right order. */
    void addAccepted(Body body, int tag, double x, double z, double height) {
        this.ensureRoom(1);
        this.commonFlags &= tag;
        this.sequence[this.accepted++] = this.count;
        this.add(body, tag, x, z, height);
    }
}
