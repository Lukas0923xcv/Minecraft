package io.github.lukas0923xcv.perfdash;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.atomic.AtomicLong;

/**
 * The killing floor of a gold farm: zombified piglins appear at a fixed rate and a simulated player
 * with Looting III kills them at once. What they drop lands on 11x11 hoppers above barrels, and
 * the XP flies to the player. Both pile up when they come faster than they are taken away.
 */
final class FarmTest extends AreaTest {
    private static final int HEIGHT = 10;

    private Bot killer;
    private int perSecond;

    FarmTest(CommandSourceStack source, int targetTps, int max) {
        super(source, targetTps, max);
    }

    @Override
    String scenario() {
        return "goldfarm";
    }

    @Override
    String unit() {
        return "kills per second";
    }

    @Override
    String singular() {
        return "gold farm";
    }

    @Override
    String description() {
        return "zombified piglins killed per second by one simulated player with Looting III, above 11x11 hoppers";
    }

    @Override
    int step() {
        return 20; // the same number every tick
    }

    @Override
    int firstStep() {
        return 40;
    }

    @Override
    int floorHeight() {
        return HEIGHT + 2;
    }

    @Override
    int perFloor() {
        return max;
    }

    /** Items and orbs pile up slowly. */
    @Override
    int settleTicks() {
        return 600;
    }

    @Override
    String usualMinutes() {
        return "6 to 12";
    }

    @Override
    boolean quickSteps() {
        return false;
    }

    @Override
    void buildFloor(int floor) {
        room(floor, HEIGHT);
        for (int x = 0; x < ROOM; x++) {
            for (int z = 0; z < ROOM; z++) {
                site.place(at(floor, ROOM_CORNER + x, 0, ROOM_CORNER + z), Blocks.BARREL.defaultBlockState());
                site.place(at(floor, ROOM_CORNER + x, 1, ROOM_CORNER + z), Blocks.HOPPER.defaultBlockState());
            }
        }
    }

    @Override
    int count() {
        return perSecond;
    }

    @Override
    boolean add(int goal) {
        needFloors(1);
        if (killer == null) {
            BlockPos middle = at(0, ROOM_CORNER + ROOM / 2, 2, ROOM_CORNER + ROOM / 2);
            killer = new Bot(level, 1, Vec3.atBottomCenterOf(middle), site, new AtomicLong());
            ItemStack sword = new ItemStack(Items.NETHERITE_SWORD);
            sword.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING), 3);
            killer.stand(sword);
        }
        perSecond = goal;
        return true;
    }

    @Override
    void trim(int goal) {
        perSecond = goal;
    }

    @Override
    void beforeTick() {
        if (killer == null) return;
        killer.tick();
        if (killer.isConnected()) Bot.quietly(() -> {
            for (int i = 0; i < perSecond / 20; i++) kill();
        });
    }

    private void kill() {
        ZombifiedPiglin piglin = EntityTypes.ZOMBIFIED_PIGLIN.create(level, EntitySpawnReason.STRUCTURE);
        if (piglin == null) return;
        Vec3 pos = inRoom(0, 1.7, 0.35);
        piglin.snapTo(pos.x, pos.y, pos.z, random.nextFloat() * 360, 0);
        // No chicken jockeys: nobody would kill the chickens.
        piglin.finalizeSpawn(level, level.getCurrentDifficultyAt(piglin.blockPosition()), EntitySpawnReason.STRUCTURE,
                new Zombie.ZombieGroupData(Zombie.getSpawnAsBabyOdds(random), false));
        if (level.addFreshEntity(piglin)) piglin.hurtServer(level, level.damageSources().playerAttack(killer.player()), 1000);
    }

    @Override
    String broken(int goal) {
        return goal == 0 || killer != null && killer.isConnected() ? null : "The simulated player is no longer connected.";
    }

    @Override
    void removeLoad() {
        perSecond = 0;
        if (killer != null) killer.leave();
        killer = null;
        super.removeLoad();
    }
}
