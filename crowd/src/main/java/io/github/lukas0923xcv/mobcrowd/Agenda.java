package io.github.lukas0923xcv.mobcrowd;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.schedule.Activity;

/**
 * All behaviors of one brain, in the order in which vanilla goes through them. Vanilla keeps them in a tree of maps of
 * sets, mostly with a single behavior in each, and walks through all of it twice per tick.
 */
public final class Agenda<E extends LivingEntity> {
    /** Lithium keeps such a list too, unless its option mixin.ai.task.launch is off. */
    public static final boolean ENABLED = MobCrowd.ENABLED
        && Arrays.stream(Brain.class.getDeclaredFields()).noneMatch(field -> field.getName().equals("runningTasks"));

    private final BehaviorControl<? super E>[] behaviors;
    /** The activity of the behavior, or null if it belongs to the same set as the one before. */
    private final Activity[] activities;
    /** Whether the behavior may be running. The ones that aren't are left out without looking at them. */
    private final boolean[] started;

    @SuppressWarnings("unchecked")
    public Agenda(Map<Integer, Map<Activity, Set<BehaviorControl<? super E>>>> behaviorsByPriority) {
        List<BehaviorControl<? super E>> behaviors = new ArrayList<>();
        List<Activity> activities = new ArrayList<>();
        for (Map<Activity, Set<BehaviorControl<? super E>>> byActivity : behaviorsByPriority.values()) {
            for (Map.Entry<Activity, Set<BehaviorControl<? super E>>> entry : byActivity.entrySet()) {
                Activity activity = entry.getKey();
                for (BehaviorControl<? super E> behavior : entry.getValue()) {
                    behaviors.add(behavior);
                    activities.add(activity);
                    activity = null;
                }
            }
        }
        this.behaviors = behaviors.toArray(new BehaviorControl[0]);
        this.activities = activities.toArray(new Activity[0]);
        this.started = new boolean[this.behaviors.length];
        Arrays.fill(this.started, true);
    }

    public void start(ServerLevel level, E body, long time, Set<Activity> activeActivities) {
        boolean active = false;
        for (int i = 0; i < this.behaviors.length; i++) {
            Activity activity = this.activities[i];
            if (activity != null) {
                active = activeActivities.contains(activity);
            }
            if (active) {
                BehaviorControl<? super E> behavior = this.behaviors[i];
                if (behavior.getStatus() == Behavior.Status.STOPPED) {
                    behavior.tryStart(level, body, time);
                }
                this.started[i] |= behavior.getStatus() == Behavior.Status.RUNNING;
            }
        }
    }

    public List<BehaviorControl<? super E>> running() {
        List<BehaviorControl<? super E>> running = new ObjectArrayList<>();
        for (int i = 0; i < this.behaviors.length; i++) {
            if (this.started[i]) {
                if (this.behaviors[i].getStatus() == Behavior.Status.RUNNING) {
                    running.add(this.behaviors[i]);
                } else {
                    this.started[i] = false;
                }
            }
        }
        return running;
    }
}
