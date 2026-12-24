package io.github.lukas0923xcv.dropindex;

import java.util.List;
import net.minecraft.world.entity.Entity;

/**
 * Hands out the entities of a list from near to far, those at the same distance in the order of the list, like a
 * stable sort. Only the part that is asked for gets sorted (a heap).
 */
public final class NearestFirst<T extends Entity> {
    private final List<T> entities;
    private final double[] distances;
    private final int[] indexes;
    private int size;

    /** Leaves out everything that isn't closer than {@code range}. */
    public NearestFirst(Entity center, List<T> entities, double range) {
        this.entities = entities;
        this.distances = new double[entities.size()];
        this.indexes = new int[entities.size()];
        for (int i = 0; i < this.distances.length; i++) {
            double distance = center.distanceToSqr(entities.get(i));
            if (distance < range * range) {
                this.distances[this.size] = distance;
                this.indexes[this.size++] = i;
            }
        }
        for (int i = this.size / 2 - 1; i >= 0; i--) {
            this.sink(i, this.distances[i], this.indexes[i]);
        }
    }

    /** Null when there are no more. */
    public T next() {
        if (this.size == 0) {
            return null;
        }
        T nearest = this.entities.get(this.indexes[0]);
        this.size--;
        if (this.size > 0) {
            this.sink(0, this.distances[this.size], this.indexes[this.size]);
        }
        return nearest;
    }

    private void sink(int hole, double distance, int index) {
        int half = this.size / 2;
        while (hole < half) {
            int child = hole * 2 + 1;
            if (child + 1 < this.size && this.before(child + 1, this.distances[child], this.indexes[child])) {
                child++;
            }
            if (!this.before(child, distance, index)) {
                break;
            }
            this.distances[hole] = this.distances[child];
            this.indexes[hole] = this.indexes[child];
            hole = child;
        }
        this.distances[hole] = distance;
        this.indexes[hole] = index;
    }

    private boolean before(int slot, double distance, int index) {
        double other = this.distances[slot];
        return other < distance || other == distance && this.indexes[slot] < index;
    }
}
