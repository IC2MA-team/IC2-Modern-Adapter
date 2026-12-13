package com.shipovskijkorp.ic2modernadapter.resource;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;

/** Dependency-free checks, also called from the normal JUnit suite. No original data is bundled. */
public final class ArchiveSecurityChecks {
    private static final String ROOT = "assets/ic2/";
    private static final byte[] JSON = utf8("{}");
    private static final String MARKER = "blockstates/te.json";
    private static final byte[] ONE = {1};

    static void verifiesExactSizeAndHash() throws Exception {
        expectIo("size", () -> OriginalIc2Archive.verifySnapshot(new byte[8]));
        byte[] wrong = new byte[OriginalIc2Archive.ARCHIVE_BYTES];
        expectIo("SHA-256 mismatch", () -> OriginalIc2Archive.verifySnapshot(wrong));
        withTemp(game -> {
            Path dir = Files.createDirectory(game.resolve(OriginalIc2Locator.ORIGINAL_DIRECTORY));
            // Marker-only ZIP with the right filename is not an authenticated input.
            Files.write(dir.resolve(OriginalIc2Archive.FILE_NAME), zip(minimum()));
            expectIo("Wrong archive size", () -> OriginalIc2Locator.open(game, RuntimePackDomain.CLIENT));
            // Even a spoofed file of the correct length cannot reach the ZIP parser.
            byte[] mock = zip(minimum());
            System.arraycopy(mock, 0, wrong, 0, mock.length);
            Files.write(dir.resolve(OriginalIc2Archive.FILE_NAME), wrong);
            expectIo("SHA-256 mismatch", () -> OriginalIc2Locator.open(game, RuntimePackDomain.CLIENT));
        });
    }

    static void preservesDataOnlyBoundary() throws Exception {
        Map<String, byte[]> entries = minimum();
        entries.put("ic2/core/Original.class", ONE);
        entries.put("META-INF/MANIFEST.MF", utf8("Manifest-Version: 1.0\n"));
        entries.put("assets/other/models/test.json", JSON);
        entries.put(ROOT + "models/block/personal/personal_chest (copy).json", JSON);
        entries.put(ROOT + "textures/gui/GuiNuke.png", png());
        Map<String, byte[]> assets = ArchiveResourceReader.read(zip(entries));
        check(assets.size() == minimum().size() + 2, "Only resource entries may be exposed");
        check(assets.containsKey("textures/gui/GuiNuke.png"), "Legacy mixed-case name lost");
        check(Arrays.equals(assets.get(MARKER), JSON), "Asset bytes changed");
        entries.put(ROOT + "models/code.class", ONE);
        expectIo("Unsupported IC2 asset type", () -> ArchiveResourceReader.read(zip(entries)));
    }

    static void rejectsUnsafePathsAndDuplicateEntries() throws Exception {
        for (String path : List.of("/outside.png", "../outside.png", "foo/../outside.png", "foo/./x",
                "foo//x", "C:/outside.png", "foo\\outside.png", "foo/", "foo/\nbar")) {
            expectIllegal(() -> ArchiveResourceReader.requireRelativePath(path));
        }
        Map<String, byte[]> entries = minimum();
        entries.put(ROOT + "models/../evil.json", JSON);
        expectIo("Unsafe ZIP entry path", () -> ArchiveResourceReader.read(zip(entries)));
        entries.remove(ROOT + "models/../evil.json");
        entries.put(ROOT + "models/a.json", JSON);
        entries.put(ROOT + "models/A.json", JSON);
        expectIo("Duplicate or case-colliding", () -> ArchiveResourceReader.read(zip(entries)));
        entries.remove(ROOT + "models/A.json");
        entries.put(ROOT + "models/b.json", JSON);
        byte[] duplicate = zip(entries);
        replaceAll(duplicate, utf8(ROOT + "models/b.json"), utf8(ROOT + "models/a.json"));
        expectIo("Duplicate or case-colliding", () -> ArchiveResourceReader.read(duplicate));
        check(!CompiledIc2ResourcePack.isValidResourcePath("models/../bad.json"), "Output traversal allowed");
        check(!CompiledIc2ResourcePack.isValidResourcePath("/models/test.json"), "Absolute output path allowed");
        check(!CompiledIc2ResourcePack.isValidResourcePath("models//test.json"), "Empty output component allowed");
        check(CompiledIc2ResourcePack.isValidResourcePath("models/block/test.json"), "Valid output rejected");
    }

    static void boundsEveryEntryIncludingUnexposedEntries() throws Exception {
        Map<String, byte[]> entries = minimum();
        entries.put("ic2/oversized.class", new byte[ArchiveResourceReader.MAX_ENTRY_BYTES + 1]);
        expectIo("limit", () -> ArchiveResourceReader.read(zip(entries)));
        entries.remove("ic2/oversized.class");
        entries.put(ROOT + "models/oversized.json", new byte[256 * 1024 + 1]);
        expectIo("limit", () -> ArchiveResourceReader.read(zip(entries)));
    }

    static void boundsTotalExpansionAndRetainedAssets() throws Exception {
        Map<String, byte[]> expansion = minimum();
        byte[] payload = new byte[ArchiveResourceReader.MAX_ENTRY_BYTES];
        for (int i = 0; i < ArchiveResourceReader.MAX_EXPANDED_BYTES / payload.length + 1; i++) {
            expansion.put("ic2/padding" + i + ".class", payload);
        }
        expectIo("ZIP expansion limit", () -> ArchiveResourceReader.read(zip(expansion)));
        Map<String, byte[]> retained = minimum();
        byte[] text = new byte[256 * 1024];
        Arrays.fill(text, (byte) 'x');
        for (int i = 0; i < ArchiveResourceReader.MAX_RETAINED_BYTES / text.length + 1; i++) {
            retained.put(ROOT + "config/padding" + i + ".ini", text);
        }
        expectIo("asset memory budget", () -> ArchiveResourceReader.read(zip(retained)));
    }

    static void boundsEntryCount() throws Exception {
        Map<String, byte[]> entries = minimum();
        for (int i = 0; i <= ArchiveResourceReader.MAX_ENTRIES; i++) entries.put("ic2/entry" + i, new byte[0]);
        expectIo("Too many ZIP entries", () -> ArchiveResourceReader.read(zip(entries)));
    }

    static void validatesResourceFormats() throws Exception {
        ArchiveResourceValidation.validate("models/valid.json", utf8("{\"a\":[true,false,null,-1.2e+3,{}],\"s\":\"a\\\"b\"}"));
        for (String json : List.of("[]", "{\"a\":01}", "{\"a\":}", "{\"a\":true,}", "{}{}",
                "{\"a\":\"\\x\"}", "{\"a\":\"\\u00gg\"}", "{\"a\":NaN}", "{\"a\":1.}", "{\"a\":1e}")) {
            expectIo("JSON", () -> ArchiveResourceValidation.validate("models/test.json", utf8(json)));
        }
        expectIo("complexity", () -> ArchiveResourceValidation.validate("models/deep.json",
                utf8("{\"a\":" + "[".repeat(ArchiveResourceValidation.MAX_JSON_DEPTH + 3)
                        + "0" + "]".repeat(ArchiveResourceValidation.MAX_JSON_DEPTH + 3) + "}")));
        expectIo("limit", () -> ArchiveResourceValidation.validate("models/wide.json", utf8("{\"a\":[" + "0,".repeat(33000) + "0]}")));
        expectIo("Invalid IC2 resource", () -> ArchiveResourceValidation.validate("lang_ic2/test.properties", new byte[] {(byte) 0xC0, (byte) 0xAF}));
        expectIo("NUL", () -> ArchiveResourceValidation.validate("config/test.ini", new byte[] {0}));
        byte[] valid = png();
        ArchiveResourceValidation.validate("textures/test.png", valid);
        byte[] oversized = valid.clone();
        ByteBuffer.wrap(oversized).putInt(16, 100000);
        expectIo("PNG dimensions", () -> ArchiveResourceValidation.validate("textures/huge.png", oversized));
        expectIo("PNG", () -> ArchiveResourceValidation.validate("textures/truncated.png", Arrays.copyOf(valid, 33)));
        expectIo("PNG", () -> ArchiveResourceValidation.validate("textures/invalid.png", new byte[33]));
        expectIo("Ogg", () -> ArchiveResourceValidation.validate("sounds/invalid.ogg", new byte[27]));
    }

    static void rejectsCorruptZipAndMissingMandatoryResources() throws Exception {
        Map<String, byte[]> entries = minimum();
        entries.remove(ROOT + MARKER);
        expectIo("missing required", () -> ArchiveResourceReader.read(zip(entries)));
        byte[] corrupt = storedZip(minimum());
        // First local entry is STORED, so altering its payload causes CRC failure.
        int nameLen = Byte.toUnsignedInt(corrupt[26]) | Byte.toUnsignedInt(corrupt[27]) << 8;
        int extraLen = Byte.toUnsignedInt(corrupt[28]) | Byte.toUnsignedInt(corrupt[29]) << 8;
        corrupt[30 + nameLen + extraLen] ^= 1;
        expectIo("CRC", () -> ArchiveResourceReader.read(corrupt));
    }

    static void rejectsWrongLocationsAndLimitsDiscovery() throws Exception {
        withTemp(game -> {
            // No scans of mods, nested directories or other game instances.
            Path mods = Files.createDirectory(game.resolve("mods"));
            Files.write(mods.resolve(OriginalIc2Archive.FILE_NAME), zip(minimum()));
            expectIo("not in mods/", () -> OriginalIc2Locator.open(game, RuntimePackDomain.CLIENT));
            Path dir = game.resolve(OriginalIc2Locator.ORIGINAL_DIRECTORY);
            Path child = Files.createDirectory(dir.resolve("nested"));
            Files.write(child.resolve(OriginalIc2Archive.FILE_NAME), zip(minimum()));
            expectIo("requires the original", () -> OriginalIc2Locator.open(game, RuntimePackDomain.CLIENT));
            for (int i = 0; i < 17; i++) Files.createFile(dir.resolve("candidate" + i + ".jar"));
            expectIo("Too many archive candidates", () -> OriginalIc2Locator.open(game, RuntimePackDomain.CLIENT));
            try (var files = Files.list(dir)) {
                for (Path p : files.filter(p -> p.getFileName().toString().endsWith(".jar")).toList()) Files.delete(p);
            }
            for (int i = 0; i < 257; i++) Files.createFile(dir.resolve("entry" + i + ".txt"));
            expectIo("Too many entries", () -> OriginalIc2Locator.open(game, RuntimePackDomain.CLIENT));
        });
    }

    /** Returns false on systems where the current user cannot create symbolic links. */
    static boolean rejectsSymbolicLinks() throws Exception {
        final boolean[] tested = {false};
        withTemp(root -> {
            Path game = Files.createDirectory(root.resolve("game"));
            Path outside = Files.createDirectory(root.resolve("outside"));
            Path target = Files.write(outside.resolve(OriginalIc2Archive.FILE_NAME), zip(minimum()));
            Path dir = game.resolve(OriginalIc2Locator.ORIGINAL_DIRECTORY);
            try {
                Files.createSymbolicLink(dir, outside);
            } catch (IOException | UnsupportedOperationException | SecurityException unavailable) {
                return;
            }
            expectIo("real directory", () -> OriginalIc2Locator.open(game, RuntimePackDomain.CLIENT));
            Files.delete(dir);
            Files.createDirectory(dir);
            Files.createSymbolicLink(dir.resolve(OriginalIc2Archive.FILE_NAME), target);
            expectIo("links are not supported", () -> OriginalIc2Locator.open(game, RuntimePackDomain.CLIENT));
            tested[0] = true;
        });
        return tested[0];
    }

    static void verifiesSuppliedReference(Path reference) throws Exception {
        withTemp(game -> {
            Path dir = Files.createDirectory(game.resolve(OriginalIc2Locator.ORIGINAL_DIRECTORY));
            Path mods = Files.createDirectory(game.resolve("mods"));
            Path nested = Files.createDirectory(dir.resolve("nested"));
            Files.copy(reference, mods.resolve(OriginalIc2Archive.FILE_NAME));
            Files.copy(reference, nested.resolve(OriginalIc2Archive.FILE_NAME));
            expectIo("requires the original", () -> OriginalIc2Locator.open(game, RuntimePackDomain.CLIENT));
            // Preserve acceptance of a renamed byte-identical archive, not a repacked ZIP.
            Path local = Files.copy(reference, dir.resolve("renamed.zip"));
            Path preferred = Files.copy(reference, dir.resolve(OriginalIc2Archive.FILE_NAME));
            try (OriginalIc2Archive archive = OriginalIc2Locator.open(game, RuntimePackDomain.CLIENT); ZipFile previousReader = new ZipFile(reference.toFile())) {
                check(archive.path().equals(preferred.toRealPath()), "Canonical filename not preferred");
                Map<String,byte[]> auditAssets = ArchiveResourceReader.read(Files.readAllBytes(reference));
                int count = 0, selectedCount = 0;
                long size = 0;
                for (var it = previousReader.entries(); it.hasMoreElements();) {
                    var entry = it.nextElement();
                    if (entry.isDirectory() || !entry.getName().startsWith(ROOT)) continue;
                    String path = entry.getName().substring(ROOT.length());
                    byte[] expected;
                    try (var stream = previousReader.getInputStream(entry)) { expected = stream.readAllBytes(); }
                    check(Arrays.equals(auditAssets.get(path), expected), "Audit reader parity failed: " + path);
                    if (RuntimeResourceManifest.acceptsInput(RuntimePackDomain.CLIENT, path)) {
                        check(Arrays.equals(archive.readAsset(path), expected), "Scoped reader parity failed: " + path);
                        selectedCount++;
                    } else check(!archive.hasAsset(path), "Unexpected client input: " + path);
                    count++;
                    size += expected.length;
                }
                check(count == auditAssets.size() && count == 2772 && selectedCount == archive.listAssets().size(), "Unexpected asset count");
                check(size == 3243760, "Unexpected expanded asset size");
                byte[] original = archive.readAsset(MARKER);
                byte[] copy = archive.readAsset(MARKER);
                copy[0] ^= 1;
                check(Arrays.equals(original, archive.readAsset(MARKER)), "Caller mutated verified input");
                byte[] modified = Files.readAllBytes(preferred);
                modified[modified.length / 2] ^= 1;
                Files.delete(preferred);
                Files.write(preferred, modified);
                check(Arrays.equals(original, archive.readAsset(MARKER)), "Reader reopened replaced source");
                System.out.println("Reference parity: " + count + " entries, " + size + " bytes; all match previous reader");
            }
            try (OriginalIc2Archive fallback = OriginalIc2Locator.open(game, RuntimePackDomain.CLIENT)) {
                check(fallback.path().equals(local.toRealPath()), "Valid renamed archive was not selected");
            }
            Files.delete(local);
            expectIo("SHA-256 mismatch", () -> OriginalIc2Locator.open(game, RuntimePackDomain.CLIENT));
        });
    }

    public static void main(String[] args) throws Exception {
        List<NamedCheck> checks = List.of(
                new NamedCheck("Exact size and SHA-256", ArchiveSecurityChecks::verifiesExactSizeAndHash),
                new NamedCheck("Data-only import boundary", ArchiveSecurityChecks::preservesDataOnlyBoundary),
                new NamedCheck("Unsafe paths and duplicate entries", ArchiveSecurityChecks::rejectsUnsafePathsAndDuplicateEntries),
                new NamedCheck("Per-entry expansion bounds", ArchiveSecurityChecks::boundsEveryEntryIncludingUnexposedEntries),
                new NamedCheck("Total expansion and retained-memory bounds", ArchiveSecurityChecks::boundsTotalExpansionAndRetainedAssets),
                new NamedCheck("ZIP entry count", ArchiveSecurityChecks::boundsEntryCount),
                new NamedCheck("Resource syntax and dimensions", ArchiveSecurityChecks::validatesResourceFormats),
                new NamedCheck("CRC and required entries", ArchiveSecurityChecks::rejectsCorruptZipAndMissingMandatoryResources),
                new NamedCheck("Discovery scope and candidate limits", ArchiveSecurityChecks::rejectsWrongLocationsAndLimitsDiscovery));
        for (NamedCheck check : checks) {
            check.test.run();
            System.out.println("PASS: " + check.name);
        }
        System.out.println((rejectsSymbolicLinks() ? "PASS" : "SKIP") + ": directory and file symbolic links");
        if (args.length > 0) {
            verifiesSuppliedReference(Path.of(args[0]));
            System.out.println("PASS: reference parity, immutable snapshot, candidate selection");
        } else {
            System.out.println("SKIP: reference parity (supply a local original JAR path)");
        }
    }

    private static Map<String, byte[]> minimum() {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put(ROOT + MARKER, JSON);
        for (String path : List.of("lang_ic2/en_us.properties", "config/shaped_recipes.ini", "config/shapeless_recipes.ini", "config/furnace.ini")) {
            entries.put(ROOT + path, utf8("test=value\n"));
        }
        return entries;
    }

    private static byte[] utf8(String value) { return value.getBytes(StandardCharsets.UTF_8); }
    private static byte[] png() throws IOException {
        var out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB), "png", out);
        return out.toByteArray();
    }
    private static byte[] zip(Map<String, byte[]> entries) throws IOException { return makeZip(entries, false); }
    private static byte[] storedZip(Map<String, byte[]> entries) throws IOException { return makeZip(entries, true); }
    private static byte[] makeZip(Map<String, byte[]> entries, boolean stored) throws IOException {
        var out = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            for (var item : entries.entrySet()) {
                ZipEntry entry = new ZipEntry(item.getKey());
                byte[] data = item.getValue();
                if (stored) {
                    CRC32 crc = new CRC32(); crc.update(data);
                    entry.setMethod(ZipEntry.STORED); entry.setSize(data.length); entry.setCrc(crc.getValue());
                }
                zip.putNextEntry(entry); zip.write(data); zip.closeEntry();
            }
        }
        return out.toByteArray();
    }
    private static void replaceAll(byte[] bytes, byte[] from, byte[] to) {
        check(from.length == to.length, "Fixture names must be same length");
        int replacements = 0;
        for (int i = 0; i <= bytes.length - from.length; i++) {
            boolean matches = true;
            for (int j = 0; j < from.length; j++) if (bytes[i + j] != from[j]) { matches = false; break; }
            if (matches) { System.arraycopy(to, 0, bytes, i, to.length); replacements++; i += from.length - 1; }
        }
        check(replacements == 2, "Expected local and central entry names");
    }
    private static void withTemp(PathCheck task) throws Exception {
        Path temp = Files.createTempDirectory("ic2ma-archive-check-");
        try { task.run(temp); }
        finally {
            try (var paths = Files.walk(temp)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            }
        }
    }
    private static void expectIo(String message, Check task) throws Exception {
        try { task.run(); } catch (IOException expected) {
            check(expected.getMessage().contains(message), "Expected '" + message + "', got: " + expected);
            return;
        }
        throw new AssertionError("Expected IOException containing " + message);
    }
    private static void expectIllegal(Check task) throws Exception {
        try { task.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Expected IllegalArgumentException");
    }
    private static void check(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
    @FunctionalInterface private interface Check { void run() throws Exception; }
    @FunctionalInterface private interface PathCheck { void run(Path path) throws Exception; }
    private record NamedCheck(String name, Check test) {}
    private ArchiveSecurityChecks() {}
}
