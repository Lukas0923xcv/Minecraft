package io.github.lukas0923xcv.parityprobe;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public final class ProbeCommand {
    private ProbeCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("probe")
            .then(literal("begin").then(argument("seed", LongArgumentType.longArg()).executes(c -> {
                Probe.begin(c.getSource().getServer(), LongArgumentType.getLong(c, "seed"));
                return say(c.getSource(), "begin");
            })))
            .then(literal("run").then(argument("name", StringArgumentType.word())
                .then(argument("ticks", IntegerArgumentType.integer(1)).then(argument("every", IntegerArgumentType.integer(1))
                    .then(argument("from", BlockPosArgument.blockPos()).then(argument("to", BlockPosArgument.blockPos()).executes(c -> {
                        Probe.run(c.getSource().getServer(), StringArgumentType.getString(c, "name"),
                            IntegerArgumentType.getInteger(c, "ticks"), IntegerArgumentType.getInteger(c, "every"),
                            BoundingBox.fromCorners(BlockPosArgument.getBlockPos(c, "from"), BlockPosArgument.getBlockPos(c, "to")));
                        return say(c.getSource(), "run");
                    })))))))
            // runs a command right before the given tick of the next run
            .then(literal("at").then(argument("tick", IntegerArgumentType.integer(0))
                .then(argument("command", StringArgumentType.greedyString()).executes(c -> {
                    Probe.at(IntegerArgumentType.getInteger(c, "tick"), c.getSource(), StringArgumentType.getString(c, "command"));
                    return say(c.getSource(), "at");
                }))))
            .then(literal("join").then(argument("pos", Vec3Argument.vec3()).executes(c -> {
                Probe.join(c.getSource().getServer(), c.getSource().getLevel(), Vec3Argument.getVec3(c, "pos"), false);
                return say(c.getSource(), "join");
            })))
            // loads the chunks for a later join. A spectator, because players tick and collect items while the game is frozen
            .then(literal("watch").then(argument("pos", Vec3Argument.vec3()).executes(c -> {
                Probe.join(c.getSource().getServer(), c.getSource().getLevel(), Vec3Argument.getVec3(c, "pos"), true);
                return say(c.getSource(), "watch");
            })))
            .then(literal("chunks").executes(c -> say(c.getSource(), "chunks " + Probe.chunks(c.getSource().getServer().overworld()))))
            .then(literal("ready").executes(c -> say(c.getSource(), Probe.chunksReady(c.getSource().getServer()) ? "ready" : "loading")))
            // unlike /kill: at once, and nothing drops
            .then(literal("clear").executes(c -> {
                Probe.clear(c.getSource().getServer());
                return say(c.getSource(), "clear");
            }))
            .then(literal("leave").executes(c -> {
                Probe.leave(c.getSource().getServer());
                return say(c.getSource(), "leave");
            }))
            // as a player: hit the entity with whatever is in the hand
            .then(literal("hit").then(argument("target", EntityArgument.entity()).executes(c -> {
                Entity target = EntityArgument.getEntity(c, "target");
                c.getSource().getPlayerOrException().attack(target);
                return say(c.getSource(), "hit " + target.getType().toShortString());
            })))
            // as a player: open the villager's menu and buy the first offer once
            .then(literal("trade").then(argument("target", EntityArgument.entity())
                .then(argument("offer", IntegerArgumentType.integer(0)).executes(c -> {
                    ServerPlayer player = c.getSource().getPlayerOrException();
                    Entity target = EntityArgument.getEntity(c, "target");
                    int offer = IntegerArgumentType.getInteger(c, "offer");
                    player.interactOn(target, InteractionHand.MAIN_HAND, target.position());
                    String result = "no menu";
                    if (player.containerMenu instanceof MerchantMenu menu && offer < menu.getOffers().size()) {
                        menu.setSelectionHint(offer);
                        menu.tryMoveItems(offer);
                        result = menu.getOffers().get(offer).getResult() + " bought " + menu.quickMoveStack(player, 2);
                        player.closeContainer();
                    }
                    return say(c.getSource(), "trade " + result);
                })))));
    }

    private static int say(CommandSourceStack source, String text) {
        source.sendSuccess(() -> Component.literal("probe " + text), false);
        return 1;
    }
}
