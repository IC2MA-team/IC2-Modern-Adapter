package com.shipovskijkorp.ic2modernadapter.resource;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/** Immutable in-memory pack of one domain. No file-writing, dump or archive export API. */
public final class CompiledIc2ResourcePack {
    public static final String NAMESPACE = "ic2ma";
    private static final Pattern MODERN_RESOURCE_PATH = Pattern.compile("[a-z0-9/._-]+");
    private final Path sourceArchive;
    private final RuntimePackDomain domain;
    private final Map<String, byte[]> resources;

    CompiledIc2ResourcePack(Path sourceArchive, RuntimePackDomain domain, Map<String, byte[]> source) {
        this.sourceArchive = Objects.requireNonNull(sourceArchive);
        this.domain = Objects.requireNonNull(domain);
        Map<String, byte[]> copy = new LinkedHashMap<>();
        source.forEach((path, bytes) -> {
            if (!RuntimeResourceManifest.acceptsOutput(domain, path)) {
                throw new IllegalArgumentException("Resource is outside the " + domain + " publication manifest: " + path);
            }
            copy.put(path, bytes.clone());
        });
        resources = Collections.unmodifiableMap(copy);
    }

    Path sourceArchive() { return sourceArchive; }
    public RuntimePackDomain domain() { return domain; }
    public Set<String> paths() { return resources.keySet(); }
    public boolean contains(String path) { return resources.containsKey(path); }
    public int size() { return resources.size(); }

    /** Each stream owns a copy, including when a caller invokes InputStream.transferTo. */
    public InputStream open(String path) {
        byte[] bytes = resources.get(path);
        if (bytes == null) throw new IllegalArgumentException("Unknown runtime resource: " + path);
        return new ByteArrayInputStream(bytes.clone());
    }

    public static boolean isValidResourcePath(String path) {
        if (path == null || !MODERN_RESOURCE_PATH.matcher(path).matches()) return false;
        for (String part : path.split("/", -1)) {
            if (part.isEmpty() || part.equals(".") || part.equals("..")) return false;
        }
        return true;
    }
}
