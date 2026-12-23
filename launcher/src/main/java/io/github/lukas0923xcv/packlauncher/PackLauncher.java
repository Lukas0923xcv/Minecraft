package io.github.lukas0923xcv.packlauncher;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import mjson.Json;
import net.fabricmc.installer.ServerLauncher;

/**
 * Main class of server.jar. Crafty's "Update" button can only replace one file, so server.jar
 * carries the whole pack: this class brings mods/ and config/ up to date with the pack inside the
 * jar and then hands over to the normal Fabric server launcher in the same JVM.
 *
 * This happens only on the first start after server.jar changed. Later starts change nothing, so a
 * mod removed or added by hand stays that way until the next update.
 *
 * Rules (the world and all other files are never touched):
 *   mods/      pack mods are installed or replaced; other builds of a pack mod, and mods an earlier
 *              pack shipped but this one doesn't, are moved to pack/old-mods/. Other mods stay.
 *   config/    a file is replaced only if it still is exactly what the previous pack shipped.
 *              Otherwise it is kept, and a changed default is put in pack/new-config/.
 *   server.properties, eula.txt    written only if missing.
 */
public final class PackLauncher {
    /** Written by build.py: "# tag" and one "sha256 TAB mod id or - TAB path" line per file. */
    private static final String INDEX = "/pack/index.txt";
    private static final Path STATE = Path.of("pack", "installed.txt");
    private static final Path OLD_MODS = Path.of("pack", "old-mods");
    private static final Path NEW_CONFIG = Path.of("pack", "new-config");

    private record Entry(String sha256, String modId, String path) {}

    private record Index(String tag, Map<String, Entry> entries) {}

    private PackLauncher() {}

    public static void main(String[] args) throws Throwable {
        try {
            install();
        } catch (Exception e) {
            // Starting with half-replaced mods could damage the world, so stop here instead.
            System.err.println("[pack] Update failed, server NOT started: " + e);
            System.err.println("[pack] Fix the cause (disk space, file permissions) and press Start again.");
            System.exit(1);
        }
        ServerLauncher.main(args);
    }

    private static void install() throws Exception {
        String indexText = new String(resource(INDEX), StandardCharsets.UTF_8);
        Index pack = parse(indexText);
        Index previous = Files.exists(STATE) ? parse(Files.readString(STATE)) : new Index(null, Map.of());
        if (pack.equals(previous)) {
            log("Pack " + pack.tag + " is installed");
            return;
        }

        // Read and check everything first, so a damaged download changes nothing on disk.
        Map<String, byte[]> contents = new LinkedHashMap<>();
        for (Entry e : pack.entries.values()) {
            byte[] data = resource("/pack/files/" + e.path);
            if (!sha256(data).equals(e.sha256)) throw new IOException("damaged server.jar: " + e.path);
            contents.put(e.path, data);
        }

        for (Entry e : pack.entries.values()) {
            if (e.path.startsWith("mods/")) installFile(e, contents.get(e.path));
        }
        removeOldMods(pack, previous);
        for (Entry e : pack.entries.values()) {
            if (!e.path.startsWith("mods/")) installSettings(e, contents.get(e.path), previous);
        }

        // Last, so an interrupted update runs again on the next start.
        writeAtomically(STATE, indexText.getBytes(StandardCharsets.UTF_8));
        log(previous.tag == null ? "Installed pack " + pack.tag : "Updated pack " + previous.tag + " -> " + pack.tag);
    }

    private static void installFile(Entry e, byte[] data) throws Exception {
        Path target = Path.of(e.path);
        if (Files.exists(target) && sha256(Files.readAllBytes(target)).equals(e.sha256)) return;
        writeAtomically(target, data);
        log("installed " + e.path);
    }

    private static void removeOldMods(Index pack, Index previous) throws IOException {
        Set<String> packIds = new HashSet<>();
        for (Entry e : pack.entries.values()) packIds.add(e.modId);

        List<Path> old = new ArrayList<>();
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(Path.of("mods"), "*.jar")) {
            for (Path jar : jars) {
                String path = "mods/" + jar.getFileName();
                if (pack.entries.containsKey(path)) continue;
                String id = modId(jar);
                if (previous.entries.containsKey(path) || (id != null && packIds.contains(id))) old.add(jar);
            }
        }
        for (Path jar : old) {
            Files.createDirectories(OLD_MODS);
            Files.move(jar, OLD_MODS.resolve(jar.getFileName()), StandardCopyOption.REPLACE_EXISTING);
            log("moved " + jar + " to " + OLD_MODS);
        }
    }

    private static void installSettings(Entry e, byte[] data, Index previous) throws Exception {
        Path target = Path.of(e.path);
        if (!Files.exists(target)) {
            writeAtomically(target, data);
            log("created " + e.path);
            return;
        }
        Entry before = previous.entries.get(e.path);
        // Without a previous index (first start after the zip install) the old default is unknown.
        if (!e.path.startsWith("config/") || before == null || before.sha256.equals(e.sha256)) return;
        String current = sha256(Files.readAllBytes(target));
        if (current.equals(e.sha256)) return;
        if (current.equals(before.sha256)) {
            writeAtomically(target, data);
            log("updated " + e.path);
        } else {
            Path copy = NEW_CONFIG.resolve(e.path.substring("config/".length()));
            writeAtomically(copy, data);
            log("kept your " + e.path + "; the new default is in " + copy);
        }
    }

    /** The id in a jar's fabric.mod.json, or null if it isn't a readable Fabric mod. */
    private static String modId(Path jar) {
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            ZipEntry entry = zip.getEntry("fabric.mod.json");
            if (entry == null) return null;
            try (InputStream in = zip.getInputStream(entry)) {
                return Json.read(new String(in.readAllBytes(), StandardCharsets.UTF_8)).at("id").asString();
            }
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static Index parse(String text) {
        String tag = null;
        Map<String, Entry> entries = new LinkedHashMap<>();
        for (String line : text.split("\n")) {
            if (line.startsWith("# ")) {
                tag = line.substring(2).strip();
            } else if (!line.isBlank()) {
                String[] f = line.split("\t", 3);
                entries.put(f[2], new Entry(f[0], f[1], f[2]));
            }
        }
        return new Index(tag, entries);
    }

    private static byte[] resource(String name) throws IOException {
        try (InputStream in = PackLauncher.class.getResourceAsStream(name)) {
            if (in == null) throw new IOException("missing in server.jar: " + name);
            return in.readAllBytes();
        }
    }

    /** Never leaves a half-written file under the real name. */
    private static void writeAtomically(Path target, byte[] data) throws IOException {
        if (target.getParent() != null) Files.createDirectories(target.getParent());
        Path tmp = target.resolveSibling(target.getFileName() + ".tmp");
        Files.write(tmp, data);
        try {
            Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static String sha256(byte[] data) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
    }

    private static void log(String message) {
        System.out.println("[pack] " + message);
    }
}
