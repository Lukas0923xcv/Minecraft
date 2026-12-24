package io.github.lukas0923xcv.droptest;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/**
 * A piglin picks up gold nuggets on a thread of Async, while the server thread kills it or lets the nuggets merge.
 * However the two meet, all nuggets have to be on the ground once the piglin is dead. Needs Async, because
 * vanilla's lists of entities don't allow a second thread.
 */
final class Pickup {
    private static final int ROUNDS = 3000;
    private static final Vec3 PLACE = new Vec3(0.5, -59, 0.5);

    private final ServerLevel level;
    private final Method execute;
    private final SplittableRandom random = new SplittableRandom(5);
    private final List<ItemEntity> items = new ArrayList<>();
    private long usualNanos = 100_000;
    private volatile long stepNanos;
    private volatile Throwable failure;

    private Pickup(ServerLevel level) throws ReflectiveOperationException {
        this.level = level;
        this.execute = Class.forName("com.axalotl.async.common.ParallelProcessor").getMethod("executeForeground", Runnable.class);
    }

    static String run(ServerLevel level) throws ReflectiveOperationException {
        Pickup pickup = new Pickup(level);
        String kills = pickup.rounds(6, 64, true);
        String merges = pickup.rounds(24, 5, false);
        if (pickup.failure != null) {
            pickup.failure.printStackTrace();
            return "droptest pickup: failed with " + pickup.failure;
        }
        return "droptest pickup: " + ROUNDS + " kills " + kills + ", " + ROUNDS + " merges " + merges;
    }

    private String rounds(int stacks, int count, boolean kill) throws ReflectiveOperationException {
        int wrong = 0;
        long lost = 0;
        for (int i = 0; i < ROUNDS; i++) {
            int found = this.round(stacks, count, kill);
            if (found != stacks * count) {
                wrong++;
                lost += stacks * count - found;
            }
        }
        return wrong + " wrong " + lost + " lost";
    }

    private int round(int stacks, int count, boolean kill) throws ReflectiveOperationException {
        this.items.clear();
        for (int i = 0; i < stacks; i++) {
            ItemEntity item = new ItemEntity(this.level, PLACE.x, PLACE.y, PLACE.z, new ItemStack(Items.GOLD_NUGGET, count));
            item.setDeltaMovement(Vec3.ZERO);
            this.items.add(item);
            this.level.addFreshEntity(item);
        }
        Piglin piglin = EntityTypes.PIGLIN.create(this.level, EntitySpawnReason.COMMAND);
        piglin.setPos(PLACE);
        piglin.setCanPickUpLoot(true);
        this.level.addFreshEntity(piglin);

        this.stepNanos = 0;
        this.execute.invoke(null, (Runnable) () -> {
            long start = System.nanoTime();
            try {
                piglin.aiStep();
            } catch (Throwable e) {
                this.failure = e;
            } finally {
                this.stepNanos = Math.max(1, System.nanoTime() - start);
            }
        });
        long until = System.nanoTime() + this.random.nextLong(this.usualNanos * 3 / 2);
        while (System.nanoTime() < until) {
            Thread.onSpinWait();
        }
        if (kill) {
            this.kill(piglin);
        } else {
            for (ItemEntity item : this.items) {
                if (!item.isRemoved()) {
                    item.tickCount = 40; // looks for others to merge with
                    item.tick();
                }
            }
        }
        while (this.stepNanos == 0) {
            this.level.getChunkSource().pollTask();
        }
        this.usualNanos = (this.usualNanos * 15 + Math.min(this.stepNanos, 2_000_000)) / 16;
        this.kill(piglin);

        int found = 0;
        for (Entity entity : this.level.getAllEntities()) {
            if (entity instanceof ItemEntity item && !item.isRemoved()) {
                found += item.getItem().is(Items.GOLD_NUGGET) ? item.getItem().getCount() : 0;
                this.items.add(item);
            }
        }
        this.items.forEach(Entity::discard);
        piglin.discard();
        return found;
    }

    private void kill(Piglin piglin) {
        if (piglin.isAlive()) {
            piglin.hurtServer(this.level, this.level.damageSources().genericKill(), Float.MAX_VALUE);
        }
    }
}
