package io.github.lukas0923xcv.parityprobe;

import com.mojang.authlib.GameProfile;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.util.ReferenceCountUtil;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

/** Fixes everything random at the start of a run and writes down what happens in every tick. */
public final class Probe {
    private static final long START_TIME = 100_000; // anger and mob memories store the game time
    private static final Path DIR = Path.of("probe");

    private static volatile Thread serverThread;
    private static SplittableRandom seeds = new SplittableRandom(0);
    private static final List<Entity> SORTED = new ArrayList<>();

    private static final List<Planned> PLANNED = new ArrayList<>();

    private record Planned(int tick, CommandSourceStack source, String command) {
    }

    private static String name;
    private static long seed;
    private static int ticks;
    private static int every;
    private static int tick;
    private static boolean running;
    private static BoundingBox box;
    private static PrintWriter trace;
    private static PrintWriter blocks;
    private static PrintWriter mobs;
    private static PrintWriter chunks;
    private static String lastChunks;
    private static int blockCount;
    private static long blockHash;
    private static Connection playerConnection;
    private static long chunkState;
    private static int steadyTicks;

    private Probe() {
    }

    static boolean onServerThread() {
        return Thread.currentThread() == serverThread;
    }

    public static boolean fixedSeeds() {
        return onServerThread();
    }

    public static long nextSeed() {
        return seeds.nextLong();
    }

    /** Called before the build commands of a scenario, so that the entities they summon get the same seeds and ids. */
    static void begin(MinecraftServer server, long newSeed) {
        seed = newSeed;
        steadyTicks = 0;
        PLANNED.clear();
        reseed(server, 0);
    }

    static void run(MinecraftServer server, String newName, int newTicks, int newEvery, BoundingBox newBox) {
        name = newName;
        ticks = newTicks;
        every = newEvery;
        box = newBox;
        tick = 0;
        blockCount = 0;
        blockHash = 0;
        lastChunks = "";
        try {
            Files.createDirectories(DIR);
            trace = new PrintWriter(Files.newBufferedWriter(DIR.resolve(name + ".trace"), StandardCharsets.UTF_8));
            mobs = new PrintWriter(Files.newBufferedWriter(DIR.resolve(name + ".entities"), StandardCharsets.UTF_8));
            chunks = new PrintWriter(Files.newBufferedWriter(DIR.resolve(name + ".chunks"), StandardCharsets.UTF_8));
            blocks = new PrintWriter(Files.newBufferedWriter(DIR.resolve(name + ".blocks"), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        running = true;
        server.tickRateManager().requestGameToSprint(newTicks);
    }

    static void at(int when, CommandSourceStack source, String command) {
        PLANNED.add(new Planned(when, source, command));
    }

    private static void reseed(MinecraftServer server, int phase) {
        seeds = new SplittableRandom(seed * 31 + phase);
        try {
            Field counter = ServerLevel.class.getDeclaredField("ENTITY_COUNTER");
            counter.setAccessible(true);
            if (phase == 0) {
                ((AtomicInteger) counter.get(null)).set(1_000_000);
            }
            Field randValue = Level.class.getDeclaredField("randValue");
            randValue.setAccessible(true);
            for (ServerLevel level : server.getAllLevels()) {
                level.getRandom().setSeed(seeds.nextLong());
                randValue.setInt(level, seeds.nextInt());
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        server.getRandomSequences().clear();
        server.getRandomSequences().setSeedDefaults((int) seed, true, true);
        ((ServerLevelData) server.overworld().getLevelData()).setGameTime(START_TIME);
    }

    public static void beforeTick(MinecraftServer server) {
        serverThread = Thread.currentThread();
        keepPlayerConnected();
        if (!running) {
            watchChunks(server);
        }
        // The commands of a scenario may arrive in one tick or in several, so start again from fixed seeds here
        if (running && tick == 0 && server.tickRateManager().runsNormally()) {
            reseed(server, 1);
        }
        if (running && server.tickRateManager().runsNormally()) {
            for (Planned planned : PLANNED) {
                if (planned.tick == tick) {
                    server.getCommands().performPrefixedCommand(planned.source, planned.command);
                }
            }
        }
    }

    public static void afterTick(MinecraftServer server) {
        if (!running || !server.tickRateManager().runsNormally()) {
            return;
        }
        tick++;
        if (tick % every == 0 || tick == ticks) {
            record(server);
        }
        if (tick == ticks) {
            running = false;
            trace.close();
            blocks.close();
            mobs.close();
            chunks.close();
            dump(server, DIR.resolve(name + ".state"));
        }
    }

    public static void blockSet(Level level, BlockPos pos, BlockState state) {
        if (!running || tick == 0 && !level.tickRateManager().runsNormally() || !(level instanceof ServerLevel)) {
            return;
        }
        // Lava still flows somewhere in the freshly generated Nether; only the part that belongs to the scenario counts
        if (level.dimension() == Level.NETHER && !new BoundingBox(box.minX() / 8 - 16, 0, box.minZ() / 8 - 16, box.maxX() / 8 + 16, 127,
            box.maxZ() / 8 + 16).isInside(pos)) {
            return;
        }
        String line = tick + " " + dimension(level) + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + text(state);
        synchronized (Probe.class) { // Async calls this from its worker threads
            blockCount++;
            blockHash = blockHash * 1099511628211L ^ line.hashCode();
            blocks.println(line);
        }
    }

    private static String text(BlockState state) {
        return state.toString().replace("Block{minecraft:", "").replace("}", "");
    }

    private static String dimension(Level level) {
        return level.dimension() == Level.OVERWORLD ? "" : level.dimension().identifier().getPath() + " ";
    }

    private static List<Entity> entities(MinecraftServer server) {
        SORTED.clear();
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (!(entity instanceof ServerPlayer)) {
                    SORTED.add(entity);
                }
            }
        }
        SORTED.sort(Comparator.comparingInt(Entity::getId));
        return SORTED;
    }

    static void clear(MinecraftServer server) {
        List.copyOf(entities(server)).forEach(Entity::discard);
    }

    private static CompoundTag nbt(Entity entity) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        entity.saveWithoutId(output);
        CompoundTag tag = output.buildResult();
        // Async keeps the attributes in another kind of map, so they are saved in another order. The order has no meaning.
        tag.getList("attributes").ifPresent(list -> list.sort(Comparator.comparing(Tag::toString)));
        return tag;
    }

    private static List<BlockEntity> blockEntities(ServerLevel level) {
        List<BlockEntity> found = new ArrayList<>();
        for (int x = SectionPos.blockToSectionCoord(box.minX()); x <= SectionPos.blockToSectionCoord(box.maxX()); x++) {
            for (int z = SectionPos.blockToSectionCoord(box.minZ()); z <= SectionPos.blockToSectionCoord(box.maxZ()); z++) {
                LevelChunk chunk = level.getChunk(x, z);
                found.addAll(chunk.getBlockEntities().values());
            }
        }
        found.sort(Comparator.comparing(BlockEntity::getBlockPos));
        return found;
    }

    private static void record(MinecraftServer server) {
        String nowChunks = chunks(server.overworld());
        if (!nowChunks.equals(lastChunks)) {
            chunks.println(tick + " " + nowChunks);
            lastChunks = nowChunks;
        }
        long blockEntityHash = 7;
        for (BlockEntity blockEntity : blockEntities(server.overworld())) {
            blockEntityHash = blockEntityHash * 1099511628211L ^ blockEntity.saveWithFullMetadata(server.registryAccess()).hashCode();
        }
        long entityHash = 7;
        List<Entity> entities = entities(server);
        for (Entity entity : entities) {
            Vec3 pos = entity.position();
            Vec3 motion = entity.getDeltaMovement();
            long hash = 7;
            for (double d : new double[] {pos.x, pos.y, pos.z, motion.x, motion.y, motion.z, entity.getYRot(), entity.getXRot(),
                entity instanceof LivingEntity living ? living.getHealth() : 0}) {
                hash = hash * 1099511628211L ^ Double.doubleToRawLongBits(d);
            }
            hash = hash * 31 + nbt(entity).hashCode();
            entityHash = entityHash * 1099511628211L ^ hash;
            mobs.printf("%d %d %s %016x%n", tick, entity.getId(), BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath(), hash);
        }
        trace.printf("%d blocks %d %016x blockentities %016x entities %d %016x%n", tick, blockCount, blockHash, blockEntityHash,
            entities.size(), entityHash);
    }

    /** The whole result as text: one line per block, block entity and entity. */
    private static void dump(MinecraftServer server, Path file) {
        ServerLevel level = server.overworld();
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(file, StandardCharsets.UTF_8))) {
            for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                BlockState state = level.getBlockState(pos);
                if (!state.isAir()) {
                    out.println("B " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + text(state));
                }
            }
            for (BlockEntity blockEntity : blockEntities(level)) {
                BlockPos pos = blockEntity.getBlockPos();
                out.println("T " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " "
                    + blockEntity.saveWithFullMetadata(server.registryAccess()));
            }
            for (Entity entity : entities(server)) {
                Vec3 pos = entity.position();
                out.println("E " + entity.getId() + " " + BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath() + " "
                    + entity.level().dimension().identifier().getPath() + " " + pos.x + " " + pos.y + " " + pos.z + " " + nbt(entity));
            }
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                out.println("P " + player.totalExperience + " " + player.getHealth() + " " + nbt(player));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** A survival player without a client: it stands still, but spawning, despawning, anger, trades and XP treat it as any other. */
    static ServerPlayer join(MinecraftServer server, ServerLevel level, Vec3 pos, boolean spectator) {
        leave(server); // it joins twice: once so that the chunks load, and again in tick 0
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(new UUID(1, 2), "probe"), false);
        ServerPlayer player = new ServerPlayer(server, level, cookie.gameProfile(), cookie.clientInformation());
        player.snapTo(pos.x, pos.y, pos.z, 0, 0);
        playerConnection = new Connection(PacketFlow.SERVERBOUND);
        ChannelHandler sink = new ChannelOutboundHandlerAdapter() {
            @Override
            public void write(ChannelHandlerContext context, Object message, ChannelPromise promise) {
                ReferenceCountUtil.release(message);
                promise.setSuccess();
            }
        };
        new EmbeddedChannel(sink, playerConnection);
        steadyTicks = 0;
        server.getPlayerList().placeNewPlayer(playerConnection, player, cookie);
        server.getConnection().getConnections().add(playerConnection); // otherwise the player never ticks
        player.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());
        if (spectator) {
            player.setGameMode(GameType.SPECTATOR);
        }
        return player;
    }

    /**
     * Chunks load and unload in the background, and the tick takes random numbers for every loaded one, so a run has to wait:
     * until everything near players ticks and the number of loaded chunks has not changed for a second.
     */
    static boolean chunksReady(MinecraftServer server) {
        return steadyTicks >= 20;
    }

    /** How many chunks get mob spawning and random ticks, whether they are the same ones, and in which order. */
    private static String chunks(ServerLevel level) {
        List<LevelChunk> spawning = new ArrayList<>();
        List<LevelChunk> ticking = new ArrayList<>();
        level.getChunkSource().chunkMap.collectSpawningChunks(spawning);
        level.getChunkSource().chunkMap.forEachBlockTickingChunk(ticking::add);
        StringBuilder text = new StringBuilder();
        for (List<LevelChunk> list : List.of(spawning, ticking)) {
            List<Long> keys = list.stream().map(chunk -> chunk.getPos().pack()).toList();
            text.append(list == spawning ? "spawning " : " ticking ").append(keys.size())
                .append(" set ").append(Integer.toHexString(keys.stream().sorted().toList().hashCode()))
                .append(" order ").append(Integer.toHexString(keys.hashCode()));
        }
        text.append(" mobs can spawn in ").append(spawning.stream().filter(chunk -> level.canSpawnEntitiesInChunk(chunk.getPos())).count());
        return text.toString();
    }

    private static void watchChunks(MinecraftServer server) {
        long state = 0;
        for (ServerLevel level : server.getAllLevels()) {
            state = state * 1_000_003 + level.getChunkSource().getLoadedChunksCount();
            int[] ticking = {0};
            level.getChunkSource().chunkMap.forEachBlockTickingChunk(chunk -> ticking[0]++);
            state = state * 1_000_003 + ticking[0];
        }
        boolean loaded = true;
        int radius = server.getPlayerList().getSimulationDistance();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ChunkPos center = player.chunkPosition();
            for (int x = center.x() - radius; x <= center.x() + radius; x++) {
                for (int z = center.z() - radius; z <= center.z() + radius; z++) {
                    loaded &= player.level().isPositionTickingWithEntitiesLoaded(ChunkPos.pack(x, z));
                }
            }
        }
        steadyTicks = loaded && state == chunkState ? steadyTicks + 1 : 0;
        chunkState = state;
    }

    static void leave(MinecraftServer server) {
        for (ServerPlayer player : List.copyOf(server.getPlayerList().getPlayers())) {
            server.getConnection().getConnections().remove(playerConnection);
            server.getPlayerList().remove(player);
        }
        playerConnection = null;
    }

    /** Nobody answers the keep-alive packets, so the connection would time out after 30 real seconds. */
    private static void keepPlayerConnected() {
        if (playerConnection == null || playerConnection.getPacketListener() == null) {
            return;
        }
        try {
            Class<?> listener = net.minecraft.server.network.ServerCommonPacketListenerImpl.class;
            Field time = listener.getDeclaredField("keepAliveTime");
            time.setAccessible(true);
            time.setLong(playerConnection.getPacketListener(), net.minecraft.util.Util.getMillis());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
