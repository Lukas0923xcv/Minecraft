package io.github.lukas0923xcv.droptest;

import io.github.lukas0923xcv.dropindex.DropIndex;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Three threads add, remove, move and change drops of one index while a fourth one searches it, as with Async. The
 * searches must not fail, and in the end the index has to hold exactly what the list of the section holds,
 * in the same order.
 */
final class Race {
    private static final int DROPS = 300;
    private static final long NANOS = 3_000_000_000L;
    private static final Item[] ITEMS = {Items.GOLD_NUGGET, Items.ROTTEN_FLESH, Items.COBBLESTONE};
    private static final int VALUES = 3;

    private final DropIndex index = new DropIndex();
    /** Stands for the section: Async guards its list, and with it the calls of add and remove, with its monitor. */
    private final List<Entity> section = new ArrayList<>();
    private final AtomicInteger changes = new AtomicInteger();
    private final AtomicInteger searches = new AtomicInteger();
    private final AtomicInteger failed = new AtomicInteger();

    static String run(ServerLevel level) throws InterruptedException {
        return new Race().race(level);
    }

    private String race(ServerLevel level) throws InterruptedException {
        long end = System.nanoTime() + NANOS;
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 3; t++) {
            List<Entity> own = new ArrayList<>();
            for (int i = 0; i < DROPS; i++) {
                own.add(i % 3 == 0 ? new ExperienceOrb(level, Vec3.ZERO, Vec3.ZERO, 1 + i % VALUES)
                    : new ItemEntity(level, 0, 0, 0, new ItemStack(ITEMS[i % ITEMS.length], 1 + i % 64)));
            }
            SplittableRandom random = new SplittableRandom(t);
            threads.add(this.start(() -> this.change(own.get(random.nextInt(DROPS)), random), end));
        }
        SplittableRandom random = new SplittableRandom(9);
        threads.add(this.start(() -> {
            this.index.collect(ITEMS[random.nextInt(ITEMS.length)], random.nextInt(64), new ArrayList<>());
            this.index.collect(DropIndex.orbKey(1 + random.nextInt(VALUES), random.nextInt(40)), 0, new ArrayList<>());
            this.index.near(box(random), new ArrayList<>());
            this.searches.incrementAndGet();
        }, end));
        for (Thread thread : threads) {
            thread.join(20_000);
            if (thread.isAlive()) {
                return "droptest race: a thread hangs";
            }
        }
        int wrong = this.compare();
        this.index.dispose();
        return String.format("droptest race: %d searches during %d changes, %d failed, %d wrong", this.searches.get(),
            this.changes.get(), this.failed.get(), wrong);
    }

    private Thread start(Runnable step, long end) {
        Thread thread = new Thread(() -> {
            while (System.nanoTime() < end) {
                try {
                    step.run();
                } catch (RuntimeException e) {
                    if (this.failed.incrementAndGet() == 1) {
                        e.printStackTrace();
                    }
                }
            }
        }, "droptest race");
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    private void change(Entity entity, SplittableRandom random) {
        this.changes.incrementAndGet();
        int what = random.nextInt(6);
        if (what < 2) {
            synchronized (this.section) {
                if (this.section.remove(entity)) {
                    this.index.remove(entity);
                } else {
                    this.section.add(entity);
                    this.index.add(entity);
                }
            }
        } else if (entity instanceof ItemEntity item) {
            if (what >= 4) {
                // Outside of the section too, like an item on its way to the next one
                item.setPos(random.nextDouble(-2, 18), random.nextDouble(-2, 18), random.nextDouble(-2, 18));
            } else if (what == 2) {
                item.getItem().setCount(1 + random.nextInt(64));
            } else {
                item.setItem(new ItemStack(ITEMS[random.nextInt(ITEMS.length)], 1 + random.nextInt(64)));
            }
        }
    }

    /** From a hopper's to more than a whole section. */
    private static AABB box(SplittableRandom random) {
        Vec3 corner = new Vec3(random.nextDouble(-3, 18), random.nextDouble(-3, 18), random.nextDouble(-3, 18));
        double size = random.nextInt(8) == 0 ? 20 : 3;
        return new AABB(corner, corner.add(random.nextDouble(0, size), random.nextDouble(0, size), random.nextDouble(0, size)));
    }

    private int compare() {
        int wrong = 0;
        SplittableRandom random = new SplittableRandom(5);
        for (int i = 0; i < 2000; i++) {
            AABB box = box(random);
            List<Entity> found = new ArrayList<>();
            wrong += this.index.near(box, found) && found.equals(this.section.stream()
                .filter(e -> e instanceof ItemEntity && e.getBoundingBox().intersects(box)).toList()) ? 0 : 1;
        }
        for (Item item : ITEMS) {
            for (int max = 0; max < 64; max++) {
                int limit = max;
                wrong += this.compare(item, max, this.section.stream()
                    .filter(e -> e instanceof ItemEntity i && i.getItem().is(item) && i.getItem().getCount() <= limit).toList());
            }
        }
        for (int value = 1; value <= VALUES; value++) {
            for (int id = 0; id < 40; id++) {
                int wantedValue = value;
                int wantedId = id;
                wrong += this.compare(DropIndex.orbKey(value, id), 0, this.section.stream()
                    .filter(e -> e instanceof ExperienceOrb o && o.getValue() == wantedValue && o.getId() % 40 == wantedId).toList());
            }
        }
        return wrong;
    }

    private int compare(Object key, int max, List<Entity> expected) {
        List<Entity> found = new ArrayList<>();
        return this.index.collect(key, max, found) && found.equals(expected) ? 0 : 1;
    }
}
