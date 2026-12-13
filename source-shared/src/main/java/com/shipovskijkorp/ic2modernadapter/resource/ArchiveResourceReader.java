package com.shipovskijkorp.ic2modernadapter.resource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Bounded reader for an already verified snapshot. No filesystem, class loading or extraction. */
final class ArchiveResourceReader {
    private static final String ROOT = "assets/ic2/";
    static final int MAX_ENTRIES = 8192;
    static final int MAX_ENTRY_BYTES = 1024 * 1024;
    static final int MAX_EXPANDED_BYTES = 24 * 1024 * 1024;
    static final int MAX_RETAINED_BYTES = 8 * 1024 * 1024;
    static final int MAX_PATH_LENGTH = 256;
    private static final int MAX_TEXT_BYTES = 256 * 1024;
    private static final int MAX_PNG_BYTES = 256 * 1024;
    private static final Set<String> REQUIRED_ASSETS = Set.of("blockstates/te.json", "lang_ic2/en_us.properties",
            "config/shaped_recipes.ini", "config/shapeless_recipes.ini", "config/furnace.ini");

    // Full data scan retained for the stage-4 audit fixtures only.
    static Map<String, byte[]> read(byte[] snapshot) throws IOException {
        return read(snapshot, path -> true, REQUIRED_ASSETS);
    }

    static Map<String, byte[]> read(byte[] snapshot, RuntimePackDomain domain) throws IOException {
        java.util.Objects.requireNonNull(domain);
        return read(snapshot, path -> RuntimeResourceManifest.acceptsInput(domain, path),
                RuntimeResourceManifest.requiredInputs(domain));
    }

    private static Map<String, byte[]> read(byte[] snapshot, Predicate<String> selection,
            Set<String> required) throws IOException {
        Map<String, byte[]> assets = new LinkedHashMap<>();
        Set<String> seen = new HashSet<>();
        byte[] buffer = new byte[8192];
        long expanded = 0, retained = 0;
        int entries = 0;
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(snapshot))) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null;) {
                if (++entries > MAX_ENTRIES) throw new IOException("Too many ZIP entries");
                String name = entry.getName();
                String path = entry.isDirectory() ? name.substring(0, name.length() - 1) : name;
                try {
                    requireRelativePath(path);
                } catch (IllegalArgumentException unsafe) {
                    throw new IOException("Unsafe ZIP entry path", unsafe);
                }
                if (!seen.add(path.toLowerCase(Locale.ROOT))) throw new IOException("Duplicate or case-colliding ZIP entry: " + path);
                boolean inAssetTree = !entry.isDirectory() && name.startsWith(ROOT);
                String relative = inAssetTree ? name.substring(ROOT.length()) : null;
                int limit = inAssetTree ? assetLimit(relative) : MAX_ENTRY_BYTES;
                boolean asset = inAssetTree && selection.test(relative);
                if (entry.isDirectory()) limit = 0;
                if (entry.getSize() > limit) throw new IOException("ZIP entry exceeds size limit: " + name);
                // Non-assets are drained into a fixed scratch buffer for CRC verification but
                // never retained, parsed as class files, exposed or passed to the game.
                ByteArrayOutputStream data = asset ? new ByteArrayOutputStream() : null;
                int size = 0;
                for (int n; (n = zip.read(buffer)) != -1;) {
                    size += n;
                    expanded += n;
                    if (size > limit || expanded > MAX_EXPANDED_BYTES) {
                        throw new IOException("ZIP expansion limit exceeded: " + name);
                    }
                    if (asset) {
                        retained += n;
                        if (retained > MAX_RETAINED_BYTES) throw new IOException("IC2 asset memory budget exceeded");
                        data.write(buffer, 0, n);
                    }
                }
                // Fully reading the entry checks its CRC and expanded size (also for data descriptors).
                zip.closeEntry();
                if (asset) {
                    byte[] bytes = data.toByteArray();
                    ArchiveResourceValidation.validate(relative, bytes);
                    assets.put(relative, bytes);
                }
            }
        }
        if (!assets.keySet().containsAll(required)) {
            throw new IOException("Reference IC2 archive is missing required resource/recipe entries");
        }
        return assets;
    }

    // The full reference tree is bounded even when an entry is not retained by the consumer policy.
    private static int assetLimit(String path) throws IOException {
        requireRelativePath(path);
        if (path.startsWith("textures/")) {
            if (path.endsWith(".png")) return MAX_PNG_BYTES;
            if (path.endsWith(".png.mcmeta")) return MAX_TEXT_BYTES;
        }
        if ((path.startsWith("models/") || path.startsWith("blockstates/") || path.startsWith("loot_tables/")
                || path.startsWith("lang/") || path.equals("sounds.json")) && path.endsWith(".json")) return MAX_TEXT_BYTES;
        if (path.startsWith("lang_ic2/") && path.endsWith(".properties")) return MAX_TEXT_BYTES;
        if (path.startsWith("config/") && path.endsWith(".ini")) return MAX_TEXT_BYTES;
        if (path.startsWith("guidef/") && path.endsWith(".xml")) return MAX_TEXT_BYTES;
        if (path.startsWith("sounds/") && path.toLowerCase(Locale.ROOT).endsWith(".ogg")) return MAX_ENTRY_BYTES;
        throw new IOException("Unsupported IC2 asset type: " + path);
    }

    static void requireRelativePath(String path) {
        if (path == null || path.isEmpty() || path.length() > MAX_PATH_LENGTH) {
            throw new IllegalArgumentException("Empty or oversized archive path");
        }
        for (int i = 0; i < path.length(); i++) {
            char c = path.charAt(i);
            // Spaces and mixed case occur in the pinned legacy archive. The modern pack
            // performs its own stricter ResourceLocation filtering before publication.
            if (c < 32 || c > 126 || c == '\\' || c == ':') {
                throw new IllegalArgumentException("Invalid character in archive path");
            }
        }
        for (String part : path.split("/", -1)) {
            if (part.isEmpty() || part.equals(".") || part.equals("..")) {
                throw new IllegalArgumentException("Absolute, empty or traversal archive path component");
            }
        }
    }

    private ArchiveResourceReader() {}
}
