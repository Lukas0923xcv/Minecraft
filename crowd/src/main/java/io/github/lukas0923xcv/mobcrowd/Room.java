package io.github.lukas0923xcv.mobcrowd;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The empty room around the eyes of a mob, for the moment in which it looks at everything nearby. Vanilla looks up every
 * block on the line to every single mob and item. In a crowd most of them are in the same room, and the others behind
 * its walls. So the blocks around the eyes are looked up once: a line that ends in the room hits nothing, and any other
 * line only has to be checked from where it leaves the room.
 *
 * <p>The room is a box of blocks without collision. It starts with the block of the eyes and grows towards what the mob
 * looks at, but never by more blocks than following the lines would cost.
 */
public final class Room {
    /** Answers of {@link #look}. */
    public static final int UNKNOWN = 0;
    public static final int VISIBLE = 1;
    public static final int HIDDEN = 2;

    /** How many more blocks may be added to the room for each line. */
    private static final int BLOCKS_PER_LINE = 16;
    /** Vanilla sees nothing at more than 128 blocks. */
    private static final double RANGE = 64.0;
    /**
     * Vanilla makes a line longer by a ten millionth at both ends, and allows for as much when it looks for the point
     * of a hit. Whatever comes closer than this to an edge gets the full check.
     */
    private static final double MARGIN = 1.0E-4;

    private final Thread thread = Thread.currentThread();
    private final ServerLevel level;
    private final CollisionContext context;
    private final double eyeX;
    private final double eyeY;
    private final double eyeZ;
    private int minX;
    private int minY;
    private int minZ;
    private int maxX;
    private int maxY;
    private int maxZ;
    /** A bit for every side that can't be moved any further. */
    private int walls;
    private int allowance;
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    private LevelChunk chunk;
    private int chunkX = Integer.MIN_VALUE;
    private int chunkZ;

    public Room(ServerLevel level, LivingEntity viewer) {
        this.level = level;
        this.context = CollisionContext.of(viewer);
        this.eyeX = viewer.getX();
        this.eyeY = viewer.getEyeY();
        this.eyeZ = viewer.getZ();
        this.minX = this.maxX = Mth.floor(this.eyeX);
        this.minY = this.maxY = Mth.floor(this.eyeY);
        this.minZ = this.maxZ = Mth.floor(this.eyeZ);
        if (!this.isEmpty(this.minX, this.minY, this.minZ)) {
            this.maxX = this.minX - 1; // no room at all
        }
    }

    /** What {@code viewer.hasLineOfSight(target)} says. It is unknown if the line reaches a chunk that isn't loaded. */
    public int look(LivingEntity viewer, Entity target, double y) {
        double x = target.getX();
        double z = target.getZ();
        if (Thread.currentThread() != this.thread || target.level() != this.level
            || viewer.getX() != this.eyeX || viewer.getEyeY() != this.eyeY || viewer.getZ() != this.eyeZ
            || !(Math.abs(x - this.eyeX) < RANGE && Math.abs(y - this.eyeY) < RANGE && Math.abs(z - this.eyeZ) < RANGE)) {
            return UNKNOWN;
        }
        this.allowance += BLOCKS_PER_LINE;
        return this.contains(this.eyeX, this.eyeY, this.eyeZ) && this.contains(x, y, z) ? VISIBLE : this.follow(x, y, z);
    }

    private boolean contains(double x, double y, double z) {
        return x > this.minX + MARGIN && x < this.maxX + 1 - MARGIN && z > this.minZ + MARGIN && z < this.maxZ + 1 - MARGIN
            && y > this.minY + MARGIN && y < this.maxY + 1 - MARGIN;
    }

    /** The same steps as {@code BlockGetter.traverseBlocks}, so that it comes to the same blocks. */
    private int follow(double x, double y, double z) {
        if (x == this.eyeX && y == this.eyeY && z == this.eyeZ) {
            return VISIBLE;
        }
        double fromX = Mth.lerp(-1.0E-7, this.eyeX, x);
        double fromY = Mth.lerp(-1.0E-7, this.eyeY, y);
        double fromZ = Mth.lerp(-1.0E-7, this.eyeZ, z);
        double dx = Mth.lerp(-1.0E-7, x, this.eyeX) - fromX;
        double dy = Mth.lerp(-1.0E-7, y, this.eyeY) - fromY;
        double dz = Mth.lerp(-1.0E-7, z, this.eyeZ) - fromZ;
        int blockX = Mth.floor(fromX);
        int blockY = Mth.floor(fromY);
        int blockZ = Mth.floor(fromZ);
        int signX = Mth.sign(dx);
        int signY = Mth.sign(dy);
        int signZ = Mth.sign(dz);
        double stepX = signX == 0 ? Double.MAX_VALUE : signX / dx;
        double stepY = signY == 0 ? Double.MAX_VALUE : signY / dy;
        double stepZ = signZ == 0 ? Double.MAX_VALUE : signZ / dz;
        double nextX = stepX * (signX > 0 ? 1.0 - Mth.frac(fromX) : Mth.frac(fromX));
        double nextY = stepY * (signY > 0 ? 1.0 - Mth.frac(fromY) : Mth.frac(fromY));
        double nextZ = stepZ * (signZ > 0 ? 1.0 - Mth.frac(fromZ) : Mth.frac(fromZ));
        Direction entered = null; // the side of the block through which the line came in
        boolean inRoom = true;
        while (true) {
            inRoom = inRoom && (this.contains(blockX, blockY, blockZ) || entered != null && this.grow(entered.getOpposite()));
            if (!inRoom) {
                VoxelShape shape = this.shape(blockX, blockY, blockZ);
                if (shape == null) {
                    return UNKNOWN;
                }
                if (!shape.isEmpty() && this.hits(shape, blockX, blockY, blockZ, entered, x, y, z)) {
                    return HIDDEN;
                }
            }
            if (!(nextX <= 1.0 || nextY <= 1.0 || nextZ <= 1.0)) {
                return VISIBLE;
            }
            if (nextX < nextY && nextX < nextZ) {
                blockX += signX;
                nextX += stepX;
                entered = signX > 0 ? Direction.WEST : Direction.EAST;
            } else if (nextX >= nextY && nextY < nextZ) {
                blockY += signY;
                nextY += stepY;
                entered = signY > 0 ? Direction.DOWN : Direction.UP;
            } else {
                blockZ += signZ;
                nextZ += stepZ;
                entered = signZ > 0 ? Direction.NORTH : Direction.SOUTH;
            }
        }
    }

    private boolean contains(int x, int y, int z) {
        return x >= this.minX && x <= this.maxX && z >= this.minZ && z <= this.maxZ && y >= this.minY && y <= this.maxY;
    }

    /** {@code shape.clip(...) != null}, but most blocks fill at least the side through which the line comes. */
    private boolean hits(VoxelShape shape, int blockX, int blockY, int blockZ, Direction side, double x, double y, double z) {
        if (side != null && (shape == Shapes.block() || shape.getFaceShape(side) == Shapes.block())) {
            boolean certain = switch (side) {
                case WEST -> crosses(blockX, this.eyeX, x, blockY, this.eyeY, y, blockZ, this.eyeZ, z);
                case EAST -> crosses(blockX + 1, this.eyeX, x, blockY, this.eyeY, y, blockZ, this.eyeZ, z);
                case DOWN -> crosses(blockY, this.eyeY, y, blockX, this.eyeX, x, blockZ, this.eyeZ, z);
                case UP -> crosses(blockY + 1, this.eyeY, y, blockX, this.eyeX, x, blockZ, this.eyeZ, z);
                case NORTH -> crosses(blockZ, this.eyeZ, z, blockX, this.eyeX, x, blockY, this.eyeY, y);
                case SOUTH -> crosses(blockZ + 1, this.eyeZ, z, blockX, this.eyeX, x, blockY, this.eyeY, y);
            };
            if (certain) {
                return true;
            }
        }
        return shape.clip(new Vec3(this.eyeX, this.eyeY, this.eyeZ), new Vec3(x, y, z), this.pos.set(blockX, blockY, blockZ)) != null;
    }

    /** Whether a line really goes through this side of a block, given by its plane and its lower corner in the other two directions. */
    private static boolean crosses(int plane, double eyeA, double a, int blockB, double eyeB, double b, int blockC, double eyeC, double c) {
        double part = (plane - eyeA) / (a - eyeA);
        double inB = eyeB + part * (b - eyeB) - blockB;
        double inC = eyeC + part * (c - eyeC) - blockC;
        return part > 0.0 && part < 1.0 && Math.abs(plane - eyeA) > MARGIN && Math.abs(a - plane) > MARGIN
            && inB > MARGIN && inB < 1.0 - MARGIN && inC > MARGIN && inC < 1.0 - MARGIN;
    }

    /** Adds a layer of blocks at one side, if all of them are empty. */
    private boolean grow(Direction side) {
        int fromX = side == Direction.EAST ? this.maxX + 1 : side == Direction.WEST ? this.minX - 1 : this.minX;
        int fromY = side == Direction.UP ? this.maxY + 1 : side == Direction.DOWN ? this.minY - 1 : this.minY;
        int fromZ = side == Direction.SOUTH ? this.maxZ + 1 : side == Direction.NORTH ? this.minZ - 1 : this.minZ;
        int toX = side.getAxis() == Direction.Axis.X ? fromX : this.maxX;
        int toY = side.getAxis() == Direction.Axis.Y ? fromY : this.maxY;
        int toZ = side.getAxis() == Direction.Axis.Z ? fromZ : this.maxZ;
        int bit = 1 << side.ordinal();
        if ((this.walls & bit) != 0 || (toX - fromX + 1) * (toY - fromY + 1) * (toZ - fromZ + 1) > this.allowance) {
            return false;
        }
        for (int x = fromX; x <= toX; x++) {
            for (int z = fromZ; z <= toZ; z++) {
                for (int y = fromY; y <= toY; y++) {
                    this.allowance--;
                    if (!this.isEmpty(x, y, z)) {
                        this.walls |= bit;
                        return false;
                    }
                }
            }
        }
        this.minX = Math.min(this.minX, fromX);
        this.minY = Math.min(this.minY, fromY);
        this.minZ = Math.min(this.minZ, fromZ);
        this.maxX = Math.max(this.maxX, toX);
        this.maxY = Math.max(this.maxY, toY);
        this.maxZ = Math.max(this.maxZ, toZ);
        return true;
    }

    private boolean isEmpty(int x, int y, int z) {
        VoxelShape shape = this.shape(x, y, z);
        return shape != null && shape.isEmpty();
    }

    /** What a line of sight can hit in this block. Null if the chunk isn't loaded. */
    private VoxelShape shape(int x, int y, int z) {
        if (x >> 4 != this.chunkX || z >> 4 != this.chunkZ) {
            this.chunkX = x >> 4;
            this.chunkZ = z >> 4;
            this.chunk = ((LoadedChunks) this.level.getChunkSource()).mobcrowd$loadedChunk(this.chunkX, this.chunkZ);
        }
        if (this.chunk == null) {
            return null;
        }
        BlockState state = this.chunk.getBlockState(this.pos.set(x, y, z));
        return state.isAir() ? Shapes.empty() : state.getCollisionShape(this.level, this.pos, this.context);
    }
}
