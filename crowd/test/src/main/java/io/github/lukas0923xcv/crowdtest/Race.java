package io.github.lukas0923xcv.crowdtest;

import io.github.lukas0923xcv.mobcrowd.CrowdIndex;
import io.github.lukas0923xcv.mobcrowd.PushScope;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.phys.AABB;

/**
 * Searches while other threads move mobs, as with Async. Which position a search sees is a matter of
 * chance, so the mobs only move in ways that leave the right answer the same: "near" ones always touch the
 * searched box, "far" ones never do, and "guests" come and go.
 */
final class Race {
    private static final int NEAR = 750;
    private static final int FAR = 300;
    private static final int GUESTS = 60;
    private static final long NANOS = 4_000_000_000L;
    private static final AABB BOX = new AABB(3, 0, 3, 8.25, 2, 8.25);
    /**
     * Min corners outside of the box. The first two are in the same cell, and x of one with z of the
     * other would be inside, so a half-written row shows up as a wrong hit.
     */
    private static final double[][] OUTSIDE = {{8.30, 8.10}, {8.10, 8.30}, {8.35, 8.05}, {12.0, 4.0}, {4.0, 12.0}};

    private final CrowdIndex index = new CrowdIndex();
    private final List<Entity> near = new ArrayList<>();
    private final List<Entity> far = new ArrayList<>();
    private final List<Entity> guests = new ArrayList<>();
    private final Map<Entity, Integer> places = new IdentityHashMap<>();
    private final AtomicInteger searches = new AtomicInteger();
    private final AtomicInteger moves = new AtomicInteger();
    private final AtomicInteger wrong = new AtomicInteger();

    static String run(ServerLevel level) throws InterruptedException {
        return new Race().race(level);
    }

    private String race(ServerLevel level) throws InterruptedException {
        SplittableRandom random = new SplittableRandom(4);
        for (int i = 0; i < NEAR + FAR; i++) {
            Entity mob = create(level);
            boolean isNear = i % 7 < 5; // NEAR and FAR are 5 to 2
            (isNear ? this.near : this.far).add(mob);
            this.places.put(mob, i);
            move(mob, isNear, random);
            this.index.add(mob);
        }
        for (int i = 0; i < GUESTS; i++) {
            Entity mob = create(level);
            move(mob, true, random);
            this.guests.add(mob);
        }
        this.addWhileLocked(create(level));
        this.chargeTogether();
        long end = System.nanoTime() + NANOS;
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            int part = i;
            threads.add(new Thread(() -> this.move(part, end), "race-move-" + i));
            Entity pusher = create(level);
            threads.add(new Thread(() -> this.search(pusher, end), "race-search-" + i));
        }
        threads.forEach(Thread::start);
        for (Thread thread : threads) {
            thread.join();
        }
        return "crowdtest race: " + this.searches + " searches during " + this.moves + " moves, " + this.wrong + " wrong";
    }

    /**
     * Async holds the monitor of an entity while it is removed, and that waits for its section. So nothing
     * that may run with the section locked can wait for an entity, or the server freezes.
     */
    private void addWhileLocked(Entity mob) throws InterruptedException {
        Thread thread = new Thread(() -> {
            CrowdIndex other = new CrowdIndex();
            other.add(mob);
            mob.setPos(3, 0, 3);
            other.remove(mob);
        }, "race-locked");
        thread.setDaemon(true);
        synchronized (mob) {
            thread.start();
            thread.join(5_000);
            if (thread.isAlive()) {
                this.fail(new IllegalStateException("adding a mob waits for the monitor of the mob"));
            }
        }
        thread.join();
    }

    /** Mobs that die at the same moment near a sculk catalyst all add to its list of charges. */
    private void chargeTogether() throws InterruptedException {
        for (int round = 0; round < 500; round++) {
            SculkSpreader spreader = SculkSpreader.createLevelSpreader();
            CountDownLatch start = new CountDownLatch(1);
            List<Thread> threads = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                threads.add(new Thread(() -> {
                    try {
                        start.await();
                        for (int n = 0; n < 7; n++) {
                            spreader.addCursors(BlockPos.ZERO, 5);
                        }
                    } catch (Throwable t) {
                        this.fail(t);
                    }
                }, "race-charge-" + i));
            }
            threads.forEach(Thread::start);
            start.countDown();
            for (Thread thread : threads) {
                thread.join();
            }
            // 28 fit, the limit is 32
            if (spreader.getCursors().size() != 28 || spreader.getCursors().contains(null)) {
                this.fail(new IllegalStateException("charges lost: " + spreader.getCursors().size() + " of 28"));
                return;
            }
        }
    }

    private static Entity create(ServerLevel level) {
        return EntityTypes.ZOMBIFIED_PIGLIN.create(level, EntitySpawnReason.COMMAND);
    }

    private static void move(Entity mob, boolean near, SplittableRandom random) {
        double half = mob.getBbWidth() / 2.0;
        if (near) {
            mob.setPos(4 + random.nextDouble() * 3, 0, 4 + random.nextDouble() * 3);
        } else {
            double[] corner = OUTSIDE[random.nextInt(OUTSIDE.length)];
            mob.setPos(corner[0] + half, 0, corner[1] + half);
        }
    }

    private void move(int part, long end) {
        try {
            SplittableRandom random = new SplittableRandom(part);
            List<Entity> present = new ArrayList<>();
            List<Entity> absent = new ArrayList<>(this.guests.subList(part * GUESTS / 3, (part + 1) * GUESTS / 3));
            while (System.nanoTime() < end) {
                for (int i = 0; i < 20; i++) {
                    boolean isNear = random.nextInt(4) != 0;
                    List<Entity> mobs = isNear ? this.near : this.far;
                    // each mob belongs to one thread, as in a tick
                    move(mobs.get(random.nextInt(mobs.size() / 3) * 3 + part), isNear, random);
                }
                List<Entity> from = random.nextBoolean() ? present : absent;
                if (!from.isEmpty()) {
                    Entity guest = from.remove(random.nextInt(from.size()));
                    if (from == present) {
                        this.index.remove(guest);
                        absent.add(guest);
                    } else {
                        this.index.add(guest);
                        present.add(guest);
                    }
                }
                this.moves.addAndGet(21);
            }
        } catch (Throwable t) {
            this.fail(t);
        }
    }

    private void search(Entity pusher, long end) {
        try {
            PushScope scope = PushScope.get();
            while (System.nanoTime() < end) {
                scope.begin(pusher); // without it, the shortcuts for ordinary mobs are off
                scope.search(pusher, entity -> true);
                boolean usable = this.index.collect(pusher, BOX, scope);
                List<Entity> found = scope.finish();
                if (!usable || !this.isRight(found)) {
                    this.wrong.incrementAndGet();
                }
                this.searches.incrementAndGet();
            }
        } catch (Throwable t) {
            this.fail(t);
        }
    }

    private boolean isRight(List<Entity> found) {
        int nearFound = 0;
        int last = -1;
        Map<Entity, Boolean> guestsFound = new IdentityHashMap<>();
        for (Entity mob : found) {
            Integer place = this.places.get(mob);
            if (place == null) {
                if (guestsFound.put(mob, true) != null) {
                    return false;
                }
            } else if (place <= last || mob.getBoundingBox().minX >= 8.0 || mob.getBoundingBox().minZ >= 8.0) {
                return false; // out of order, twice, or a far one
            } else {
                last = place;
                nearFound++;
            }
        }
        return nearFound == NEAR;
    }

    private void fail(Throwable t) {
        this.wrong.incrementAndGet();
        t.printStackTrace();
    }
}
