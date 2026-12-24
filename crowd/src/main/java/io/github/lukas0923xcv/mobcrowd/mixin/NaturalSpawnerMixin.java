package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import io.github.lukas0923xcv.mobcrowd.SpawnCounted;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * What gets counted and where mobs spawn stays the same. The low priority puts this inside C2ME's wrapper of the same
 * call: that one leaves out chunks beyond the simulation distance, and must also do so with the list from here.
 */
@Mixin(value = NaturalSpawner.class, priority = 500)
public abstract class NaturalSpawnerMixin {
    @WrapOperation(method = "createState", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ServerLevel;getAllEntities()Ljava/lang/Iterable;"))
    private static Iterable<Entity> mobcrowd$onlyCounted(ServerLevel level, Operation<Iterable<Entity>> original) {
        if (!MobCrowd.ENABLED) {
            return original.call(level);
        }
        List<Entity> counted = ((SpawnCounted) ((ServerLevelAccessor) level).mobcrowd$entityManager()).mobcrowd$spawnCounted();
        if (MobCrowd.VERIFY) {
            List<Entity> scanned = new ArrayList<>();
            original.call(level).forEach(entity -> {
                if (entity.getType().getCategory() != MobCategory.MISC) {
                    scanned.add(entity);
                }
            });
            MobCrowd.verifyCounted(counted, scanned);
        }
        return counted;
    }

    /** Vanilla looks up the biome of every attempt, but only uses it for small fish. */
    @WrapOperation(method = "getRandomSpawnMobAt", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ServerLevel;getBiome(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Holder;"))
    private static Holder<Biome> mobcrowd$biomeIfNeeded(ServerLevel level, BlockPos pos, Operation<Holder<Biome>> original,
                                                        @Local(argsOnly = true) MobCategory category) {
        return category == MobCategory.WATER_AMBIENT || !MobCrowd.ENABLED ? original.call(level, pos) : null;
    }
}
