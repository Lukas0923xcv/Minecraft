package io.github.lukas0923xcv.mobcrowd;

import java.util.Arrays;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Sorts the mobs around another one by distance, those at the same distance in the order of the list. Vanilla's
 * comparator works out two distances for every comparison, and Async's looks both of them up in a map.
 */
public final class Nearest {
    private static final int INDEX = (1 << 12) - 1;

    private Nearest() {
    }

    /** @return false if there are too many for this, and then the list is as before */
    public static boolean sort(List<LivingEntity> mobs, Entity center) {
        int count = mobs.size();
        if (count > INDEX) {
            return false;
        }
        LivingEntity[] unsorted = mobs.toArray(new LivingEntity[0]);
        double[] distances = new double[count];
        long[] keys = new long[count];
        for (int i = 0; i < count; i++) {
            distances[i] = center.distanceToSqr(unsorted[i]);
            // The bits of a positive double sort like the number. The place in the list replaces the lowest ones.
            keys[i] = Double.doubleToRawLongBits(distances[i]) & ~INDEX | i;
        }
        Arrays.sort(keys);
        for (int i = 0; i < count; i++) {
            long key = keys[i];
            double distance = distances[(int) key & INDEX];
            int place = i;
            // only for distances that differ in nothing but those lowest bits
            while (place > 0 && distances[(int) keys[place - 1] & INDEX] > distance) {
                keys[place] = keys[place - 1];
                place--;
            }
            keys[place] = key;
        }
        for (int i = 0; i < count; i++) {
            mobs.set(i, unsorted[(int) keys[i] & INDEX]);
        }
        return true;
    }
}
