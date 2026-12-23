package io.github.lukas0923xcv.perfdash;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

/** Simulated players who walk around on one floor of 48x48 blocks, all in sight of each other. See {@link Bot}. */
final class PlayerTest extends AreaTest {
    private static final int JOINS_PER_TICK = 1;

    private final List<Bot> bots = new ArrayList<>();
    private final AtomicLong bytes = new AtomicLong();
    private int joined; // for the names, which are not used twice in a test
    private long bytesBefore;
    private long nanosBefore;
    private int ticks;
    private double megabytesPerSecond;

    PlayerTest(CommandSourceStack source, int targetTps, int max) {
        super(source, targetTps, max);
    }

    @Override
    String scenario() {
        return "players";
    }

    @Override
    String unit() {
        return "simulated players";
    }

    @Override
    String singular() {
        return "player";
    }

    @Override
    String description() {
        return "simulated players walking around together";
    }

    @Override
    int firstStep() {
        return 10;
    }

    @Override
    int floorHeight() {
        return 4;
    }

    @Override
    int perFloor() {
        return max;
    }

    @Override
    void buildFloor(int floor) {
        glassFloor(floor, 3);
    }

    /** Joining and the first chunks cost much more than being there. */
    @Override
    int settleTicks() {
        return 200;
    }

    @Override
    boolean quickSteps() {
        return false;
    }

    @Override
    int count() {
        return bots.size();
    }

    @Override
    boolean add(int goal) {
        needFloors(goal);
        for (int i = 0; i < JOINS_PER_TICK && bots.size() < goal; i++) {
            BlockPos corner = at(0, 0, 1, 0);
            Vec3 start = new Vec3(corner.getX() + 2 + random.nextDouble() * (SIZE - 4), corner.getY(), corner.getZ() + 2 + random.nextDouble() * (SIZE - 4));
            bots.add(new Bot(level, ++joined, start, site, bytes));
        }
        return true;
    }

    @Override
    void trim(int goal) {
        while (bots.size() > goal) bots.removeLast().leave();
    }

    @Override
    void beforeTick() {
        bots.forEach(Bot::tick);
        if (++ticks % MEASURE_TICKS == 0) {
            long now = System.nanoTime();
            megabytesPerSecond = (bytes.get() - bytesBefore) / 1e6 / ((now - nanosBefore) / 1e9);
            bytesBefore = bytes.get();
            nanosBefore = now;
        }
    }

    @Override
    String broken(int goal) {
        long connected = bots.stream().filter(Bot::isConnected).count();
        return connected == goal ? null : String.format(Locale.ROOT, "Only %d of %d simulated players are still connected.", connected, goal);
    }

    @Override
    void removeLoad() {
        trim(0);
        super.removeLoad();
    }

    @Override
    void reportResult(Sample held, Sample search) {
        super.reportResult(held, search);
        say(ChatFormatting.GREEN, "They were sent %.1f MB per second in total. A real network and real clients are not part of this test.", megabytesPerSecond);
    }
}
