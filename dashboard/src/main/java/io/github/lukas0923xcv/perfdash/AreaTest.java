package io.github.lukas0923xcv.perfdash;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

/**
 * A load test that builds its load in the air, in floors of 3x3 chunks lined up with the chunk grid.
 *
 * It loads its own chunks, as many as tick around one player with the server's simulation distance,
 * so a run without a player ticks the same area. The ticket is not saved, so nothing stays loaded
 * after a crash.
 */
abstract class AreaTest extends LoadTest {
    static final String TAG = "perfdash_loadtest";
    static final Block BED = Blocks.BED.white();
    static final int SIZE = 48;
    static final int ROOM = 11;
    static final int ROOM_CORNER = 18;
    private static final TicketType TICKET = new TicketType(TicketType.NO_TIMEOUT,
            TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION | TicketType.FLAG_KEEP_DIMENSION_ACTIVE);

    private final ChunkPos chunk;
    private final int ticketRadius;
    private CompletableFuture<?> loading;
    private boolean ticket;
    TestSite site; // set by findSite, before the test starts
    private int floors;

    AreaTest(CommandSourceStack source, int targetTps, int max) {
        super(source.getServer(), source.getLevel(), source.getEntity() instanceof ServerPlayer p ? p : null, targetTps, max);
        this.ticketRadius = server.getPlayerList().getSimulationDistance() + 2; // entities don't tick in the outer two
        this.chunk = ChunkPos.containing(BlockPos.containing(source.getPosition()));
    }

    // ---- what a scenario has to provide

    /** Blocks from one floor to the next. */
    abstract int floorHeight();

    /** How much of the count fits on one floor. */
    abstract int perFloor();

    /** Floor and walls, before anything is put on them. */
    abstract void buildFloor(int y);

    /** What exactly is tested, for the start message. */
    abstract String description();

    String usualMinutes() {
        return "3 to 6";
    }

    // ---- where

    /** Lowest free spot from MIN_Y up, or null. */
    TestSite findSite() {
        int height = Math.ceilDiv(max, perFloor()) * floorHeight() + 1;
        for (int y = MIN_Y; y + height - 1 <= level.getMaxY(); y++) {
            BlockPos min = new BlockPos(chunk.getMinBlockX() - 16, y, chunk.getMinBlockZ() - 16);
            TestSite found = new TestSite(level, min, min.offset(SIZE - 1, height - 1, SIZE - 1));
            AABB box = AABB.encapsulatingFullBlocks(found.min(), found.max()).inflate(2);
            if (found.isFree() && level.players().stream().noneMatch(p -> p.getBoundingBox().intersects(box))) return found;
        }
        return null;
    }

    @Override
    boolean ready() {
        if (loading == null) {
            loading = level.getChunkSource().addTicketAndLoadWithRadius(TICKET, chunk, ticketRadius);
            ticket = true;
        }
        if (!loading.isDone()) return false;
        for (int x : new int[]{0, SIZE - 1}) {
            for (int z : new int[]{0, SIZE - 1}) {
                if (!level.isPositionEntityTicking(site.min().offset(x, 0, z))) return false;
            }
        }
        return true;
    }

    @Override
    BlockPos center() {
        return site.min().offset(SIZE / 2, 0, SIZE / 2);
    }

    /** Lowest y of a floor. */
    final int floorY(int floor) {
        return site.min().getY() + floor * floorHeight();
    }

    /** Position on the floor that holds unit number index, counted from the corner. */
    final BlockPos at(int floor, int x, int y, int z) {
        return new BlockPos(site.min().getX() + x, floorY(floor) + y, site.min().getZ() + z);
    }

    /** Builds floors until there are enough of them for this count. */
    final void needFloors(int count) {
        while (floors * perFloor() < count) buildFloor(floors++);
    }

    /** A glass floor, with glass walls of this height around it. */
    final void glassFloor(int floor, int wallHeight) {
        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                boolean edge = x == 0 || z == 0 || x == SIZE - 1 || z == SIZE - 1;
                for (int y = 0; y <= (edge ? wallHeight : 0); y++) {
                    site.place(at(floor, x, y, z), Blocks.GLASS.defaultBlockState());
                }
            }
        }
    }

    /** A closed glass room in the middle, 11x11 inside and this high. */
    final void room(int floor, int height) {
        for (int x = -1; x <= ROOM; x++) {
            for (int z = -1; z <= ROOM; z++) {
                boolean wall = x == -1 || z == -1 || x == ROOM || z == ROOM;
                for (int y = 0; y <= height + 1; y++) {
                    if (wall || y == 0 || y == height + 1) site.place(at(floor, ROOM_CORNER + x, y, ROOM_CORNER + z), Blocks.GLASS.defaultBlockState());
                }
            }
        }
    }

    /** Somewhere in that room, on its floor. The margin is the distance from the walls. */
    final Vec3 inRoom(int floor, double height, double margin) {
        BlockPos corner = at(floor, ROOM_CORNER, 0, ROOM_CORNER);
        double reach = ROOM - 2 * margin;
        return new Vec3(corner.getX() + margin + random.nextDouble() * reach, corner.getY() + height, corner.getZ() + margin + random.nextDouble() * reach);
    }

    // ---- the parts of LoadTest that are the same for all of them

    @Override
    String title() {
        return singular() + " test";
    }

    @Override
    String command() {
        return "loadtest";
    }

    @Override
    void build() {
        site.remember();
    }

    @Override
    String startMessage() {
        String title = title();
        return String.format(Locale.ROOT, "%s started at y=%d: %s. Adds more until TPS drops below %d, at most %d. Usually takes %s minutes. Stop: loadtest stop",
                Character.toUpperCase(title.charAt(0)) + title.substring(1), site.min().getY(), description(), targetTps, max, usualMinutes());
    }

    /** Things the load makes by itself (iron golems, drops) belong to the test; mobs of the world stay out. */
    @Override
    boolean entityAdded(Entity entity, EntitySpawnReason reason) {
        if (!site.contains(entity.blockPosition())) return true;
        if (entity instanceof Mob) {
            if (reason == EntitySpawnReason.NATURAL) return false;
            entity.addTag(TAG);
        } else if (entity instanceof ExperienceOrb || entity instanceof ItemEntity item && item.getOwner() == null) {
            entity.addTag(TAG);
        }
        return true;
    }

    @Override
    void removeLoad() {
        discardTagged(TAG);
        floors = 0;
        site.clear();
    }

    @Override
    void removeAll() {
        if (ticket) level.getChunkSource().removeTicketWithRadius(TICKET, chunk, ticketRadius);
        ticket = false;
    }

    /** Someone who really plays close enough to be sent what happens here. */
    @Override
    boolean withPlayer() {
        BlockPos center = center();
        return level.players().stream().anyMatch(p -> !Bot.isBot(p) && Math.abs(p.getX() - center.getX()) < 128 && Math.abs(p.getZ() - center.getZ()) < 128);
    }

    @Override
    void reportResult(Sample held, Sample search) {
        String pack = PerfDash.packVersion();
        say(ChatFormatting.GREEN, "Result: %d %s hold %d TPS for %d seconds (slowest 5 seconds: %.1f TPS, %.1f ms per tick). %s%d cores, %s player nearby.",
                held.count(), unit(), targetTps, HOLD_WINDOWS * MEASURE_TICKS / 20, held.tps(), held.mspt(),
                pack.isEmpty() ? "" : "Pack " + pack + ", ", TestResults.cores(), withPlayer() ? "with a" : "without a");
        if (held.count() >= max) {
            say(ChatFormatting.GREEN, "That is the maximum of this test, so more may fit. Higher maximum: loadtest %s <tps> <maximum>", scenario());
        }
    }
}
