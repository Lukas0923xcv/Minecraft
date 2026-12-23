package io.github.lukas0923xcv.exactmobs;

import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What the mixins call. */
public final class Hooks {
    private Hooks() {
    }

    public static void motionNeeded(Rec rec) {
        if (!rec.held) {
            rec.phase.hold(rec);
        }
    }

    /** Its box, or something that decides whether it can be pushed. */
    public static void changed(Rec rec) {
        rec.phase.markDirty(rec);
    }

    public static void feetForgotten(Rec rec) {
        rec.phase.forgetFeet(rec);
    }

    public static void enteredSection(Object entity) {
        Phase phase = Engine.current();
        if (phase != null && entity instanceof Entity e && phase.level.getServer().isSameThread()) {
            phase.enteredSection(e);
        }
    }

    public static void blockChanged(Level level, BlockPos pos) {
        Phase phase = Engine.current();
        if (phase != null && phase.level == level && phase.level.getServer().isSameThread()) {
            phase.blockChanged(pos);
        }
    }

    /** {@code Entity.collide}, with a shortcut while the engine is active. */
    public static Vec3 collide(Rec rec, Vec3 movement, Function<Vec3, Vec3> vanilla) {
        Vec3 result = rec.phase.collide(rec.entity, movement);
        if (Engine.VERIFY) {
            if (result == null) {
                Collisions.LEFT.incrementAndGet();
                return vanilla.apply(movement);
            }
            Collisions.CHECKED.incrementAndGet();
            Vec3 expected = vanilla.apply(movement);
            if (!Collisions.isSame(result, expected) && Collisions.WRONG.incrementAndGet() <= 10) {
                Engine.LOG.error("exactmobs mismatch: {} at {} moves {}: {} instead of {}", rec.entity, rec.entity.getBoundingBox(),
                    movement, result, expected);
            }
            return expected;
        }
        return result != null ? result : vanilla.apply(movement);
    }

    /** {@code CollisionGetter.findSupportingBlock} */
    public static Optional<BlockPos> findSupportingBlock(Rec rec, AABB box, Supplier<Optional<BlockPos>> vanilla) {
        Optional<BlockPos> result = rec.phase.restart ? null : rec.phase.collisions().findSupportingBlock(rec.entity, box);
        if (result == null) {
            return vanilla.get();
        }
        if (Engine.VERIFY) {
            check(rec, "supporting block", result.equals(vanilla.get()));
        }
        return result;
    }

    /** {@code Entity.isInWall} looks for blocks that suffocate at the eyes of a mob. Air doesn't. */
    public static boolean isInWall(Rec rec, float width, BooleanSupplier vanilla) {
        Entity entity = rec.entity;
        double reach = width * 0.8F / 2.0 + 1.0E-6;
        double y = entity.getEyeY();
        if (rec.phase.restart || !rec.phase.collisions().isAir(entity.getX() - reach, y - 1.0E-6, entity.getZ() - reach,
            entity.getX() + reach, y + 1.0E-6, entity.getZ() + reach)) {
            return vanilla.getAsBoolean();
        }
        if (Engine.VERIFY) {
            check(rec, "wall", !vanilla.getAsBoolean());
        }
        return false;
    }

    /** How far vanilla may look beyond the box of a mob, because it moves corners into the middle of a block. */
    private static final double MARGIN = 2.0E-5;

    /**
     * Whether there is only air everywhere between two places of a mob. Then no block has an effect on it. Vanilla
     * makes the box a bit smaller first, so the block that a mob stands on doesn't count.
     */
    public static boolean isInAir(Rec rec, AABB from, AABB to) {
        Phase phase = rec.phase;
        if (phase.restart || phase.level.getServer().debugSubscribers().hasAnySubscriberFor(DebugSubscriptions.ENTITY_BLOCK_INTERSECTIONS)) {
            return false;
        }
        boolean feetAreExact = to.minY <= from.minY && !isAtEdge(from.maxY) && !isAtEdge(to.maxY);
        return phase.collisions().isAir(Math.min(from.minX, to.minX) - MARGIN,
            Math.min(from.minY, to.minY) + (feetAreExact ? 1.0E-6 : -MARGIN), Math.min(from.minZ, to.minZ) - MARGIN,
            Math.max(from.maxX, to.maxX) + MARGIN, Math.max(from.maxY, to.maxY) + MARGIN, Math.max(from.maxZ, to.maxZ) + MARGIN);
    }

    private static boolean isAtEdge(double y) {
        return Math.abs(y - Math.rint(y)) < MARGIN;
    }

    public static boolean isVerifying() {
        return Engine.VERIFY;
    }

    public static void check(Rec rec, String what, boolean same) {
        Collisions.CHECKED.incrementAndGet();
        if (!same && Collisions.WRONG.incrementAndGet() <= 10) {
            Engine.LOG.error("exactmobs mismatch: {} of {}", what, rec.entity);
        }
    }

    /** Which chunks tick, or who is in a team. */
    public static void startOver() {
        Phase phase = Engine.current();
        if (phase != null) {
            phase.restart = true;
        }
    }
}
