package com.shipovskijkorp.ic2modernadapter.resource;

import java.io.IOException;
import java.util.Objects;

/** One validated immutable snapshot per domain, reused on pack rediscovery/reload until restart. */
final class RuntimePackCache {
    @FunctionalInterface interface Factory { CompiledIc2ResourcePack compile() throws IOException; }
    private final Factory clientFactory;
    private final Factory serverFactory;
    private CompiledIc2ResourcePack client, server;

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
