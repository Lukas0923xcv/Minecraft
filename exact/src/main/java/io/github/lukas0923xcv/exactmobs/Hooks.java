package io.github.lukas0923xcv.exactmobs;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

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

    /** Which chunks tick, or who is in a team. */
    public static void startOver() {
        Phase phase = Engine.current();
        if (phase != null) {
            phase.restart = true;
        }
    }
}
