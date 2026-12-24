package io.github.lukas0923xcv.dropindex;

import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/**
 * The drops of one chunk section, grouped by what they can merge with: items by item type and count, XP orbs
 * by value and by their id modulo 40. Each group keeps the order of the section's own list.
 *
 * <p>With Async several threads get here. The lock of the index is always the last one taken: nothing in here
 * calls code that could wait for another lock.
 */
public final class DropIndex {
    /** Items that stack higher than this are searched the vanilla way, see {@link DropSearch}. */
    static final int MAX_COUNT = 64;

    private final Map<Object, Bucket> buckets = new HashMap<>();
    private long nextOrder;
    private boolean usable = true;
    /** Only there once something has searched this section by place. */
    private volatile ItemMap map;

    record OrbKey(int value, int id) {}

    public static Object orbKey(int value, int id) {
        return new OrbKey(value, id % 40);
    }

    public void add(Entity entity) {
        Dropped dropped = (Dropped) entity;
        Entry old = dropped.dropindex$entry();
        if (old != null) {
            old.index.remove(old);
        }
        ItemStack stack = entity instanceof ItemEntity item ? item.getItem() : null;
        Entry entry;
        synchronized (this) {
            entry = new Entry(this, entity, this.nextOrder++);
            // Ids only get negative after two billion entities. Vanilla's own calculation is different there.
            if (stack == null && entity.getId() < 0) {
                this.usable = false;
            }
            dropped.dropindex$setEntry(entry);
        }
        this.update(entry, stack);
    }

    public void remove(Entity entity) {
        Entry entry = ((Dropped) entity).dropindex$entry();
        if (entry != null && entry.index == this) {
            this.remove(entry);
        }
    }

    private synchronized void remove(Entry entry) {
        this.leaveBucket(entry);
        ItemMap map = this.map;
        if (map != null) {
            map.remove(entry);
        }
        forget(entry);
    }

    private static void forget(Entry entry) {
        listen(entry, null);
        Dropped dropped = (Dropped) entry.entity;
        if (dropped.dropindex$entry() == entry) {
            dropped.dropindex$setEntry(null);
        }
    }

    /** Puts the entry where it belongs now. Costs next to nothing if nothing has changed. */
    synchronized void update(Entry entry, ItemStack stack) {
        if (((Dropped) entry.entity).dropindex$entry() != entry) {
            return; // removed in the meantime
        }
        Object key;
        int count = 0;
        if (stack != null) {
            listen(entry, stack);
            key = stack.getItem();
            count = Math.clamp(stack.getCount(), 0, MAX_COUNT);
        } else {
            key = orbKey(((ExperienceOrb) entry.entity).getValue(), entry.entity.getId());
        }
        if (entry.bucket != null && entry.bucket.key.equals(key)) {
            entry.bucket.setCount(entry.slot, count);
        } else {
            this.leaveBucket(entry);
            this.buckets.computeIfAbsent(key, Bucket::new).insert(entry, count);
        }
        ItemMap map = this.map;
        if (map != null && entry.cell < 0 && stack != null) {
            map.put(entry);
        }
    }

    void onMoved(Entry entry) {
        // Whoever makes the map reads the boxes after it has set this field, so one of the two sees the new place
        ItemMap map = this.map;
        if (map != null && entry.cell != ItemMap.cellOf(entry.entity.getBoundingBox()) && entry.entity instanceof ItemEntity) {
            synchronized (this) {
                if (((Dropped) entry.entity).dropindex$entry() == entry && this.map == map) {
                    map.put(entry);
                }
            }
        }
    }

    /** Appends the items that touch this box, in the order of the section's list. */
    public synchronized boolean near(AABB box, List<Entity> out) {
        if (!this.usable) {
            return false;
        }
        ItemMap map = this.map;
        if (map == null) {
            this.map = map = new ItemMap();
            VarHandle.fullFence();
            for (Bucket bucket : this.buckets.values()) {
                for (Entry entry : bucket.entries) {
                    if (entry != null && entry.entity instanceof ItemEntity) {
                        map.put(entry);
                    }
                }
            }
        }
        map.collect(box, out);
        return true;
    }

    private void leaveBucket(Entry entry) {
        Bucket bucket = entry.bucket;
        if (bucket != null) {
            bucket.remove(entry);
            if (bucket.size == 0) {
                this.buckets.remove(bucket.key);
            }
        }
    }

    private static void listen(Entry entry, ItemStack stack) {
        if (entry.stack != stack) {
            if (entry.stack != null && ((CountedStack) (Object) entry.stack).dropindex$listener() == entry) {
                ((CountedStack) (Object) entry.stack).dropindex$setListener(null);
            }
            entry.stack = stack;
        }
        if (stack != null) {
            ((CountedStack) (Object) stack).dropindex$setListener(entry);
        }
    }

    /** Appends all drops with this key and at most this count, in the order of the section's list. */
    public synchronized boolean collect(Object key, int maxCount, List<Entity> out) {
        if (this.usable) {
            Bucket bucket = this.buckets.get(key);
            if (bucket != null) {
                bucket.collect(maxCount, out);
            }
        }
        return this.usable;
    }

    public synchronized void dispose() {
        this.usable = false;
        for (Bucket bucket : this.buckets.values()) {
            for (Entry entry : bucket.entries) {
                if (entry != null) {
                    forget(entry);
                }
            }
        }
        this.buckets.clear();
        this.map = null;
    }

    static final class Bucket {
        private static final int GAP = Integer.MAX_VALUE;

        final Object key;
        /** Sorted by {@link Entry#order}, with gaps where one was removed. */
        private Entry[] entries = new Entry[4];
        private int[] counts = new int[4];
        private int end;
        private int size;
        /** How many entries have which count, to know when a search has found everything. */
        private final int[] perCount;

        Bucket(Object key) {
            this.key = key;
            this.perCount = new int[key instanceof OrbKey ? 1 : MAX_COUNT + 1];
        }

        void setCount(int slot, int count) {
            this.perCount[this.counts[slot]]--;
            this.perCount[count]++;
            this.counts[slot] = count;
        }

        void insert(Entry entry, int count) {
            if (this.end == this.entries.length) {
                this.compact(Math.max(4, this.size * 2));
            }
            int slot = this.end++;
            // Only an item that was swapped for another one belongs further to the front
            while (slot > 0 && (this.entries[slot - 1] == null || this.entries[slot - 1].order > entry.order)) {
                slot--;
                this.put(slot + 1, this.entries[slot], this.counts[slot]);
            }
            this.put(slot, entry, count);
            entry.bucket = this;
            this.perCount[count]++;
            this.size++;
        }

        void remove(Entry entry) {
            this.perCount[this.counts[entry.slot]]--;
            this.put(entry.slot, null, GAP);
            entry.bucket = null;
            this.size--;
            if (this.end > 8 && this.end > this.size * 2) {
                this.compact(Math.max(4, this.size * 2));
            }
        }

        private void put(int slot, Entry entry, int count) {
            this.entries[slot] = entry;
            this.counts[slot] = count;
            if (entry != null) {
                entry.slot = slot;
            }
        }

        private void compact(int capacity) {
            Entry[] oldEntries = this.entries;
            int[] oldCounts = this.counts;
            int oldEnd = this.end;
            this.entries = new Entry[capacity];
            this.counts = new int[capacity];
            Arrays.fill(this.counts, GAP);
            this.end = 0;
            for (int i = 0; i < oldEnd; i++) {
                if (oldEntries[i] != null) {
                    this.put(this.end++, oldEntries[i], oldCounts[i]);
                }
            }
        }

        void collect(int maxCount, List<Entity> out) {
            int left = 0;
            for (int count = Math.min(maxCount, this.perCount.length - 1); count >= 0; count--) {
                left += this.perCount[count];
            }
            int[] counts = this.counts;
            for (int i = 0; left > 0; i++) {
                if (counts[i] <= maxCount) {
                    out.add(this.entries[i].entity);
                    left--;
                }
            }
        }
    }
}
