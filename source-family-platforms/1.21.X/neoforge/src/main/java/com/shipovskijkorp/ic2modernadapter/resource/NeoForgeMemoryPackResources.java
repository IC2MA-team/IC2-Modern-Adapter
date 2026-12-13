package com.shipovskijkorp.ic2modernadapter.resource;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jetbrains.annotations.Nullable;
import net.minecraft.server.packs.PackLocationInfo;

/** Read-only Minecraft view of exactly one compiled domain. */
final class NeoForgeMemoryPackResources extends AbstractPackResources {
    private static final byte[] CLIENT_PACK_META = ("{\"pack\":{\"pack_format\":34,"
            + "\"description\":\"IC2 Modern Adapter runtime resources\"}}")
            .getBytes(StandardCharsets.UTF_8);
    private static final byte[] SERVER_PACK_META = ("{\"pack\":{\"pack_format\":48,"
            + "\"description\":\"IC2 Modern Adapter runtime recipes\"}}")
            .getBytes(StandardCharsets.UTF_8);

    private final CompiledIc2ResourcePack compiled;
    private final PackType packType;

    NeoForgeMemoryPackResources(PackLocationInfo location, CompiledIc2ResourcePack compiled, PackType packType) {
        super(location);
        RuntimePackDomain domain = packType == PackType.CLIENT_RESOURCES
                ? RuntimePackDomain.CLIENT : RuntimePackDomain.SERVER_DATA;
        if (compiled.domain() != domain) throw new IllegalArgumentException("Mismatched runtime pack domain");
        this.compiled = compiled;
        this.packType = packType;
    }

    @Override
    @Nullable
    public IoSupplier<InputStream> getRootResource(String... paths) {
        if (paths.length == 1 && "pack.mcmeta".equals(paths[0])) {
            byte[] metadata = packType == PackType.SERVER_DATA ? SERVER_PACK_META : CLIENT_PACK_META;
            return () -> new ByteArrayInputStream(metadata.clone());
        }
        return null;
    }

    @Override
    @Nullable
    public IoSupplier<InputStream> getResource(PackType type, ResourceLocation location) {
        if (type != packType || !CompiledIc2ResourcePack.NAMESPACE.equals(location.getNamespace())
                || !compiled.contains(location.getPath())) return null;
        return () -> compiled.open(location.getPath());
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
        if (type != packType || !CompiledIc2ResourcePack.NAMESPACE.equals(namespace)) return;
        String prefix = path.isEmpty() ? "" : path.endsWith("/") ? path : path + "/";
        for (String resourcePath : compiled.paths()) {
            if (resourcePath.startsWith(prefix)) {
                output.accept(ResourceLocation.fromNamespaceAndPath(namespace, resourcePath), () -> compiled.open(resourcePath));
            }
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == packType ? Set.of(CompiledIc2ResourcePack.NAMESPACE) : Set.of();
    }

    @Override
    public void close() {
        // No filesystem handle. The process cache owns the immutable domain snapshot.
    }
}
