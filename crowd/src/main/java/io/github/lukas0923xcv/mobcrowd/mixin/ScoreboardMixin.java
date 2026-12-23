package io.github.lukas0923xcv.mobcrowd.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lukas0923xcv.mobcrowd.MobCrowd;
import io.github.lukas0923xcv.mobcrowd.TeamLookup;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Every push looks up the team of both mobs. Async puts one server-wide lock around that lookup, so
 * its worker threads wait for each other here. This keeps a copy of the player-to-team map that can be
 * read without the lock.
 */
@Mixin(value = Scoreboard.class, priority = 2000)
public abstract class ScoreboardMixin implements TeamLookup {
    @Unique
    private final ConcurrentHashMap<String, PlayerTeam> mobcrowd$teams = new ConcurrentHashMap<>();

    @WrapMethod(method = "getPlayersTeam")
    private PlayerTeam mobcrowd$getPlayersTeam(String name, Operation<PlayerTeam> original) {
        if (!MobCrowd.ENABLED || name == null) {
            return original.call(name);
        }
        return this.mobcrowd$teams.isEmpty() ? null : this.mobcrowd$teams.get(name);
    }

    @Override
    public boolean mobcrowd$nobodyInTeam() {
        return this.mobcrowd$teams.isEmpty();
    }

    @WrapOperation(method = "addPlayerToTeam", at = @At(value = "INVOKE",
        target = "Lit/unimi/dsi/fastutil/objects/Object2ObjectMap;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object mobcrowd$put(it.unimi.dsi.fastutil.objects.Object2ObjectMap<?, ?> map, Object name, Object team, Operation<Object> original) {
        Object previous = original.call(map, name, team);
        this.mobcrowd$teams.put((String) name, (PlayerTeam) team);
        return previous;
    }

    @WrapOperation(method = "removePlayerFromTeam(Ljava/lang/String;Lnet/minecraft/world/scores/PlayerTeam;)V", at = @At(value = "INVOKE",
        target = "Lit/unimi/dsi/fastutil/objects/Object2ObjectMap;remove(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object mobcrowd$removeOne(it.unimi.dsi.fastutil.objects.Object2ObjectMap<?, ?> map, Object name, Operation<Object> original) {
        this.mobcrowd$teams.remove(name);
        return original.call(map, name);
    }

    @WrapOperation(method = "removePlayerTeam", at = @At(value = "INVOKE", ordinal = 1,
        target = "Lit/unimi/dsi/fastutil/objects/Object2ObjectMap;remove(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object mobcrowd$removeTeam(it.unimi.dsi.fastutil.objects.Object2ObjectMap<?, ?> map, Object name, Operation<Object> original) {
        this.mobcrowd$teams.remove(name);
        return original.call(map, name);
    }
}
