package io.github.lukas0923xcv.dropindex;

import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.world.level.block.EyeblossomBlock;
import net.minecraft.world.level.block.FrogspawnBlock;
import net.minecraft.world.level.block.HoneyBlock;
import net.minecraft.world.level.block.LavaCauldronBlock;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.WitherRoseBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Dropped items that lie in or on a block which reacts to them by changing itself or its contents: hoppers, pressure
 * plates, tripwire and so on. If Async ticks an item on another thread, two items could go into the same hopper slot at
 * once. The block then gets its turn right after the entities, on the server thread and still in the same tick.
 */
public final class Touches {
    /**
     * With fewer items in a level all of them tick on the server thread, in vanilla's order. That costs little then, and
     * item sorters and the like stay exactly as in vanilla. {@code -Ddropindex.parallelItems=<count>} changes it.
     */
    private static final int PARALLEL_FROM = Integer.getInteger("dropindex.parallelItems", 1000);
    /** With these a dropped item at most moves, burns, breaks or enters a portal. Everything else waits, also of other mods. */
    private static final Set<Class<?>> HARMLESS_INSIDE = Set.of(BlockBehaviour.class, BaseFireBlock.class, BubbleColumnBlock.class,
        CactusBlock.class, CampfireBlock.class, CropBlock.class, EndPortalBlock.class, EyeblossomBlock.class, FrogspawnBlock.class,
        HoneyBlock.class, LavaCauldronBlock.class, NetherPortalBlock.class, PitcherCropBlock.class, SweetBerryBushBlock.class,
        WebBlock.class, WitherRoseBlock.class);
    private static final Set<Class<?>> HARMLESS_ON = Set.of(Block.class, MagmaBlock.class, SlimeBlock.class);

    private static final ClassValue<Boolean> INSIDE = harmless(HARMLESS_INSIDE, "entityInside",
        BlockState.class, Level.class, BlockPos.class, Entity.class, InsideBlockEffectApplier.class, boolean.class);
    private static final ClassValue<Boolean> ON = harmless(HARMLESS_ON, "stepOn", Level.class, BlockPos.class, BlockState.class, Entity.class);

    private final Queue<Touch> waiting = new ConcurrentLinkedQueue<>();

    private int items;
    private int itemsBefore;

    private record Touch(ItemEntity item, BlockPos pos, BlockState state, boolean on, boolean precise) {}

    public interface Holder {
        Touches dropindex$touches();
    }

    /** Implemented by every entity. */
    public interface Toucher {
        void dropindex$touch(BlockPos pos, BlockState state, boolean precise);
    }

    /** @return true if the block has to wait for the server thread */
    public static boolean inside(Entity entity, BlockPos pos, BlockState state, boolean precise) {
        return postpone(entity, pos, state, false, precise, INSIDE);
    }

    /** The same for a block that the item lies on. */
    public static boolean on(Entity entity, BlockPos pos, BlockState state) {
        return postpone(entity, pos, state, true, false, ON);
    }

    private static boolean postpone(Entity entity, BlockPos pos, BlockState state, boolean on, boolean precise, ClassValue<Boolean> harmless) {
        if (!ManyCores.ACTIVE || !(entity instanceof ItemEntity item) || harmless.get(state.getBlock().getClass())
            || !(entity.level() instanceof ServerLevel level) || level.getServer().isSameThread()) {
            return false;
        }
        ((Holder) level).dropindex$touches().waiting.add(new Touch(item, pos.immutable(), state, on, precise));
        return true;
    }

    public void onTick() {
        this.itemsBefore = this.items;
        this.items = 0;
    }

    /** @return true if there are so few items that this one belongs on the server thread */
    public boolean countItem() {
        this.items++;
        return this.itemsBefore < PARALLEL_FROM;
    }

    public void run() {
        Touch touch;
        while ((touch = this.waiting.poll()) != null) {
            ItemEntity item = touch.item;
            // Another item may have changed the block, as an item before this one can in vanilla
            BlockState state = item.level().getBlockState(touch.pos);
            if (!item.isAlive() || state.getBlock() != touch.state.getBlock()) {
                continue;
            }
            if (touch.on) {
                state.getBlock().stepOn(item.level(), touch.pos, state, item);
            } else {
                ((Toucher) item).dropindex$touch(touch.pos, state, touch.precise);
            }
        }
    }

    private static ClassValue<Boolean> harmless(Set<Class<?>> known, String method, Class<?>... parameters) {
        return new ClassValue<>() {
            @Override
            protected Boolean computeValue(Class<?> type) {
                for (Class<?> owner = type; owner != null; owner = owner.getSuperclass()) {
                    try {
                        owner.getDeclaredMethod(method, parameters);
                        return known.contains(owner);
                    } catch (NoSuchMethodException e) {
                        // inherited
                    }
                }
                return false;
            }
        };
    }
}
