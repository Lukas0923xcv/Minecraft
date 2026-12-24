package io.github.lukas0923xcv.dropindex;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/**
 * Where the items of one chunk section lie, by block. A mob or hopper that looks for items within a block or two
 * then doesn't have to test thousands of them. Guarded by the {@link DropIndex} it belongs to.
 *
 * <p>Only the lower four bits of each coordinate count. An item can be outside its section for a moment, and then it
 * is in the same list as those 16 blocks further. The test of the bounding box sorts that out.
 */
final class ItemMap {
    private static final Comparator<Entry> BY_ORDER = Comparator.comparingLong(entry -> entry.order);
    /** For rounding far away from the origin. */
    private static final double SLACK = 0.001;

    private final Entry[] first = new Entry[16 * 16 * 16];
    /** Which of the 16 blocks in a row have items. */
    private final short[] rows = new short[16 * 16];
    private double halfWidth = 0.125;
    private double height = 0.25;

    static int cellOf(AABB box) {
        return Mth.floor(box.minY) << 8 & 0xF00 | Mth.floor((box.minZ + box.maxZ) / 2) << 4 & 0xF0
            | Mth.floor((box.minX + box.maxX) / 2) & 0xF;
    }

    /** Also moves an entry that is already here. */
    void put(Entry entry) {
        AABB box = entry.entity.getBoundingBox();
        this.halfWidth = Math.max(this.halfWidth, Math.max(box.getXsize(), box.getZsize()) / 2);
        this.height = Math.max(this.height, box.getYsize());
        int cell = cellOf(box);
        if (cell != entry.cell) {
            this.remove(entry);
            entry.cell = cell;
            entry.after = this.first[cell];
            if (entry.after != null) {
                entry.after.before = entry;
            }
            this.first[cell] = entry;
            this.rows[cell >> 4] |= (short) (1 << (cell & 15));
        }
    }

    void remove(Entry entry) {
        if (entry.cell < 0) {
            return;
        }
        if (entry.after != null) {
            entry.after.before = entry.before;
        }
        if (entry.before != null) {
            entry.before.after = entry.after;
        } else {
            this.first[entry.cell] = entry.after;
            if (entry.after == null) {
                this.rows[entry.cell >> 4] &= (short) ~(1 << (entry.cell & 15));
            }
        }
        entry.before = null;
        entry.after = null;
        entry.cell = -1;
    }

    void collect(AABB box, List<Entity> out) {
        List<Entry> found = new ArrayList<>();
        double sideways = this.halfWidth + SLACK;
        int minX = Mth.floor(box.minX - sideways);
        int columns = Math.min(Mth.floor(box.maxX + sideways) - minX, 15);
        int row = (1 << columns + 1) - 1 << (minX & 15);
        row = row & 0xFFFF | row >>> 16;
        int minZ = Mth.floor(box.minZ - sideways);
        int maxZ = Math.min(Mth.floor(box.maxZ + sideways), minZ + 15);
        int minY = Mth.floor(box.minY - this.height - SLACK);
        int maxY = Math.min(Mth.floor(box.maxY + SLACK), minY + 15);
        for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
                int start = (y & 15) << 4 | z & 15;
                for (int left = this.rows[start] & row; left != 0; left &= left - 1) {
                    for (Entry entry = this.first[start << 4 | Integer.numberOfTrailingZeros(left)]; entry != null; entry = entry.after) {
                        if (entry.entity.getBoundingBox().intersects(box)) {
                            found.add(entry);
                        }
                    }
                }
            }
        }
        if (found.size() > 1) {
            found.sort(BY_ORDER);
        }
        for (Entry entry : found) {
            out.add(entry.entity);
        }
    }
}
