package io.github.lukas0923xcv.exactmobs;

import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * {@code Entity.collide} for the usual case: everything near the mob is air or a full cube. It does the
 * arithmetic of vanilla in vanilla's order, but with plain numbers instead of a shape object for every block.
 *
 * <p>The order of the blocks matters: {@code Shapes.collide} turns a distance below 1.0E-7 into zero, but only if
 * another shape follows. So all cubes are gone through as {@code Cursor3D} does, x first, then y, then z.
 */
final class Collisions {
    private static final double EPSILON = 1.0E-7;
    /** A mob that moves further than this in one tick is left to vanilla. */
    private static final int MAX_BLOCKS = 512;

    static final AtomicLong CHECKED = new AtomicLong();
    static final AtomicLong WRONG = new AtomicLong();
    static final AtomicLong LEFT = new AtomicLong();

    private final ServerLevel level;
    private final int phase;
    // The last chunks, by the lowest bits of their coordinates: a crowd at a border needs up to four in turn
    private final LevelChunk[] chunks = new LevelChunk[4];
    private final long[] chunkPos = new long[4];
    private final int minBuildY;

    private final int[] cubeX = new int[MAX_BLOCKS];
    private final int[] cubeY = new int[MAX_BLOCKS];
    private final int[] cubeZ = new int[MAX_BLOCKS];
    private int cubes;
    private int changes;

    // the box that moves
    private double minX;
    private double minY;
    private double minZ;
    private double maxX;
    private double maxY;
    private double maxZ;

    // the result of the last collideWithCubes
    private double resultX;
    private double resultY;
    private double resultZ;
    private final float[] heights = new float[MAX_BLOCKS * 2];

    Collisions(ServerLevel level, int phase) {
        this.level = level;
        this.phase = phase;
        this.minBuildY = level.getMinY();
    }

    /** The section with this block, or null if there is none or its chunk isn't loaded. */
    private SectionKinds section(int x, int y, int z) {
        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        int slot = chunkX & 1 | (chunkZ & 1) << 1;
        long pos = ChunkPos.pack(chunkX, chunkZ);
        LevelChunk chunk = this.chunks[slot];
        if (chunk == null || this.chunkPos[slot] != pos) {
            // chunks are only unloaded between two phases
            if (!(this.level.getChunkForCollisions(chunkX, chunkZ) instanceof LevelChunk found)) {
                return null;
            }
            chunk = found;
            this.chunks[slot] = found;
            this.chunkPos[slot] = pos;
        }
        LevelChunkSection[] sections = chunk.getSections();
        int index = y - this.minBuildY >> 4;
        return index >= 0 && index < sections.length ? (SectionKinds) sections[index] : null;
    }

    /** The kind of a block, {@link BlockKinds#OTHER} if it isn't known. */
    private byte kind(int x, int y, int z) {
        SectionKinds section = this.section(x, y, z);
        return section == null ? BlockKinds.OTHER : section.exact$kind(x & 15, y & 15, z & 15, this.phase);
    }

    /** The same, but also {@link BlockKinds#OTHER} if one of the 26 blocks around it is of that kind. */
    private byte kindAmongSimple(int x, int y, int z) {
        SectionKinds section = this.section(x, y, z);
        if (section == null) {
            return BlockKinds.OTHER;
        }
        byte kind = section.exact$kindAmongSimple(x & 15, y & 15, z & 15, this.phase, this.changes);
        if (kind == BlockKinds.UNKNOWN) {
            kind = this.kind(x, y, z);
            for (int i = 0; i < 27 && kind != BlockKinds.OTHER; i++) {
                if (this.kind(x + i % 3 - 1, y + i / 3 % 3 - 1, z + i / 9 - 1) == BlockKinds.OTHER) {
                    kind = BlockKinds.OTHER;
                }
            }
            section.exact$setKindAmongSimple(x & 15, y & 15, z & 15, kind);
        }
        return kind;
    }

    /** Whether there is only air in all blocks that the box reaches into. */
    boolean isAir(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        int x0 = Mth.floor(minX);
        int x1 = Mth.floor(maxX);
        int y0 = Mth.floor(minY);
        int y1 = Mth.floor(maxY);
        int z0 = Mth.floor(minZ);
        int z1 = Mth.floor(maxZ);
        if ((x1 - x0 + 1L) * (y1 - y0 + 1L) * (z1 - z0 + 1L) > MAX_BLOCKS) {
            return false;
        }
        for (int z = z0; z <= z1; z++) {
            for (int y = y0; y <= y1; y++) {
                for (int x = x0; x <= x1; x++) {
                    if (this.kind(x, y, z) != BlockKinds.AIR) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /** {@code CollisionGetter.findSupportingBlock}. @return null if vanilla has to do it */
    Optional<BlockPos> findSupportingBlock(Entity entity, AABB box) {
        if (!this.findCubes(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ)) {
            return null;
        }
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int i = 0; i < this.cubes; i++) {
            double x = this.cubeX[i] + 0.5 - entity.getX();
            double y = this.cubeY[i] + 0.5 - entity.getY();
            double z = this.cubeZ[i] + 0.5 - entity.getZ();
            double distance = x * x + y * y + z * z;
            if (distance <= bestDistance) {
                BlockPos pos = new BlockPos(this.cubeX[i], this.cubeY[i], this.cubeZ[i]);
                if (distance < bestDistance || best == null || best.compareTo(pos) < 0) {
                    best = pos;
                    bestDistance = distance;
                }
            }
        }
        return Optional.ofNullable(best);
    }

    /** A block changed, so what is known about the blocks around it may be wrong. */
    void blockChanged() {
        this.changes++;
    }

    /**
     * Finds the cubes that touch the region.
     *
     * @return false if there is something else than cubes and air in it, or next to it something that is
     *     larger than its block
     */
    private boolean findCubes(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        int x0 = Mth.floor(minX - EPSILON);
        int x1 = Mth.floor(maxX + EPSILON);
        int y0 = Mth.floor(minY - EPSILON);
        int y1 = Mth.floor(maxY + EPSILON);
        int z0 = Mth.floor(minZ - EPSILON);
        int z1 = Mth.floor(maxZ + EPSILON);
        if ((x1 - x0 + 1L) * (y1 - y0 + 1L) * (z1 - z0 + 1L) > MAX_BLOCKS) {
            return false;
        }
        int found = 0;
        for (int z = z0; z <= z1; z++) {
            for (int y = y0; y <= y1; y++) {
                for (int x = x0; x <= x1; x++) {
                    byte kind = this.kindAmongSimple(x, y, z);
                    if (kind == BlockKinds.OTHER) {
                        return false;
                    }
                    if (kind == BlockKinds.CUBE && minX < x + 1.0 && maxX > x && minY < y + 1.0 && maxY > y && minZ < z + 1.0 && maxZ > z) {
                        this.cubeX[found] = x;
                        this.cubeY[found] = y;
                        this.cubeZ[found] = z;
                        found++;
                    }
                }
            }
        }
        this.cubes = found;
        return true;
    }

    /** @return null if vanilla has to do it */
    Vec3 collide(Entity entity, Vec3 movement) {
        AABB box = entity.getBoundingBox();
        double moveX = movement.x;
        double moveY = movement.y;
        double moveZ = movement.z;
        float maxUpStep = entity.maxUpStep();
        double regionMinX = moveX < 0.0 ? box.minX + moveX : box.minX;
        double regionMaxX = moveX > 0.0 ? box.maxX + moveX : box.maxX;
        double regionMinY = moveY < 0.0 ? box.minY + moveY : box.minY;
        double regionMaxY = moveY > 0.0 ? box.maxY + moveY : box.maxY;
        double regionMinZ = moveZ < 0.0 ? box.minZ + moveZ : box.minZ;
        double regionMaxZ = moveZ > 0.0 ? box.maxZ + moveZ : box.maxZ;
        // The region of a step up can be larger, and close to the border depends on the size.
        if (this.level.getWorldBorder().isInsideCloseToBorder(entity,
            new AABB(regionMinX - 1.0, regionMinY, regionMinZ - 1.0, regionMaxX + 1.0, regionMaxY, regionMaxZ + 1.0))) {
            return null;
        }
        if (moveX * moveX + moveY * moveY + moveZ * moveZ == 0.0) {
            this.resultX = moveX;
            this.resultY = moveY;
            this.resultZ = moveZ;
        } else {
            if (!this.findCubes(regionMinX, regionMinY, regionMinZ, regionMaxX, regionMaxY, regionMaxZ)) {
                return null;
            }
            this.collideWithCubes(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, moveX, moveY, moveZ);
        }
        double stepX = this.resultX;
        double stepY = this.resultY;
        double stepZ = this.resultZ;
        boolean onGroundAfter = moveY != stepY && moveY < 0.0;
        if (maxUpStep > 0.0F && (onGroundAfter || entity.onGround()) && (moveX != stepX || moveZ != stepZ)) {
            double groundedMinY = onGroundAfter ? box.minY + stepY : box.minY;
            double groundedMaxY = onGroundAfter ? box.maxY + stepY : box.maxY;
            // AABB.move also adds zero to the other coordinates, which only matters for the sign of a zero
            double searchMinY = onGroundAfter ? groundedMinY : groundedMinY + -1.0E-5F;
            if (!this.findCubes(regionMinX, searchMinY, regionMinZ, regionMaxX, groundedMaxY + maxUpStep, regionMaxZ)) {
                return null;
            }
            int count = this.findStepHeights(groundedMinY, maxUpStep, (float) stepY);
            for (int i = 0; i < count; i++) {
                this.collideWithCubes(box.minX, groundedMinY, box.minZ, box.maxX, groundedMaxY, box.maxZ, moveX, this.heights[i], moveZ);
                double x = this.resultX;
                double z = this.resultZ;
                if (x * x + z * z > stepX * stepX + stepZ * stepZ) {
                    return new Vec3(x, this.resultY - (box.minY - groundedMinY), z);
                }
            }
        }
        return new Vec3(stepX, stepY, stepZ);
    }

    private int findStepHeights(double minY, float maxUpStep, float skip) {
        int count = 0;
        for (int i = 0; i < this.cubes; i++) {
            for (int edge = 0; edge <= 1; edge++) {
                float height = (float) (this.cubeY[i] + edge - minY);
                if (!(height < 0.0F) && height != skip) {
                    if (height > maxUpStep) {
                        break;
                    }
                    int known = 0;
                    while (known < count && Float.floatToIntBits(this.heights[known]) != Float.floatToIntBits(height)) {
                        known++;
                    }
                    if (known == count) {
                        this.heights[count++] = height;
                    }
                }
            }
        }
        Arrays.sort(this.heights, 0, count);
        return count;
    }

    private void collideWithCubes(double minX, double minY, double minZ, double maxX, double maxY, double maxZ,
        double moveX, double moveY, double moveZ) {
        if (this.cubes == 0) {
            this.resultX = moveX;
            this.resultY = moveY;
            this.resultZ = moveZ;
            return;
        }
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
        double x = 0.0;
        double y = 0.0;
        double z = 0.0;
        if (moveY != 0.0) {
            y = this.collideY(moveY);
            this.minY = minY + y;
            this.maxY = maxY + y;
        }
        if (Math.abs(moveX) < Math.abs(moveZ)) {
            if (moveZ != 0.0) {
                z = this.collideZ(moveZ);
                this.minZ = minZ + z;
                this.maxZ = maxZ + z;
            }
            if (moveX != 0.0) {
                x = this.collideX(moveX);
            }
        } else {
            if (moveX != 0.0) {
                x = this.collideX(moveX);
                this.minX = minX + x;
                this.maxX = maxX + x;
            }
            if (moveZ != 0.0) {
                z = this.collideZ(moveZ);
            }
        }
        this.resultX = x;
        this.resultY = y;
        this.resultZ = z;
    }

    private double collideX(double distance) {
        for (int i = 0; i < this.cubes; i++) {
            if (Math.abs(distance) < EPSILON) {
                return 0.0;
            }
            if (overlaps(this.minY, this.maxY, this.cubeY[i]) && overlaps(this.minZ, this.maxZ, this.cubeZ[i])) {
                distance = approach(this.minX, this.maxX, this.cubeX[i], distance);
            }
        }
        return distance;
    }

    private double collideY(double distance) {
        for (int i = 0; i < this.cubes; i++) {
            if (Math.abs(distance) < EPSILON) {
                return 0.0;
            }
            if (overlaps(this.minX, this.maxX, this.cubeX[i]) && overlaps(this.minZ, this.maxZ, this.cubeZ[i])) {
                distance = approach(this.minY, this.maxY, this.cubeY[i], distance);
            }
        }
        return distance;
    }

    private double collideZ(double distance) {
        for (int i = 0; i < this.cubes; i++) {
            if (Math.abs(distance) < EPSILON) {
                return 0.0;
            }
            if (overlaps(this.minX, this.maxX, this.cubeX[i]) && overlaps(this.minY, this.maxY, this.cubeY[i])) {
                distance = approach(this.minZ, this.maxZ, this.cubeZ[i], distance);
            }
        }
        return distance;
    }

    private static boolean overlaps(double min, double max, int cube) {
        return min + EPSILON < cube + 1.0 && max - EPSILON >= cube;
    }

    /** {@code VoxelShape.collideX} for a cube. */
    private static double approach(double min, double max, int cube, double distance) {
        if (distance > 0.0) {
            if (max - EPSILON < cube) {
                double gap = cube - max;
                if (gap >= -EPSILON) {
                    return Math.min(distance, gap);
                }
            }
        } else if (min + EPSILON >= cube + 1.0) {
            double gap = cube + 1.0 - min;
            if (gap <= EPSILON) {
                return Math.max(distance, gap);
            }
        }
        return distance;
    }

    static boolean isSame(Vec3 a, Vec3 b) {
        return Double.doubleToRawLongBits(a.x) == Double.doubleToRawLongBits(b.x)
            && Double.doubleToRawLongBits(a.y) == Double.doubleToRawLongBits(b.y)
            && Double.doubleToRawLongBits(a.z) == Double.doubleToRawLongBits(b.z);
    }
}
