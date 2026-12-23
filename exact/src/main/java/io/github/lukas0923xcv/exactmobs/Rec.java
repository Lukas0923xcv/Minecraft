package io.github.lukas0923xcv.exactmobs;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One entity during the entity phase of a level.
 *
 * <p>While {@link #held}, the server thread owns it and the entity's own field holds its motion. Otherwise the
 * motion is {@link #mx}, {@link #my}, {@link #mz} plus every push since event {@link #epoch}, and whoever has
 * the lock may add those.
 */
public final class Rec {
    /** Can be pushed and does nothing but the plain arithmetic. Only these are calculated by the engine. */
    static final int REGULAR = 0;
    /** Anything else that may take part in a push. Whoever touches it uses vanilla's code. */
    static final int ODD = 1;
    /** Certainly not pushable: dead or removed. */
    static final int INERT = 2;

    private static final VarHandle LOCK;

    static {
        try {
            LOCK = MethodHandles.lookup().findVarHandle(Rec.class, "lock", int.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    final Phase phase;
    final Entity entity;
    final EntityState state;
    /** Its place in the list of the phase. */
    int id;

    // Only used by the server thread.
    boolean held = true;
    boolean dirty;
    int kind = INERT;
    int rank;
    /** The new rank after it changed its section, or -1. */
    int nextRank = -1;
    int oddIndex = -1;
    Cell cell;
    /** Null if no row stands for it at the moment. */
    Rows rows;
    int row;
    /** The block at its feet, if the engine looked it up before vanilla did. */
    BlockState feet;

    // Guarded by the lock.
    private int lock = 1;
    double minX;
    double minY;
    double minZ;
    double maxX;
    double maxY;
    double maxZ;
    double x;
    double z;
    double mx;
    double my;
    double mz;
    /** All events before this one are contained in the motion. */
    int epoch;
    /** The event in which this mob pushed its neighbours, until that is calculated. */
    int ownTime = -1;
    /** Somebody asked whether it is pushable, which makes vanilla look up the block at its feet. */
    boolean asked;
    boolean pushed;

    Rec(Phase phase, Entity entity, int id) {
        this.phase = phase;
        this.entity = entity;
        this.state = (EntityState) entity;
        this.id = id;
    }

    boolean tryLock() {
        return (int) LOCK.getOpaque(this) == 0 && LOCK.compareAndSet(this, 0, 1);
    }

    void lock() {
        while (!this.tryLock()) {
            if (this.phase.failure != null) {
                throw new IllegalStateException("Calculating the pushes of mobs failed", this.phase.failure);
            }
            Thread.onSpinWait();
        }
    }

    void unlock() {
        LOCK.setRelease(this, 0);
    }

    /** May be out of date, only to decide whether it is worth a look. */
    int epochHint() {
        return this.epoch;
    }
}
