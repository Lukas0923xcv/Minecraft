package io.github.lukas0923xcv.mobcrowd;

import java.lang.invoke.VarHandle;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * What mobcrowd knows about one entity: its place in the {@link CrowdIndex}, and the pushes it got since
 * something last asked for its motion.
 *
 * <p>Vanilla creates a new Vec3 for every push, and in a crowd that is several million objects per tick.
 * Here the sum is kept in plain numbers, and the Vec3 is only created when something asks for it. The
 * additions are the same ones in the same order, so the result is the same to the last bit. With Async, two
 * threads that push the same mob at the same moment can lose one of the pushes, exactly as with the Vec3.
 */
public final class Body {
    // Flags, copied into the cell. All of them are off when the answer is unknown, and vanilla is asked then.
    /** Pushable by a mob without a team, provided that its chunk ticks. */
    static final int TARGET = 1;
    /** {@code push(Entity)} does nothing but its arithmetic: ordinary class, awake, with physics. */
    static final int PLAIN = 2;
    /** Nobody rides on it. */
    static final int UNRIDDEN = 4;
    /** A boat. It is pushable everywhere, and {@code push(Entity)} compares heights before its arithmetic. */
    static final int BOAT = 16;
    /**
     * Dead or removed, so nothing pushes it, whoever asks. A mob stays in the world for a second after its death,
     * and in a farm that kills by cramming or with a sword that is a good part of the crowd.
     * The same goes for a mob in a ladder or vines, like the thousands that wait in the shaft of some farms.
     */
    static final int NEVER = 32;
    /** Like {@link #TARGET}, unless there is a ladder below: it stands in an open trapdoor, which may be a part of one. */
    static final int IN_TRAPDOOR = 64;

    /**
     * Held while an entity gets its body, and nothing else is locked under it. The monitor of the entity won't
     * do: Async holds it while the entity leaves its section, and a search may hold the section here.
     */
    private static final Object CREATION = new Object();

    final Entity entity;

    // Only written under the monitor of the cell, and moved to another cell only under the lock of the index.
    volatile Cell cell;
    int slot;
    int order;
    /** The number of the cell in the index. */
    int column;
    volatile CrowdIndex index;

    private double motionX;
    private double motionY;
    private double motionZ;
    /** True while the numbers are newer than the entity's Vec3. */
    private boolean pushed;

    private Body(Entity entity) {
        this.entity = entity;
    }

    public static Body of(Entity entity) {
        Body body = ((IndexedEntity) entity).mobcrowd$body();
        if (body == null) {
            synchronized (CREATION) {
                body = ((IndexedEntity) entity).mobcrowd$body();
                if (body == null) {
                    body = new Body(entity);
                    ((IndexedEntity) entity).mobcrowd$setBody(body);
                }
            }
        }
        return body;
    }

    /** Called after the bounding box of the entity changed, or its position without the box. */
    public static void onMoved(Entity entity) {
        Body body = ((IndexedEntity) entity).mobcrowd$body();
        if (body == null) {
            VarHandle.fullFence(); // pairs with the one in Cell.add
            body = ((IndexedEntity) entity).mobcrowd$body();
        }
        if (body == null) {
            return;
        }
        CrowdIndex index = body.index;
        if (index == null) {
            VarHandle.fullFence();
            index = body.index;
        }
        if (index != null) {
            index.moved(body);
        }
    }

    /** Called after anything changed that {@link #readFlags} reads. */
    public static void onStateChanged(Entity entity) {
        Body body = ((IndexedEntity) entity).mobcrowd$body();
        if (body == null) {
            VarHandle.fullFence(); // pairs with the one in Cell.add
            body = ((IndexedEntity) entity).mobcrowd$body();
        }
        if (body != null) {
            body.updateFlags();
        }
    }

    private void updateFlags() {
        Cell cell = this.cell;
        if (cell == null) {
            VarHandle.fullFence();
            cell = this.cell;
        }
        // If the mob is moved to another cell in between, that cell reads the current values itself.
        if (cell != null) {
            cell.updateFlags(this);
        }
    }

    /** Tells the cell that the entity has moved within it. */
    void updateBox() {
        Cell cell = this.cell;
        if (cell == null) {
            VarHandle.fullFence();
            cell = this.cell;
        }
        // see above
        if (cell != null) {
            cell.updateBox(this);
        }
    }

    int readFlags() {
        Entity entity = this.entity;
        Class<?> type = entity.getClass();
        int flags = entity.isVehicle() ? 0 : UNRIDDEN;
        if (entity instanceof LivingEntity && PushScope.isPlain(type)) {
            LivingState living = (LivingState) entity;
            if (!entity.noPhysics && !living.mobcrowd$readSleeping()) {
                flags |= PLAIN;
            }
            if (!PushScope.isPlainTarget(type)) {
                return flags;
            }
            if (entity.isRemoved() || !living.mobcrowd$readHasHealth()) {
                flags |= NEVER;
            } else {
                BlockState state = ((IndexedEntity) entity).mobcrowd$knownBlock();
                if (state != null && state.is(BlockTags.CLIMBABLE) && !((LivingEntity) entity).isFallFlying()) {
                    flags |= NEVER;
                } else if (state != null && !state.is(BlockTags.CLIMBABLE)) {
                    flags |= state.getBlock() instanceof TrapDoorBlock && state.getValue(TrapDoorBlock.OPEN) ? IN_TRAPDOOR : TARGET;
                }
            }
        } else if (PushScope.isBoat(type) && !entity.noPhysics) {
            flags |= PLAIN | BOAT;
        }
        return flags;
    }

    /** {@code setDeltaMovement(getDeltaMovement().add(dx, 0.0, dz))} and {@code needsSync = true} */
    void push(double dx, double dz) {
        boolean pushed = this.pushed;
        double x;
        double y;
        double z;
        if (pushed) {
            VarHandle.loadLoadFence();
            x = this.motionX;
            y = this.motionY;
            z = this.motionZ;
        } else {
            // sendChanges is the only one who clears it, and it takes the sum afterwards (see ServerEntityMixin)
            this.entity.needsSync = true;
            Vec3 stored = ((IndexedEntity) this.entity).mobcrowd$storedMotion();
            x = stored.x;
            y = stored.y;
            z = stored.z;
        }
        if (MobCrowd.VERIFY) {
            MobCrowd.verify(this.entity, this.entity.needsSync);
        }
        x += dx;
        y += 0.0;
        z += dz;
        if (Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)) {
            this.motionX = x;
            this.motionY = y;
            this.motionZ = z;
            if (!pushed) {
                VarHandle.storeStoreFence();
                this.pushed = true;
            }
        }
    }

    /** @return the motion with all pushes, or null if the entity's Vec3 is current */
    public Vec3 motion() {
        if (!this.pushed) {
            return null;
        }
        VarHandle.loadLoadFence();
        return new Vec3(this.motionX, this.motionY, this.motionZ);
    }

    /**
     * The entity's Vec3 is current now, either because the sum was stored in it or because it got a new
     * motion. Only to be called after the Vec3 was stored: a push on another thread starts from it.
     */
    public void onMotionStored() {
        VarHandle.storeStoreFence();
        if (this.pushed) {
            this.pushed = false;
        }
    }

}
