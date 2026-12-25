package io.github.lukas0923xcv.crowdtest;

/** Counts how often a player ticked after a mob of its world. Players tick on the server thread, mobs with Async on others. */
public final class TickOrder {
    private static volatile boolean mobTicked;
    private static int players;
    private static int late;

    private TickOrder() {}

    public static void start() {
        mobTicked = false;
    }

    public static void mob() {
        if (!mobTicked) {
            mobTicked = true;
        }
    }

    public static void player() {
        players++;
        late += mobTicked ? 1 : 0;
    }

    static String report() {
        return players + " player ticks, " + late + " after a mob";
    }
}
