package io.github.lukas0923xcv.dropindex;

import io.github.lukas0923xcv.dropindex.mixin.PersistentEntitySectionManagerAccessor;
import io.github.lukas0923xcv.dropindex.mixin.ServerLevelAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Continuation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;

/**
 * The searches of dropped items and XP orbs for something to merge with. The index only leaves out drops that
 * can't merge anyway; the ones it finds still go through vanilla's own conditions, in vanilla's order.
 */
public final class DropSearch {
    private DropSearch() {}

    /**
     * Vanilla returns every item nearby that isn't a full stack, and then only merges those of the same item
     * whose count fits on top of the searching one. That one can only grow while it goes through the list, so
     * whatever doesn't fit now doesn't fit later either.
     *
     * <p>This isn't true for items that stack higher than 64: vanilla merges them up to 64 only and may leave
     * the searching one smaller than before.
     */
    public static List<ItemEntity> items(Level level, ItemEntity self, AABB box, Predicate<? super ItemEntity> selector,
                                         Supplier<List<ItemEntity>> vanilla) {
        ItemStack stack = self.getItem();
        int max = stack.getMaxStackSize();
        if (!DropMerge.ENABLED || !(level instanceof ServerLevel server) || max > DropIndex.MAX_COUNT || stack.isEmpty()) {
            return vanilla.get();
        }
        Entry entry = ((Dropped) self).dropindex$entry();
        if (entry != null) {
            // With Async, a change on another thread can slip through while the index is being built
            entry.onStackChanged(stack);
        }
        List<ItemEntity> found = search(server, ItemEntity.class, stack.getItem(), max - stack.getCount(), box, selector);
        if (DropMerge.VERIFY) {
            Predicate<ItemEntity> fits = other -> ItemEntity.areMergable(stack, other.getItem());
            DropMerge.verify(self, found.stream().filter(fits).toList(), vanilla.get().stream().filter(fits).toList());
        }
        return found;
    }

    public static List<ExperienceOrb> orbs(Level level, int id, int value, AABB box, Predicate<? super ExperienceOrb> selector,
                                           Supplier<List<ExperienceOrb>> vanilla) {
        if (!DropMerge.ENABLED || !(level instanceof ServerLevel server) || id < 0) {
            return vanilla.get();
        }
        List<ExperienceOrb> found = search(server, ExperienceOrb.class, DropIndex.orbKey(value, id), 0, box, selector);
        if (DropMerge.VERIFY) {
            DropMerge.verify("orb of value " + value, found, vanilla.get());
        }
        return found;
    }

    @SuppressWarnings("unchecked") // the storage of a level always holds entities
    private static <T extends Entity> List<T> search(ServerLevel level, Class<T> type, Object key, int maxCount, AABB box,
                                                     Predicate<? super T> selector) {
        List<T> found = new ArrayList<>();
        List<Entity> candidates = new ArrayList<>();
        ((PersistentEntitySectionManagerAccessor<Entity>) ((ServerLevelAccessor) level).dropindex$entityManager())
            .dropindex$sectionStorage().forEachAccessibleNonEmptySection(box, section -> {
                candidates.clear();
                if (((IndexedSection) section).dropindex$collect(key, maxCount, candidates)) {
                    for (Entity entity : candidates) {
                        if (entity.getBoundingBox().intersects(box) && selector.test(type.cast(entity))) {
                            found.add(type.cast(entity));
                        }
                    }
                    return Continuation.CONTINUE;
                }
                return section.getEntities(EntityTypeTest.forClass(type), box, entity -> {
                    if (selector.test(entity)) {
                        found.add(entity);
                    }
                    return Continuation.CONTINUE;
                });
            });
        return found;
    }
}
