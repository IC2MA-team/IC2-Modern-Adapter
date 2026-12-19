package com.shipovskijkorp.ic2modernadapter.resource;

import java.io.IOException;
import java.util.Objects;

/** One validated immutable snapshot per domain, reused on pack rediscovery/reload until restart. */
final class RuntimePackCache {
    @FunctionalInterface interface Factory { CompiledIc2ResourcePack compile() throws IOException; }
    private final Factory clientFactory;
    private final Factory serverFactory;
    private CompiledIc2ResourcePack client, server;
    private OriginalIc2Locator.UnavailableArchive startupArchiveFailure;

    synchronized boolean clientStartupBlocked() {
        return startupArchiveFailure != null;
    }

    /** Let a physical client finish booting to the installer, not into a world. */
    synchronized CompiledIc2ResourcePack getForClientStartup(RuntimePackDomain domain) throws IOException {
        if (startupArchiveFailure != null) return null;
        try {
            return get(domain);
        } catch (OriginalIc2Locator.UnavailableArchive missingOrInvalid) {
            // The runtime pack was omitted. Require a restart even if the JAR is added now.
            startupArchiveFailure = missingOrInvalid;
            System.getLogger(RuntimePackCache.class.getName()).log(System.Logger.Level.WARNING, missingOrInvalid.getMessage());
            return null;
        }
    }

    RuntimePackCache(Factory clientFactory, Factory serverFactory) {
        this.clientFactory = Objects.requireNonNull(clientFactory);
        this.serverFactory = Objects.requireNonNull(serverFactory);
    }

    synchronized CompiledIc2ResourcePack get(RuntimePackDomain domain) throws IOException {
        Objects.requireNonNull(domain);
        CompiledIc2ResourcePack value = domain == RuntimePackDomain.CLIENT ? client : server;
        if (value != null) return value;
        value = (domain == RuntimePackDomain.CLIENT ? clientFactory : serverFactory).compile();
        if (value == null || value.domain() != domain) throw new IOException("Wrong runtime pack domain: " + domain);
        if (domain == RuntimePackDomain.CLIENT) client = value;
        else server = value;
        return value;
    }
}
