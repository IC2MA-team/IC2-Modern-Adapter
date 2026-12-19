package com.shipovskijkorp.ic2modernadapter.resource;

import com.shipovskijkorp.ic2modernadapter.recipe.RecipeLoadTracker;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;

/** Synthetic boundary checks; the optional reference is read locally and never extracted. */
public final class RuntimeIsolationChecks {
    private static final String CLIENT = "models/item/test.json";
    private static final String SERVER = "recipes/ic2ma_original/test.json";
    private static final byte[] JSON = {123, 125};

    static void separatesInputDomains() throws Exception {
        Map<String, byte[]> source = new LinkedHashMap<>();
        for (var domain : RuntimePackDomain.values()) {
            for (String path : RuntimeResourceManifest.requiredInputs(domain)) source.put(path, JSON);
        }
        source.put(CLIENT, JSON);
        source.put("config/unused.ini", JSON);
        source.put("guidef/unused.xml", JSON);
        source.put("loot_tables/unused.json", new byte[]{1}); // not decoded by either consumer
        source.put("models/item/Invalid.json", JSON);
        byte[] zip = zip(source);
        var client = ArchiveResourceReader.read(zip, RuntimePackDomain.CLIENT);
        var server = ArchiveResourceReader.read(zip, RuntimePackDomain.SERVER_DATA);
        check(client.containsKey(CLIENT), "client model missing");
        check(server.keySet().equals(RuntimeResourceManifest.requiredInputs(RuntimePackDomain.SERVER_DATA)), "server inputs not exact");
        check(client.keySet().stream().noneMatch(server::containsKey), "shared raw input");
        check(client.size() == RuntimeResourceManifest.requiredInputs(RuntimePackDomain.CLIENT).size() + 1, "unexpected client input");
        source.remove("config/macerator.ini");
        byte[] missing = zip(source);
        fails(IOException.class, () -> ArchiveResourceReader.read(missing, RuntimePackDomain.SERVER_DATA));
        ArchiveResourceReader.read(missing, RuntimePackDomain.CLIENT);
    }

    static void rejectsCrossDomainOutputs() throws Exception {
        fails(IllegalArgumentException.class, () -> pack(RuntimePackDomain.CLIENT, SERVER));
        fails(IllegalArgumentException.class, () -> pack(RuntimePackDomain.SERVER_DATA, CLIENT));
        for (String path : List.of("config/test.ini", "guidef/test.xml", "loot_tables/test.json", "models/../item/test.json", "models/item/Test.json")) {
            fails(IllegalArgumentException.class, () -> pack(RuntimePackDomain.CLIENT, path));
        }
        fails(IllegalArgumentException.class, () -> pack(RuntimePackDomain.SERVER_DATA, "recipes/other/test.json"));
        pack(RuntimePackDomain.SERVER_DATA, "recipe/ic2ma_original/test.json");
    }

    static void ownsEveryPublishedByte() throws Exception {
        byte[] original = JSON.clone();
        var input = new LinkedHashMap<String, byte[]>();
        input.put(CLIENT, original);
        var pack = new CompiledIc2ResourcePack(Path.of("reference.jar"), RuntimePackDomain.CLIENT, input);
        original[0] = 0;
        input.clear();
        fails(UnsupportedOperationException.class, () -> pack.paths().clear());
        try (var in = pack.open(CLIENT)) {
            in.transferTo(new OutputStream() {
                @Override public void write(int b) { }
                @Override public void write(byte[] b, int off, int len) { Arrays.fill(b, off, off + len, (byte) 0); }
            });
        }
        try (var in = pack.open(CLIENT)) { check(Arrays.equals(in.readAllBytes(), JSON), "snapshot mutated"); }
        fails(IllegalArgumentException.class, () -> pack.open("missing.json"));
    }

    static void cachesOnlySuccessfulDomainSnapshots() throws Exception {
        var attempts = new AtomicInteger();
        var clients = new AtomicInteger();
        var cache = new RuntimePackCache(() -> { clients.incrementAndGet(); return pack(RuntimePackDomain.CLIENT, CLIENT); }, () -> {
            if (attempts.incrementAndGet() == 1) throw new IOException("synthetic failure");
            return pack(RuntimePackDomain.SERVER_DATA, SERVER);
        });
        fails(IOException.class, () -> cache.get(RuntimePackDomain.SERVER_DATA));
        var executor = Executors.newFixedThreadPool(4);
        try {
            var jobs = java.util.Collections.<Callable<CompiledIc2ResourcePack>>nCopies(32, () -> cache.get(RuntimePackDomain.SERVER_DATA));
            var results = executor.invokeAll(jobs);
            var first = results.get(0).get();
            for (var result : results) check(result.get() == first, "duplicate snapshots");
        } finally { executor.shutdownNow(); }
        check(attempts.get() == 2 && clients.get() == 0, "server compiled client or retried a valid snapshot");
        check(cache.get(RuntimePackDomain.CLIENT) == cache.get(RuntimePackDomain.CLIENT) && clients.get() == 1, "client not cached");
        var wrong = new RuntimePackCache(() -> pack(RuntimePackDomain.SERVER_DATA, SERVER), () -> pack(RuntimePackDomain.SERVER_DATA, SERVER));
        fails(IOException.class, () -> wrong.get(RuntimePackDomain.CLIENT));
    }

    static void onlyClientStartupDefersMissingOrRejectedArchives() throws Exception {
        Path instance = Files.createTempDirectory("ic2ma-startup-");
        Path archive = OriginalIc2Locator.originalDirectory(instance).resolve(OriginalIc2Archive.FILE_NAME);
        try {
            for (boolean invalid : List.of(false, true)) {
                if (invalid) Files.write(archive, new byte[] {1, 2, 3});
                var clientCalls = new AtomicInteger();
                var cache = new RuntimePackCache(() -> {
                    clientCalls.incrementAndGet();
                    try (var ignored = OriginalIc2Locator.open(instance, RuntimePackDomain.CLIENT)) {
                        return pack(RuntimePackDomain.CLIENT, CLIENT);
                    }
                }, () -> {
                    try (var ignored = OriginalIc2Locator.open(instance, RuntimePackDomain.SERVER_DATA)) {
                        return pack(RuntimePackDomain.SERVER_DATA, SERVER);
                    }
                });
                check(!cache.clientStartupBlocked(), "installer opened before startup");
                fails(OriginalIc2Locator.UnavailableArchive.class, () -> cache.get(RuntimePackDomain.SERVER_DATA));
                check(!cache.clientStartupBlocked(), "dedicated server affected the client gate");
                check(cache.getForClientStartup(RuntimePackDomain.CLIENT) == null, "invalid archive published a pack");
                check(cache.clientStartupBlocked(), "missing installer");
                check(cache.getForClientStartup(RuntimePackDomain.CLIENT) == null && clientCalls.get() == 1,
                        "failed client startup did not latch until restart");
                fails(OriginalIc2Locator.UnavailableArchive.class, () -> cache.get(RuntimePackDomain.SERVER_DATA));
            }
        } finally {
            Files.deleteIfExists(archive);
            Files.deleteIfExists(archive.getParent());
            Files.deleteIfExists(instance);
        }
        var good = new RuntimePackCache(() -> pack(RuntimePackDomain.CLIENT, CLIENT),
                () -> pack(RuntimePackDomain.SERVER_DATA, SERVER));
        check(good.getForClientStartup(RuntimePackDomain.CLIENT) == good.get(RuntimePackDomain.CLIENT),
                "valid startup did not install its pack");
        check(!good.clientStartupBlocked(), "valid archive opened the installer");
        var broken = new RuntimePackCache(() -> { throw new IOException("compiler failed"); },
                () -> pack(RuntimePackDomain.SERVER_DATA, SERVER));
        fails(IOException.class, () -> broken.getForClientStartup(RuntimePackDomain.CLIENT));
        check(!broken.clientStartupBlocked(), "generic compilation error masked as missing archive");
    }

    static void stagesRecipeDiagnosticsBeforePublication() throws Exception {
        var previous = RecipeLoadTracker.snapshot();
        try {
            RecipeLoadTracker.clear();
            RecipeLoadTracker.track("old", 1, () -> List.of("old"), s -> s);
            var old = RecipeLoadTracker.snapshot();
            fails(IOException.class, () -> RecipeLoadTracker.prepare(() -> {
                RecipeLoadTracker.track("new", 1, () -> List.of("new"), s -> s);
                throw new IOException("synthetic failure");
            }));
            check(RecipeLoadTracker.snapshot().equals(old), "failed preparation published diagnostics");
            var prepared = RecipeLoadTracker.prepare(() -> RecipeLoadTracker.track("new", 1, () -> List.of("new"), s -> s));
            check(RecipeLoadTracker.snapshot().equals(old), "early publication");
            RecipeLoadTracker.publish(prepared.files());
            check(RecipeLoadTracker.snapshot().size() == 1 && RecipeLoadTracker.snapshot().get(0).file().equals("new"), "publication failed");
        } finally { RecipeLoadTracker.publish(previous); }
    }

    static void convertsPngWithoutDiskCache() throws Exception {
        Path dir = Files.createTempDirectory("ic2ma-png-cache-check-");
        boolean oldUse = ImageIO.getUseCache();
        var oldDir = ImageIO.getCacheDirectory();
        try (var watcher = dir.getFileSystem().newWatchService()) {
            dir.register(watcher, StandardWatchEventKinds.ENTRY_CREATE);
            ImageIO.setUseCache(true);
            ImageIO.setCacheDirectory(dir.toFile());
            var image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            image.setRGB(1, 1, 0x7f123456);
            var decoded = MemoryPngCodec.decode(MemoryPngCodec.encode(image));
            check(decoded.getRGB(1, 1) == image.getRGB(1, 1), "pixel changed");
            check(ImageIO.getUseCache() && dir.toFile().equals(ImageIO.getCacheDirectory()), "global ImageIO cache mutated");
            check(watcher.poll() == null, "disk cache file was created");
            try (var files = Files.list(dir)) { check(files.findAny().isEmpty(), "cache directory not empty"); }
        } finally {
            ImageIO.setCacheDirectory(oldDir);
            ImageIO.setUseCache(oldUse);
            try (var files = Files.list(dir)) { for (Path path : files.toList()) Files.delete(path); }
            Files.delete(dir);
        }
    }

    static void verifiesReferenceScopes(Path reference) throws Exception {
        var all = ArchiveResourceReader.read(Files.readAllBytes(reference));
        Set<String> seen = new java.util.HashSet<>();
        for (var domain : RuntimePackDomain.values()) {
            int bytes = 0;
            try (var archive = OriginalIc2Archive.open(reference, domain)) {
                var expected = all.keySet().stream().filter(p -> RuntimeResourceManifest.acceptsInput(domain, p)).collect(java.util.stream.Collectors.toSet());
                check(expected.equals(Set.copyOf(archive.listAssets())), "scope differs from pinned input manifest");
                for (String path : archive.listAssets()) {
                    check(seen.add(path), "overlapping domains: " + path);
                    byte[] data = archive.readAsset(path);
                    check(Arrays.equals(data, all.get(path)), "changed reference bytes");
                    bytes += data.length;
                }
                System.out.println(domain + ": " + archive.listAssets().size() + " inputs, " + bytes + " bytes");
            }
        }
    }

    private static CompiledIc2ResourcePack pack(RuntimePackDomain domain, String path) {
        return new CompiledIc2ResourcePack(Path.of("reference.jar"), domain, Map.of(path, JSON));
    }
    private static byte[] zip(Map<String, byte[]> entries) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var out = new ZipOutputStream(bytes)) {
            for (var entry : entries.entrySet()) {
                out.putNextEntry(new ZipEntry("assets/ic2/" + entry.getKey()));
                out.write(entry.getValue());
                out.closeEntry();
            }
        }
        return bytes.toByteArray();
    }
    @FunctionalInterface private interface Check { void run() throws Exception; }
    private static void fails(Class<? extends Exception> type, Check operation) throws Exception {
        try { operation.run(); } catch (Exception failure) { if (type.isInstance(failure)) return; throw failure; }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
    private static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }

    public static void main(String[] args) throws Exception {
        separatesInputDomains();
        rejectsCrossDomainOutputs();
        ownsEveryPublishedByte();
        cachesOnlySuccessfulDomainSnapshots();
        onlyClientStartupDefersMissingOrRejectedArchives();
        stagesRecipeDiagnosticsBeforePublication();
        convertsPngWithoutDiskCache();
        if (args.length != 0) verifiesReferenceScopes(Path.of(args[0]));
        System.out.println("PASS: " + (args.length == 0 ? 7 : 8) + " runtime isolation check groups");
    }
}
