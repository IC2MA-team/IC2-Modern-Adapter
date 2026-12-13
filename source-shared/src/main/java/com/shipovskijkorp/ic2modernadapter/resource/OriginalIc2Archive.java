package com.shipovskijkorp.ic2modernadapter.resource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.Channels;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Verified, read-only snapshot of the separately supplied IC2 reference archive. */
public final class OriginalIc2Archive implements RuntimeAssetSource, AutoCloseable {
    public static final String VERSION = "2.8.222-ex112";
    public static final String FILE_NAME = "industrialcraft-2-" + VERSION + ".jar";
    public static final String SHA256 = "f96b1886b6d060b308fb811029d5c5cc76deb17b835aa368dcb6071f2de290d4";
    public static final int ARCHIVE_BYTES = 8_698_102;
    private static final byte[] EXPECTED_DIGEST = HexFormat.of().parseHex(SHA256);

    private final Path path;
    private final Map<String, byte[]> assets;
    private final List<String> paths;
    private boolean closed;

    private OriginalIc2Archive(Path path, Map<String, byte[]> assets) {
        this.path = path;
        this.assets = assets;
        this.paths = assets.keySet().stream().sorted().toList();
    }

    static OriginalIc2Archive open(Path path, RuntimePackDomain domain) throws IOException {
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(path)) {
            throw new IOException("Not a regular local IC2 archive (links are not supported): " + path);
        }
        byte[] snapshot;
        // Verify and decode the SAME bytes. Reopening the filename after hashing would allow a
        // different file to be substituted between verification and resource import.
        try (var channel = Files.newByteChannel(path, Set.of(StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS));
                InputStream stream = Channels.newInputStream(channel)) {
            if (channel.size() != ARCHIVE_BYTES) {
                throw new IOException("Wrong archive size; expected " + ARCHIVE_BYTES + " bytes for " + FILE_NAME);
            }
            snapshot = stream.readNBytes(ARCHIVE_BYTES + 1);
        }
        verifySnapshot(snapshot);
        return new OriginalIc2Archive(path, ArchiveResourceReader.read(snapshot, java.util.Objects.requireNonNull(domain)));
    }

    static void verifySnapshot(byte[] snapshot) throws IOException {
        if (snapshot.length != ARCHIVE_BYTES) {
            throw new IOException("Wrong archive size; expected " + ARCHIVE_BYTES + " bytes for " + FILE_NAME);
        }
        byte[] actual;
        try {
            actual = MessageDigest.getInstance("SHA-256").digest(snapshot);
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 unavailable in Java runtime", impossible);
        }
        if (!MessageDigest.isEqual(EXPECTED_DIGEST, actual)) {
            throw new IOException("Unsupported IC2 archive (SHA-256 mismatch). Expected " + SHA256
                    + "; found " + HexFormat.of().formatHex(actual));
        }
    }

    public Path path() { return path; }

    public boolean hasAsset(String relativePath) {
        ensureOpen();
        ArchiveResourceReader.requireRelativePath(relativePath);
        return assets.containsKey(relativePath);
    }

    @Override
    public byte[] readAsset(String relativePath) throws IOException {
        ensureOpen();
        ArchiveResourceReader.requireRelativePath(relativePath);
        byte[] data = assets.get(relativePath);
        if (data == null) {
            throw new IOException("Missing or unsupported IC2 asset '" + relativePath + "' in " + path);
        }
        return data.clone();
    }

    public List<String> listAssets() {
        ensureOpen();
        return paths;
    }

    private void ensureOpen() {
        if (closed) throw new IllegalStateException("IC2 archive snapshot is closed");
    }

    @Override
    public void close() {
        // No file handles remain open after construction. Drop the retained input bytes.
        closed = true;
        assets.clear();
    }
}
