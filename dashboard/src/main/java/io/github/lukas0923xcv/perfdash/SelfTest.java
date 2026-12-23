package io.github.lukas0923xcv.perfdash;

import com.mojang.brigadier.ParseResults;
import io.netty.buffer.Unpooled;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundShowDialogPacket;
import net.minecraft.network.protocol.game.ClientboundResetScorePacket;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.MultiActionDialog;
import net.minecraft.server.dialog.action.CommandTemplate;
import net.minecraft.server.dialog.action.ParsedTemplate;
import net.minecraft.server.dialog.action.StaticAction;
import net.minecraft.server.dialog.body.DialogBody;
import net.minecraft.server.dialog.body.PlainMessage;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.tags.DialogTags;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * /dashboard selftest: builds every packet the sidebar would send (show, an
 * update that shrinks, hide) for the current real panel and round-trips each
 * one through the game's own network codecs. This checks the packets can be
 * serialized for a vanilla client without needing a client (used by CI). The pages
 * go through the same round trip, and every command behind a link or button must
 * exist and be allowed without permissions: otherwise the client would ask for a
 * confirmation on each click. It also checks that the Quick Actions menu holds the
 * dashboard dialog, and runs {@link HistoryTest}.
 */
final class SelfTest {
    private SelfTest() {
    }

    static String run(MinecraftServer server, List<Sidebar.Line> panel, Component title, List<Page> pages, List<Page> settings) {
        boolean inMenu = server.registryAccess().lookupOrThrow(Registries.DIALOG).get(DialogTags.QUICK_ACTIONS)
                .map(tag -> tag.stream().anyMatch(d -> d.is(Identifier.fromNamespaceAndPath("perfdash", "quick_actions"))))
                .orElse(false);
        if (!inMenu) throw new IllegalStateException("dashboard dialog is missing from the Quick Actions menu");

        List<Packet<?>> packets = new ArrayList<>();
        packets.addAll(Sidebar.showPackets(panel, title));
        packets.addAll(Sidebar.updatePackets(panel.subList(0, Math.max(1, panel.size() - 3)), panel.size(), title));
        packets.addAll(Sidebar.hidePackets(null));

        int scores = 0;
        for (Packet<?> packet : packets) {
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), server.registryAccess());
            Object back;
            switch (packet) {
                case ClientboundSetObjectivePacket p -> {
                    ClientboundSetObjectivePacket.STREAM_CODEC.encode(buf, p);
                    ClientboundSetObjectivePacket d = ClientboundSetObjectivePacket.STREAM_CODEC.decode(buf);
                    if (!d.getObjectiveName().equals(p.getObjectiveName()) || d.getMethod() != p.getMethod()) {
                        throw new IllegalStateException("objective packet changed in round trip");
                    }
                    back = d;
                }
                case ClientboundSetDisplayObjectivePacket p -> {
                    ClientboundSetDisplayObjectivePacket.STREAM_CODEC.encode((FriendlyByteBuf) buf, p);
                    back = ClientboundSetDisplayObjectivePacket.STREAM_CODEC.decode(buf);
                }
                case ClientboundSetScorePacket p -> {
                    ClientboundSetScorePacket.STREAM_CODEC.encode(buf, p);
                    ClientboundSetScorePacket d = ClientboundSetScorePacket.STREAM_CODEC.decode(buf);
                    if (!d.equals(p)) throw new IllegalStateException("score packet changed in round trip: " + p);
                    scores++;
                    back = d;
                }
                case ClientboundResetScorePacket p -> {
                    ClientboundResetScorePacket.STREAM_CODEC.encode((FriendlyByteBuf) buf, p);
                    back = ClientboundResetScorePacket.STREAM_CODEC.decode(buf);
                }
                default -> throw new IllegalStateException("unexpected packet " + packet);
            }
            if (back == null || buf.readableBytes() != 0) {
                throw new IllegalStateException("codec left " + buf.readableBytes() + " bytes for " + packet);
            }
            buf.release();
        }
        try {
            HistoryTest.run();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        int commands = 0;
        int largest = 0;
        List<Page> all = new ArrayList<>(pages);
        all.addAll(settings);
        for (Page page : all) {
            if (page.widest() > Page.WIDTH) throw new IllegalStateException("a line is too long: " + page.toText());
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), server.registryAccess());
            Dialog dialog = page.toDialog();
            ClientboundShowDialogPacket.STREAM_CODEC.encode(buf, new ClientboundShowDialogPacket(Holder.direct(dialog)));
            largest = Math.max(largest, buf.readableBytes());
            Dialog back = ClientboundShowDialogPacket.STREAM_CODEC.decode(buf).dialog().value();
            buf.release();
            // Compared as data, because a command template has no equals().
            if (!data(server, back).equals(data(server, dialog))) throw new IllegalStateException("page changed in round trip: " + dialog.common().title().getString());
            for (String command : commands(back)) {
                checkCommand(server, command);
                commands++;
            }
        }
        return "perfdash selftest OK: " + packets.size() + " sidebar packets (" + scores + " lines) and " + all.size()
                + " pages (" + commands + " commands, largest " + largest / 1024 + " KiB) round-tripped, history OK";
    }

    private static Tag data(MinecraftServer server, Dialog dialog) {
        return Dialog.DIRECT_CODEC.encodeStart(server.registryAccess().createSerializationContext(NbtOps.INSTANCE), dialog).getOrThrow();
    }

    private static List<String> commands(Dialog dialog) {
        List<String> out = new ArrayList<>();
        if (dialog instanceof MultiActionDialog multi) {
            List<ActionButton> buttons = new ArrayList<>(multi.actions());
            multi.exitAction().ifPresent(buttons::add);
            for (ActionButton button : buttons) {
                if (button.action().orElse(null) instanceof StaticAction(ClickEvent.RunCommand(String command))) out.add(command);
                // What the client makes of it when the slider stands at 5.
                if (button.action().orElse(null) instanceof CommandTemplate(ParsedTemplate template)) out.add(template.instantiate(Map.of("value", "5")));
            }
        }
        for (DialogBody body : dialog.common().body()) {
            if (body instanceof PlainMessage message) collect(message.contents(), out);
        }
        return out;
    }

    private static void collect(Component component, List<String> out) {
        if (component.getStyle().getClickEvent() instanceof ClickEvent.RunCommand(String command)) out.add(command);
        component.getSiblings().forEach(child -> collect(child, out));
    }

    private static void checkCommand(MinecraftServer server, String command) {
        CommandSourceStack nobody = server.createCommandSourceStack().withPermission(PermissionSet.NO_PERMISSIONS);
        ParseResults<CommandSourceStack> parsed = server.getCommands().getDispatcher().parse(Commands.trimOptionalPrefix(command), nobody);
        if (parsed.getReader().canRead() || !parsed.getExceptions().isEmpty() || parsed.getContext().getLastChild().getCommand() == null) {
            throw new IllegalStateException("page links to a command that does not work without permissions: " + command);
        }
    }
}
