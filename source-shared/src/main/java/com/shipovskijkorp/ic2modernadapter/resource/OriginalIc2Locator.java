package com.shipovskijkorp.ic2modernadapter.resource;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Only searches immediate children of the current instance's ic2-original directory. */
public final class OriginalIc2Locator {
    public static final String ORIGINAL_DIRECTORY = "ic2-original";
    private static final int MAX_DIRECTORY_ENTRIES = 256;
    private static final int MAX_ARCHIVE_CANDIDATES = 16;

    public static Path originalDirectory(Path gameDirectory) {
        return gameDirectory.resolve(ORIGINAL_DIRECTORY);
    }

    /** Create and return the validated local folder, also used by the installer screen. */
    public static Path prepareDirectory(Path gameDirectory) throws IOException {
        // The launcher may symlink the instance root, but not the import folder beneath it.
        Path directory = originalDirectory(gameDirectory.toRealPath());
        try {
            Files.createDirectory(directory);
        } catch (FileAlreadyExistsException existing) {
            // Validate a pre-existing directory below.
        }
        requireLocalDirectory(directory);
        return directory;
    }

    static OriginalIc2Archive open(Path gameDirectory, RuntimePackDomain domain) throws IOException {
        try {
            return findArchive(prepareDirectory(gameDirectory), domain);
        } catch (IOException failure) {
            throw new UnavailableArchive(failure);
        }
    }

    static final class UnavailableArchive extends IOException {
        private static final long serialVersionUID = 1L;

        UnavailableArchive(IOException cause) {
            super(cause.getMessage(), cause);
            for (Throwable rejected : cause.getSuppressed()) addSuppressed(rejected);
        }
    }

    private static OriginalIc2Archive findArchive(Path directory, RuntimePackDomain domain) throws IOException {
        List<Path> candidates = new ArrayList<>();
        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory)) {
            int count = 0;
            for (Path file : files) {
                if (++count > MAX_DIRECTORY_ENTRIES) {
                    throw new IOException("Too many entries in " + directory + "; keep only the original IC2 archive there");
                }
                if (isArchive(file)) {
                    if (candidates.size() == MAX_ARCHIVE_CANDIDATES) {
                        throw new IOException("Too many archive candidates in " + directory + "; keep only the original IC2 archive there");
                    }
                    candidates.add(file);
                }
            }
        } catch (java.nio.file.DirectoryIteratorException failure) {
            throw failure.getCause();
        }
        candidates.sort(Comparator.comparing((Path path) -> !path.getFileName().toString().equals(OriginalIc2Archive.FILE_NAME))
                .thenComparing(path -> path.getFileName().toString()));

        IOException failure = new IOException("IC2 Modern Adapter requires the original IndustrialCraft 2 Experimental "
                + OriginalIc2Archive.VERSION + " archive. Place " + OriginalIc2Archive.FILE_NAME + " in " + directory
                + " (not in mods/). Use the unmodified original JAR; do not extract or repackage it. "
                + "Official file: https://www.curseforge.com/minecraft/mc-mods/industrial-craft/files/3838713. "
                + "Expected SHA-256: " + OriginalIc2Archive.SHA256);
        List<String> reasons = new ArrayList<>();
        for (Path candidate : candidates) {
            try {
                requireLocalDirectory(directory);
                if (Files.isSymbolicLink(candidate) || !Files.isRegularFile(candidate, LinkOption.NOFOLLOW_LINKS)
                        || !candidate.toRealPath().equals(candidate)) {
                    throw new IOException("Not a regular local file (links are not supported)");
                }
                return OriginalIc2Archive.open(candidate, domain);
            } catch (IOException rejected) {
                failure.addSuppressed(rejected);
                reasons.add(candidate.getFileName() + ": " + rejected.getMessage());
            }
        }
        if (!reasons.isEmpty()) {
            IOException diagnostic = new IOException(failure.getMessage() + " Rejected: " + String.join("; ", reasons));
            for (Throwable rejected : failure.getSuppressed()) diagnostic.addSuppressed(rejected);
            throw diagnostic;
        }
        throw failure;
    }

    private static void requireLocalDirectory(Path directory) throws IOException {
        if (Files.isSymbolicLink(directory) || !Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)
                || !directory.toRealPath().equals(directory)) {
            throw new IOException("IC2 archive directory must be a real directory inside the current game instance: " + directory);
        }
    }

    private static boolean isArchive(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        // A renamed byte-identical JAR is harmless. A repacked ZIP is not supported.
        return name.endsWith(".jar") || name.endsWith(".zip");
    }

    private OriginalIc2Locator() {}
}
