package io.github.lukas0923xcv.exactmobs;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Arrays;

/**
 * Boxes and positions side by side in memory, only ever appended to. The server thread writes, workers read
 * the first {@code n} rows after they have seen the event counter that covers them.
 */
final class Rows {
    private static final VarHandle SIZE;

    static {
        try {
            SIZE = MethodHandles.lookup().findVarHandle(Rows.class, "size", int.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    double[] minX;
    double[] minY;
    double[] minZ;
    double[] maxX;
    double[] maxY;
    double[] maxZ;
    double[] x;
    double[] z;
    /** Rows of mobs: the row counts for events from {@code from} to before {@code to}. Rows of events: the event. */
    double[] from;
    double[] to;
    /** Rows of mobs: the place in vanilla's neighbour list. */
    int[] rank;
    int[] id;
    private int size;

    Rows(int room) {
        this.minX = new double[room];
        this.minY = new double[room];
        this.minZ = new double[room];
        this.maxX = new double[room];
        this.maxY = new double[room];
        this.maxZ = new double[room];
        this.x = new double[room];
        this.z = new double[room];
        this.from = new double[room];
        this.to = new double[room];
        this.rank = new int[room];
        this.id = new int[room];
    }

    /** A copy with more room. Readers of the old one still find everything that they need in it. */
    Rows grown() {
        Rows r = new Rows(0);
        int n = this.from.length * 2;
        r.minX = Arrays.copyOf(this.minX, n);
        r.minY = Arrays.copyOf(this.minY, n);
        r.minZ = Arrays.copyOf(this.minZ, n);
        r.maxX = Arrays.copyOf(this.maxX, n);
        r.maxY = Arrays.copyOf(this.maxY, n);
        r.maxZ = Arrays.copyOf(this.maxZ, n);
        r.x = Arrays.copyOf(this.x, n);
        r.z = Arrays.copyOf(this.z, n);
        r.from = Arrays.copyOf(this.from, n);
        r.to = Arrays.copyOf(this.to, n);
        r.rank = Arrays.copyOf(this.rank, n);
        r.id = Arrays.copyOf(this.id, n);
        r.size = this.size;
        return r;
    }

    /** Every row before this one is complete. */
    int size() {
        return (int) SIZE.getAcquire(this);
    }

    void clear() {
        this.size = 0;
    }

    boolean isFull() {
        return this.size == this.from.length;
    }

    int add(Rec rec, int from) {
        int i = this.size;
        this.minX[i] = rec.minX;
        this.minY[i] = rec.minY;
        this.minZ[i] = rec.minZ;
        this.maxX[i] = rec.maxX;
        this.maxY[i] = rec.maxY;
        this.maxZ[i] = rec.maxZ;
        this.x[i] = rec.x;
        this.z[i] = rec.z;
        this.from[i] = from;
        this.to[i] = Double.POSITIVE_INFINITY;
        this.rank[i] = rec.rank;
        this.id[i] = rec.id;
        SIZE.setRelease(this, i + 1);
        return i;
    }

    boolean touches(int i, Rec rec) {
        return this.minX[i] < rec.maxX && this.maxX[i] > rec.minX
            && this.minY[i] < rec.maxY && this.maxY[i] > rec.minY
            && this.minZ[i] < rec.maxZ && this.maxZ[i] > rec.minZ;
    }

    /** The first row with an event not before {@code time}. Only for rows of events, which are sorted. */
    int firstNotBefore(int time, int size) {
        int low = 0;
        int high = size;
        while (low < high) {
            int mid = low + high >>> 1;
            if (this.from[mid] < time) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }
}
