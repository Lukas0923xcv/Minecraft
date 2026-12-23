package io.github.lukas0923xcv.perfdash;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.Set;

/**
 * The box a load test builds in. It has to be all air before, so clearing it can't remove
 * anything that was there. While a test runs, the box is written down in the world folder; if the
 * server crashes, the next start reads it and removes what the test had built.
 */
record TestSite(ServerLevel level, BlockPos min, BlockPos max) {
    private static final String FILE = "perfdash-loadtest.properties";
    /** Every block a test places. Others, put there by a player during a test, stay. */
    private static final Set<Block> TEST_BLOCKS = Set.of(Blocks.GLASS, Blocks.HOPPER, Blocks.BARREL, Blocks.REPEATER, Blocks.REDSTONE_WIRE,
            Blocks.FLETCHING_TABLE, AreaTest.BED);
    /** No drops, no reactions of the neighbours. */
    private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_SKIP_ALL_SIDEEFFECTS;

    Iterable<BlockPos> blocks() {
        return BlockPos.betweenClosed(min, max);
    }

    boolean isFree() {
        for (BlockPos pos : blocks()) {
            if (!level.getBlockState(pos).isAir()) return false;
        }
        return true;
    }

    boolean contains(BlockPos pos) {
        return pos.getX() >= min.getX() && pos.getX() <= max.getX() && pos.getY() >= min.getY() && pos.getY() <= max.getY()
                && pos.getZ() >= min.getZ() && pos.getZ() <= max.getZ();
    }

    void place(BlockPos pos, BlockState state) {
        level.setBlock(pos, state, QUIET);
    }

    void clear() {
        // Left behind, the planned ticks of old repeaters would disturb new ones in the same place.
        level.getBlockTicks().clearArea(BoundingBox.fromCorners(min, max));
        // chunk by chunk, which is much faster than x by x in a wide box
        for (int cx = SectionPos.blockToSectionCoord(min.getX()); cx <= SectionPos.blockToSectionCoord(max.getX()); cx++) {
            for (int cz = SectionPos.blockToSectionCoord(min.getZ()); cz <= SectionPos.blockToSectionCoord(max.getZ()); cz++) {
                BlockPos from = new BlockPos(Math.max(min.getX(), cx << 4), min.getY(), Math.max(min.getZ(), cz << 4));
                BlockPos to = new BlockPos(Math.min(max.getX(), (cx << 4) + 15), max.getY(), Math.min(max.getZ(), (cz << 4) + 15));
                for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
                    if (TEST_BLOCKS.contains(level.getBlockState(pos).getBlock())) place(pos, Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    private static Path file(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve(FILE);
    }

    void remember() {
        Properties p = new Properties();
        p.setProperty("dimension", level.dimension().identifier().toString());
        p.setProperty("min", Long.toString(min.asLong()));
        p.setProperty("max", Long.toString(max.asLong()));
        try (OutputStream out = Files.newOutputStream(file(level.getServer()))) {
            p.store(out, "A perfdash load test is running in this box. If the server crashes, the next start clears it.");
        } catch (IOException e) {
            throw new IllegalStateException("can't write " + FILE, e);
        }
    }

    static void forget(MinecraftServer server) {
        try {
            Files.deleteIfExists(file(server));
        } catch (IOException e) {
            PerfDash.LOGGER.warn("perfdash: could not delete {}", FILE, e);
        }
    }

    static void clearAfterCrash(MinecraftServer server) {
        if (!Files.isRegularFile(file(server))) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file(server))) {
            p.load(in);
            BlockPos min = BlockPos.of(Long.parseLong(p.getProperty("min")));
            BlockPos max = BlockPos.of(Long.parseLong(p.getProperty("max")));
            for (ServerLevel level : server.getAllLevels()) {
                if (!level.dimension().identifier().toString().equals(p.getProperty("dimension"))) continue;
                new TestSite(level, min, max).clear();
                PerfDash.LOGGER.info("perfdash: removed the blocks of a load test that was cut off by a crash");
            }
        } catch (IOException | RuntimeException e) {
            PerfDash.LOGGER.warn("perfdash: could not clear the area of the last load test", e);
        }
        forget(server);
    }
}
