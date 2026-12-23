package io.github.lukas0923xcv.exactmobs;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Which entity classes the engine can calculate itself. */
final class Kinds {
    /** They switch their physics on and off, which nothing reports. */
    private static final List<Class<?>> NO_PHYSICS = List.of(Vex.class, ArmorStand.class, Player.class, EnderDragon.class);

    /** False for items, arrows and so on: {@code Entity.isPushable} always says no. */
    private static final ClassValue<Boolean> CAN_BE_PUSHED = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return declaredIn(type, "isPushable") != Entity.class;
        }
    };

    /** True for classes that use all code of LivingEntity and Entity that has to do with pushes unchanged. */
    private static final ClassValue<Boolean> PLAIN = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return LivingEntity.class.isAssignableFrom(type)
                && NO_PHYSICS.stream().noneMatch(c -> c.isAssignableFrom(type))
                && declaredIn(type, "pushEntities") == LivingEntity.class
                && declaredIn(type, "doPush", Entity.class) == LivingEntity.class
                && declaredIn(type, "push", Entity.class) == LivingEntity.class
                && declaredIn(type, "push", double.class, double.class, double.class) == Entity.class
                && declaredIn(type, "isPushable") == LivingEntity.class
                && declaredIn(type, "onClimbable") == LivingEntity.class
                && declaredIn(type, "isAlive") == LivingEntity.class
                && declaredIn(type, "getHealth") == LivingEntity.class
                && declaredIn(type, "isSleeping") == LivingEntity.class
                && declaredIn(type, "isAlwaysTicking") == Entity.class
                && declaredIn(type, "isSpectator") == Entity.class
                && declaredIn(type, "isVehicle") == Entity.class
                && declaredIn(type, "getTeam") == Entity.class
                && declaredIn(type, "setDeltaMovement", Vec3.class) == Entity.class
                && declaredIn(type, "getDeltaMovement") == Entity.class;
        }
    };

    /** False for boats, shulkers and so on: other entities can stand on them or bump into them. */
    private static final ClassValue<Boolean> CAN_BE_HIT = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return declaredIn(type, "canBeCollidedWith", Entity.class) != Entity.class;
        }
    };

    /** True for classes that move and collide as Entity does. */
    private static final ClassValue<Boolean> PLAIN_MOVEMENT = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return declaredIn(type, "canCollideWith", Entity.class) == Entity.class;
        }
    };

    private Kinds() {
    }

    static boolean canBePushed(Class<?> type) {
        return CAN_BE_PUSHED.get(type);
    }

    static boolean canBeHit(Class<?> type) {
        return CAN_BE_HIT.get(type);
    }

    static boolean movesPlainly(Class<?> type) {
        return PLAIN_MOVEMENT.get(type);
    }

    static boolean isPlain(Class<?> type) {
        return PLAIN.get(type);
    }

    static Class<?> declaredIn(Class<?> type, String name, Class<?>... parameters) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(name) && Arrays.equals(m.getParameterTypes(), parameters)) {
                    return c;
                }
            }
        }
        return null;
    }
}
