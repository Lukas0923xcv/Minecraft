package io.github.lukas0923xcv.perfdash;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * /mobtest: finds how many mobs fit in a small cage before TPS falls to a target.
 *
 * Builds an 11x11 glass cage in the air above the player, adds mobs in steps, measures
 * each step and narrows the limit down between the last count that held the target
 * and the first that did not. Everything it created is removed when it ends.
 *
 * That search is only an upper bound. Above some density the mobs bunch up in the corners
 * sooner or later (seen after 40 s to 3 min) and stay there, which multiplies the tick time
 * at the same count. So the second part starts with the mobs already bunched up and looks
 * for the count that holds the target for HOLD_WINDOWS even then.
 *
 * Mobs in a cage push each other, so the cost grows with the square of the count, in bad
 * cases with its cube. A step therefore grows the count by at most the square root of the room
 * left and never more than MAX_GROWTH: even a cubic cost then stays within MAX_GROWTH times the
 * target. Steps far under or far over the target are cut short. The second part never is,
 * unless it fails, so its results stay comparable between versions.
 */
final class MobTest {
    private static final String TAG = "perfdash_mobtest";
    private static final int RADIUS = 5;       // inside of the cage: 11x11
    private static final int HEIGHT = 5;       // inside height
    private static final int MIN_CAGE_Y = 150; // above terrain and the Nether roof
    private static final int FIRST_STEP = 100;
    private static final int HIGHEST_MAX = 100000;
    private static final int SPAWNS_PER_TICK = 100;
    private static final int SETTLE_TICKS = 60;
    private static final int MEASURE_TICKS = 100;
    private static final int QUICK_SETTLE_TICKS = 20;  // while far under the target
    private static final int QUICK_MEASURE_TICKS = 40;
    private static final double QUICK_SHARE = 1.0 / 3; // of the target tick time
    private static final double MAX_GROWTH = 3;
    private static final int HOLD_WINDOWS = 18; // of MEASURE_TICKS each: 90 s at 20 TPS
    private static final int GUARD_TICKS = 10;
    private static final double GUARD_FACTOR = 3;

    private enum Phase { FILL, SETTLE, MEASURE, HOLD }

    private record Sample(int mobs, double mspt, double tps) {
    }

    private static volatile MobTest current; // running() is also called from the sampler thread
    private static long tickStart;

    static boolean running() {
        return current != null;
    }

    static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                registerCommand(dispatcher, registryAccess));
        ServerTickEvents.START_SERVER_TICK.register(server -> tickStart = System.nanoTime());
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (current != null) current.tick(System.nanoTime() - tickStart);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (current != null) current.end("Server is stopping.");
        });
        // Runs before the player is saved, so nobody logs back in at cage height. Not the
        // networking DISCONNECT event: that one can fire on a Netty thread.
        ServerPlayerEvents.LEAVE.register(player -> {
            if (current != null && player.getUUID().equals(current.playerId)) {
                current.end("Player left.");
            }
        });
        // Mobs saved by a crash in the middle of a test must not come back with the world.
        ServerEntityEvents.ALLOW_LOAD.register((entity, level, reason, fromDisk) ->
                current != null || !entity.entityTags().contains(TAG));
    }

    private static void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registries) {
        dispatcher.register(Commands.literal("mobtest")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(ctx -> start(ctx.getSource(), Settings.mobTestTps(), Settings.mobTestMaximum(), EntityTypes.ZOMBIFIED_PIGLIN))
                .then(Commands.literal("stop").executes(ctx -> {
                    if (current == null) {
                        ctx.getSource().sendFailure(Component.literal("No mob test is running."));
                        return 0;
                    }
                    current.end("Stopped.");
                    return 1;
                }))
                .then(Commands.argument("tps", IntegerArgumentType.integer(2, 19))
                        .executes(ctx -> start(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "tps"),
                                Settings.mobTestMaximum(), EntityTypes.ZOMBIFIED_PIGLIN))
                        // No range here: with the mob name as the other option, Minecraft would only say
                        // "Incorrect argument". start() names the allowed range.
                        .then(Commands.argument("max", IntegerArgumentType.integer())
                                .executes(ctx -> start(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "tps"),
                                        IntegerArgumentType.getInteger(ctx, "max"), EntityTypes.ZOMBIFIED_PIGLIN))
                                .then(Commands.argument("mob", ResourceArgument.resource(registries, Registries.ENTITY_TYPE))
                                        .executes(ctx -> start(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "tps"),
                                                IntegerArgumentType.getInteger(ctx, "max"),
                                                ResourceArgument.getSummonableEntityType(ctx, "mob").value()))))
                        .then(Commands.argument("mob", ResourceArgument.resource(registries, Registries.ENTITY_TYPE))
                                .executes(ctx -> start(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "tps"),
                                        Settings.mobTestMaximum(), ResourceArgument.getSummonableEntityType(ctx, "mob").value())))));
    }

    private static int start(CommandSourceStack source, int targetTps, int maxMobs, EntityType<?> type) {
        String problem = null;
        MinecraftServer server = source.getServer();
        List<ServerPlayer> online = server.getPlayerList().getPlayers();
        ServerPlayer player = source.getEntity() instanceof ServerPlayer p ? p : online.size() == 1 ? online.getFirst() : null;
        ServerLevel level = player != null ? player.level() : source.getLevel();
        BlockPos base = null;

        if (current != null) {
            problem = "A mob test is already running. Stop it with: mobtest stop";
        } else if (maxMobs < 10 || maxMobs > HIGHEST_MAX) {
            problem = "The maximum must be between 10 and " + HIGHEST_MAX + " mobs.";
        } else if (player == null && !online.isEmpty()) {
            problem = "Several players are online. Pick one: execute as <player> run mobtest";
        } else if (!server.tickRateManager().runsNormally() || server.tickRateManager().tickrate() != 20) {
            problem = "The tick rate was changed. Run first: tick unfreeze, tick rate 20";
        } else if (!(type.create(level, EntitySpawnReason.COMMAND) instanceof Mob)) {
            problem = "That entity is not a mob.";
        } else {
            base = findSite(level, player != null ? player.blockPosition() : BlockPos.containing(source.getPosition()));
            if (base == null) problem = "No free air for the cage above this spot. Move a few blocks and try again.";
        }
        if (problem != null) {
            source.sendFailure(Component.literal(problem));
            return 0;
        }
        current = new MobTest(server, level, player, base, type, targetTps, maxMobs);
        current.begin();
        return 1;
    }

    /** Lowest spot from MIN_CAGE_Y up where the whole cage fits in air. Returns the middle of the floor inside. */
    private static BlockPos findSite(ServerLevel level, BlockPos around) {
        for (int y = MIN_CAGE_Y; y + HEIGHT <= level.getMaxY(); y++) {
            BlockPos base = new BlockPos(around.getX(), y, around.getZ());
            boolean free = true;
            for (BlockPos pos : cageBox(base)) {
                if (!level.getBlockState(pos).isAir()) {
                    free = false;
                    break;
                }
            }
            if (free) return base;
        }
        return null;
    }

    private static Iterable<BlockPos> cageBox(BlockPos base) {
        return BlockPos.betweenClosed(base.offset(-RADIUS - 1, -1, -RADIUS - 1),
                base.offset(RADIUS + 1, HEIGHT, RADIUS + 1));
    }

    private final MinecraftServer server;
    private final ServerLevel level;
    private final UUID playerId;
    private final Vec3 returnPos;
    private final float returnYaw;
    private final float returnPitch;
    private final BlockPos base;
    private final EntityType<?> type;
    private final String mobName;
    private final int targetTps;
    private final double targetMspt;
    private final int maxMobs;
    private final RandomSource random = RandomSource.create();
    private final List<Mob> mobs = new ArrayList<>();
    private final long[] recent = new long[GUARD_TICKS];

    private Phase phase = Phase.SETTLE;
    private int goal;       // mobs wanted in this step; 0 = the idle measurement
    private int phaseTicks;
    private long measuredNanos;
    private long measureStart;
    private Sample good;    // most mobs that held the target
    private Sample bad;     // fewest mobs that did not
    private Sample spreadGood; // result of the search, before the mobs bunch up
    private boolean holding;
    private int windows;    // measured in this hold
    private int slowWindows; // below the target in a row
    private Sample slowest; // slowest window of this hold

    private MobTest(MinecraftServer server, ServerLevel level, ServerPlayer player, BlockPos base,
                    EntityType<?> type, int targetTps, int maxMobs) {
        this.server = server;
        this.level = level;
        this.playerId = player == null ? null : player.getUUID();
        this.returnPos = player == null ? null : player.position();
        this.returnYaw = player == null ? 0 : player.getYRot();
        this.returnPitch = player == null ? 0 : player.getXRot();
        this.base = base;
        this.type = type;
        this.mobName = type.getDescription().getString();
        this.targetTps = targetTps;
        this.targetMspt = 1000.0 / targetTps;
        this.maxMobs = maxMobs;
    }

    private void begin() {
        for (BlockPos pos : cageBox(base)) {
            boolean wall = Math.abs(pos.getX() - base.getX()) > RADIUS || Math.abs(pos.getZ() - base.getZ()) > RADIUS
                    || pos.getY() < base.getY() || pos.getY() == base.getY() + HEIGHT;
            if (wall) level.setBlock(pos, Blocks.GLASS.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        ServerPlayer player = player();
        if (player != null) {
            player.teleportTo(level, base.getX() + 0.5, base.getY(), base.getZ() + 0.5, Set.of(),
                    returnYaw, returnPitch, true);
        }
        say(ChatFormatting.GOLD, "Mob test started: %s until TPS drops below %d, at most %d mobs. Usually takes 2 to 5 minutes. Stop: mobtest stop",
                mobName, targetTps, maxMobs);
    }

    private void tick(long nanos) {
        phaseTicks++;
        if (phaseTicks > GUARD_TICKS && !level.isPositionEntityTicking(base)) {
            end("The cage is no longer loaded. Stay in it during the test.");
            return;
        }
        if (phase == Phase.FILL) {
            fill();
            return;
        }

        recent[phaseTicks % GUARD_TICKS] = nanos;
        double median = Double.MAX_VALUE;
        if (phaseTicks > GUARD_TICKS && goal > 0) {
            long[] sorted = recent.clone();
            Arrays.sort(sorted);
            median = sorted[GUARD_TICKS / 2] / 1e6;
            if (median > GUARD_FACTOR * targetMspt) {
                Sample sample = new Sample(goal, median, 1000 / median);
                if (holding) holdFailed(sample);
                else evaluate(sample);
                return;
            }
        }

        if (phase == Phase.SETTLE) {
            boolean quick = !holding && phaseTicks >= QUICK_SETTLE_TICKS && median < QUICK_SHARE * targetMspt;
            if (quick || phaseTicks >= SETTLE_TICKS) {
                enter(holding ? Phase.HOLD : Phase.MEASURE);
                startWindow();
            }
            return;
        }
        measuredNanos += nanos;
        boolean early = phase == Phase.MEASURE && phaseTicks == QUICK_MEASURE_TICKS;
        if (!early && phaseTicks % MEASURE_TICKS != 0) return;
        int ticks = early ? QUICK_MEASURE_TICKS : MEASURE_TICKS;
        double mspt = measuredNanos / 1e6 / ticks;
        double wallTps = ticks / ((System.nanoTime() - measureStart) / 1e9);
        // After a slow step the server catches up with faster ticks, so wall time alone can read too high.
        Sample sample = new Sample(goal, mspt, Math.min(20, Math.min(wallTps, 1000 / mspt)));
        if (early && (mspt >= QUICK_SHARE * targetMspt || sample.tps < targetTps)) return;
        if (phase == Phase.MEASURE) {
            evaluate(sample);
        } else {
            startWindow();
            hold(sample);
        }
    }

    private void startWindow() {
        measuredNanos = 0;
        measureStart = System.nanoTime();
    }

    private void enter(Phase next) {
        phase = next;
        phaseTicks = 0;
        Arrays.fill(recent, 0);
    }

    private void fill() {
        mobs.removeIf(Entity::isRemoved);
        // A bunch only stays together if it is dense from the first tick: added bit by bit, the mobs push apart.
        int batch = holding ? goal : SPAWNS_PER_TICK;
        for (int i = 0; i < batch && mobs.size() < goal; i++) {
            if (!spawn()) {
                end("The server refused to spawn " + mobName + ".");
                return;
            }
        }
        while (mobs.size() > goal) mobs.removeLast().discard();
        if (mobs.size() == goal) enter(Phase.SETTLE);
    }

    private boolean spawn() {
        if (!(type.create(level, EntitySpawnReason.COMMAND) instanceof Mob mob)) return false;
        double reach = Math.max(0, RADIUS + 0.5 - mob.getBbWidth() / 2 - 0.05);
        mob.snapTo(base.getX() + 0.5 + offset(reach), base.getY(), base.getZ() + 0.5 + offset(reach),
                random.nextFloat() * 360, 0);
        mob.addTag(TAG);
        mob.setPermanentlyInvulnerable(true); // no deaths from entity cramming
        mob.setPersistenceRequired();
        // Outside the Nether these turn into zombified mobs after 15 seconds, in the middle of the test.
        if (mob instanceof AbstractPiglin piglin) piglin.setImmuneToZombification(true);
        if (mob instanceof Hoglin hoglin) hoglin.setImmuneToZombification(true);
        if (!level.addFreshEntity(mob)) return false;
        mobs.add(mob);
        return true;
    }

    /** Anywhere in the cage while searching, within 0.6 blocks of a corner for the hold check. */
    private double offset(double reach) {
        if (!holding) return (random.nextDouble() * 2 - 1) * reach;
        double fromWall = Math.max(0, reach - random.nextDouble() * 0.6);
        return random.nextBoolean() ? fromWall : -fromWall;
    }

    /** Search: up in steps until one misses the target, then halve the gap. */
    private void evaluate(Sample sample) {
        if (mobsMissing()) return;
        say(ChatFormatting.GRAY, "%d mobs: %.1f TPS, %.1f ms per tick", sample.mobs, sample.tps, sample.mspt);

        if (goal == 0) {
            if (sample.tps < targetTps) {
                end("The server is already below the target without test mobs.");
                return;
            }
            good = sample;
            goal = Math.min(FIRST_STEP, maxMobs);
        } else {
            if (sample.tps >= targetTps) good = sample;
            else bad = sample;

            if (bad == null && goal < maxMobs) {
                double factor = Math.clamp(Math.sqrt(targetMspt / sample.mspt), 1.1, MAX_GROWTH);
                goal = Math.min(maxMobs, (int) Math.ceil(goal * factor / 10) * 10);
            } else if (bad == null || bad.mobs - good.mobs <= Math.max(10, bad.mobs / 10)) {
                if (good.mobs == 0) {
                    end("Not even " + bad.mobs + " mobs hold the target.");
                    return;
                }
                spreadGood = good;
                good = null;
                startHold(spreadGood.mobs);
                return;
            } else {
                goal = (good.mobs + bad.mobs) / 2;
            }
        }
        // Mobs that already bunched up stay that way, so a smaller count starts with new ones.
        if (goal < mobs.size()) removeMobs();
        enter(Phase.FILL);
    }

    private void startHold(int count) {
        holding = true;
        windows = 0;
        slowWindows = 0;
        slowest = null;
        goal = count;
        say(ChatFormatting.GRAY, "Checking if %d mobs bunched up in the corners hold %d TPS for %d seconds...", count, targetTps,
                HOLD_WINDOWS * MEASURE_TICKS / 20);
        removeMobs();
        enter(Phase.FILL);
    }

    private void hold(Sample window) {
        if (mobsMissing()) return;
        if (slowest == null || window.mspt > slowest.mspt) slowest = window;
        // One slow window can be a world save or a GC pause, so only two in a row count.
        slowWindows = window.tps < targetTps ? slowWindows + 1 : 0;
        if (slowWindows >= 2) {
            holdFailed(window);
        } else if (++windows >= HOLD_WINDOWS && slowWindows == 0) {
            good = slowest;
            say(ChatFormatting.GRAY, "%d mobs held. Slowest 5 seconds: %.1f TPS, %.1f ms per tick", good.mobs, good.tps, good.mspt);
            nextHold(good.mobs);
        }
    }

    private void holdFailed(Sample sample) {
        bad = sample;
        say(ChatFormatting.GRAY, "%d mobs did not hold: down to %.1f TPS, %.1f ms per tick", sample.mobs, sample.tps, sample.mspt);
        // The cost grows roughly with the square of the count, and a bunch gets slower while it settles.
        nextHold((int) (goal * Math.clamp(0.93 * Math.sqrt(targetMspt / sample.mspt), 0.6, 0.93)));
    }

    /** Once one count held, halves the gap to the lowest that did not until it is within 10%. */
    private void nextHold(int lower) {
        if (good == null) {
            if (lower < 1) end("No mob count held the target.");
            else startHold(lower);
        } else if (good.mobs == spreadGood.mobs || bad.mobs - good.mobs <= Math.max(10, bad.mobs / 10)) {
            finish();
        } else {
            startHold((good.mobs + bad.mobs) / 2);
        }
    }

    private boolean mobsMissing() {
        long alive = mobs.stream().filter(m -> !m.isRemoved()).count();
        if (alive >= goal * 0.95) return false;
        end(String.format(Locale.ROOT, "Only %d of %d mobs are left (is the difficulty peaceful?).", alive, goal));
        return true;
    }

    private void removeMobs() {
        mobs.forEach(Entity::discard);
        mobs.clear();
    }

    private void finish() {
        cleanUp();
        say(ChatFormatting.GREEN, "Result: %d %s hold %d TPS, even bunched up in the corners (slowest 5 seconds: %.1f TPS, %.1f ms per tick).",
                good.mobs, mobName, targetTps, good.tps, good.mspt);
        if (good.mobs >= maxMobs) {
            say(ChatFormatting.GREEN, "That is the maximum of this test, so more may fit. Higher maximum: mobtest <tps> <maximum>");
        } else if (good.mobs < spreadGood.mobs) {
            say(ChatFormatting.GREEN, "Spread out, %d also held it for 5 seconds, but that many can bunch up later.", spreadGood.mobs);
        }
    }

    private void end(String reason) {
        cleanUp();
        say(ChatFormatting.RED, "Mob test ended early: %s", reason);
        if (good != null && good.mobs > 0) {
            say(ChatFormatting.RED, "Highest count above %d TPS so far: %d%s.", targetTps, good.mobs,
                    holding ? "" : ", spread out and only measured for a few seconds");
        }
    }

    private void cleanUp() {
        current = null;
        removeMobs();
        // A mob that turned into another one is no longer in the list, but it keeps the tag.
        List<Entity> converted = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity.entityTags().contains(TAG)) converted.add(entity);
        }
        converted.forEach(Entity::discard);
        ServerPlayer player = player();
        if (player != null && player.level() == level && player.position().closerThan(Vec3.atCenterOf(base), 2 * RADIUS)) {
            player.teleportTo(level, returnPos.x, returnPos.y, returnPos.z, Set.of(), returnYaw, returnPitch, true);
        }
        for (BlockPos pos : cageBox(base)) {
            if (level.getBlockState(pos).is(Blocks.GLASS)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    private ServerPlayer player() {
        return playerId == null ? null : server.getPlayerList().getPlayer(playerId);
    }

    /** To the server console and to the player in the cage. */
    private void say(ChatFormatting color, String format, Object... args) {
        String text = String.format(Locale.ROOT, format, args);
        PerfDash.LOGGER.info("[mobtest] {}", text);
        ServerPlayer player = player();
        if (player != null) {
            player.sendSystemMessage(Component.literal("[mobtest] " + text).withStyle(color));
        }
    }
}
