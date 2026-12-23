package io.github.lukas0923xcv.perfdash;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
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
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * /mobtest: finds how many mobs fit in a small cage before TPS falls to a target.
 *
 * Builds an 11x11 glass cage in the air above the player, puts the player in and fills it with
 * mobs. {@link LoadTest} does the search. Everything it created is removed when it ends.
 *
 * Above some density the mobs bunch up in the corners sooner or later (seen after 40 s to 3 min)
 * and stay there, which multiplies the tick time at the same count. So the long hold starts with
 * the mobs already bunched up.
 */
final class MobTest extends LoadTest {
    static final String TAG = "perfdash_mobtest";
    private static final int RADIUS = 5;       // inside of the cage: 11x11
    private static final int HEIGHT = 5;       // inside height
    private static final int HIGHEST_MAX = 100000;
    private static final int SPAWNS_PER_TICK = 100;

    static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                registerCommand(dispatcher, registryAccess));
    }

    private static void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registries) {
        dispatcher.register(Commands.literal("mobtest")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(ctx -> start(ctx.getSource(), Settings.mobTestTps(), Settings.mobTestMaximum(), EntityTypes.ZOMBIFIED_PIGLIN))
                .then(Commands.literal("stop").executes(ctx -> {
                    if (!(current() instanceof MobTest test)) {
                        ctx.getSource().sendFailure(Component.literal("No mob test is running."));
                        return 0;
                    }
                    test.end("Stopped.");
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
        MinecraftServer server = source.getServer();
        List<ServerPlayer> online = server.getPlayerList().getPlayers();
        ServerPlayer player = source.getEntity() instanceof ServerPlayer p ? p : online.size() == 1 ? online.getFirst() : null;
        ServerLevel level = player != null ? player.level() : source.getLevel();
        BlockPos base = null;

        String problem = startProblem(server);
        if (problem != null) {
            // nothing else to check
        } else if (maxMobs < 10 || maxMobs > HIGHEST_MAX) {
            problem = "The maximum must be between 10 and " + HIGHEST_MAX + " mobs.";
        } else if (player == null && !online.isEmpty()) {
            problem = "Several players are online. Pick one: execute as <player> run mobtest";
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
        return start(source, new MobTest(server, level, player, base, type, targetTps, maxMobs));
    }

    /** Lowest spot from MIN_Y up where the whole cage fits in air. Returns the middle of the floor inside. */
    private static BlockPos findSite(ServerLevel level, BlockPos around) {
        for (int y = MIN_Y; y + HEIGHT <= level.getMaxY(); y++) {
            BlockPos base = new BlockPos(around.getX(), y, around.getZ());
            if (site(level, base).isFree()) return base;
        }
        return null;
    }

    private static TestSite site(ServerLevel level, BlockPos base) {
        return new TestSite(level, base.offset(-RADIUS - 1, -1, -RADIUS - 1), base.offset(RADIUS + 1, HEIGHT, RADIUS + 1));
    }

    private final Vec3 returnPos;
    private final float returnYaw;
    private final float returnPitch;
    private final BlockPos base;
    private final TestSite site;
    private final EntityType<?> type;
    private final String mobName;
    private final List<Mob> mobs = new ArrayList<>();

    private MobTest(MinecraftServer server, ServerLevel level, ServerPlayer player, BlockPos base,
                    EntityType<?> type, int targetTps, int maxMobs) {
        super(server, level, player, targetTps, maxMobs);
        this.returnPos = player == null ? null : player.position();
        this.returnYaw = player == null ? 0 : player.getYRot();
        this.returnPitch = player == null ? 0 : player.getXRot();
        this.base = base;
        this.site = site(level, base);
        this.type = type;
        this.mobName = type.getDescription().getString();
    }

    @Override
    String title() {
        return "mob test";
    }

    @Override
    String command() {
        return "mobtest";
    }

    @Override
    String scenario() {
        return "mobs " + EntityType.getKey(type);
    }

    @Override
    String unit() {
        return "mobs";
    }

    @Override
    String singular() {
        return "mob";
    }

    @Override
    BlockPos center() {
        return base;
    }

    @Override
    void build() {
        site.remember();
        for (BlockPos pos : site.blocks()) {
            boolean wall = Math.abs(pos.getX() - base.getX()) > RADIUS || Math.abs(pos.getZ() - base.getZ()) > RADIUS
                    || pos.getY() < base.getY() || pos.getY() == base.getY() + HEIGHT;
            if (wall) level.setBlock(pos, Blocks.GLASS.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        ServerPlayer player = player();
        if (player != null) {
            player.teleportTo(level, base.getX() + 0.5, base.getY(), base.getZ() + 0.5, Set.of(),
                    returnYaw, returnPitch, true);
        }
    }

    @Override
    String startMessage() {
        return String.format(Locale.ROOT, "Mob test started: %s until TPS drops below %d, at most %d mobs. Usually takes 2 to 5 minutes. Stop: mobtest stop",
                mobName, targetTps, max);
    }

    @Override
    String unloadedMessage() {
        return "The cage is no longer loaded. Stay in it during the test.";
    }

    @Override
    String refusedMessage() {
        return "The server refused to spawn " + mobName + ".";
    }

    @Override
    String holdMessage(int count) {
        return String.format(Locale.ROOT, "Checking if %d mobs bunched up in the corners hold %d TPS for %d seconds...", count, targetTps,
                HOLD_WINDOWS * MEASURE_TICKS / 20);
    }

    @Override
    String searchNote() {
        return ", spread out and only measured for a few seconds";
    }

    @Override
    int count() {
        return mobs.size();
    }

    @Override
    boolean add(int goal) {
        mobs.removeIf(Entity::isRemoved);
        // A bunch only stays together if it is dense from the first tick: added bit by bit, the mobs push apart.
        int batch = holding() ? goal : SPAWNS_PER_TICK;
        for (int i = 0; i < batch && mobs.size() < goal; i++) {
            if (!spawn()) return false;
        }
        return true;
    }

    @Override
    void trim(int goal) {
        while (mobs.size() > goal) mobs.removeLast().discard();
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
        if (!holding()) return (random.nextDouble() * 2 - 1) * reach;
        double fromWall = Math.max(0, reach - random.nextDouble() * 0.6);
        return random.nextBoolean() ? fromWall : -fromWall;
    }

    @Override
    String broken(int goal) {
        long alive = mobs.stream().filter(m -> !m.isRemoved()).count();
        if (alive >= goal * 0.95) return null;
        return String.format(Locale.ROOT, "Only %d of %d mobs are left (is the difficulty peaceful?).", alive, goal);
    }

    @Override
    void removeLoad() {
        mobs.forEach(Entity::discard);
        mobs.clear();
    }

    @Override
    void reportResult(Sample held, Sample search) {
        say(ChatFormatting.GREEN, "Result: %d %s hold %d TPS, even bunched up in the corners (slowest 5 seconds: %.1f TPS, %.1f ms per tick).",
                held.count(), mobName, targetTps, held.tps(), held.mspt());
        if (held.count() >= max) {
            say(ChatFormatting.GREEN, "That is the maximum of this test, so more may fit. Higher maximum: mobtest <tps> <maximum>");
        } else if (held.count() < search.count()) {
            say(ChatFormatting.GREEN, "Spread out, %d also held it for 5 seconds, but that many can bunch up later.", search.count());
        }
    }

    @Override
    void removeAll() {
        discardTagged(TAG);
        ServerPlayer player = player();
        if (player != null && player.level() == level && player.position().closerThan(Vec3.atCenterOf(base), 2 * RADIUS)) {
            player.teleportTo(level, returnPos.x, returnPos.y, returnPos.z, Set.of(), returnYaw, returnPitch, true);
        }
        site.clear();
    }
}
