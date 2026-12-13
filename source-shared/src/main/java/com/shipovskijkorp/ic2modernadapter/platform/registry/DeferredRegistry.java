package com.shipovskijkorp.ic2modernadapter.platform.registry;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/** An ordered catalog; declaring a factory never constructs its registry value. */
public final class DeferredRegistry<T> {
    private final ResourceKey<? extends Registry<T>> key;
    private final String namespace;
    private final Map<String, Entry<? extends T>> entries = new LinkedHashMap<>();
    private boolean bound;
    private DeferredRegistry(ResourceKey<? extends Registry<T>> key, String namespace) {
        this.key = Objects.requireNonNull(key);
        this.namespace = Objects.requireNonNull(namespace);
    }
    public static <T> DeferredRegistry<T> create(ResourceKey<? extends Registry<T>> key, String namespace) {
        return new DeferredRegistry<>(key, namespace);
    }
    public <I extends T> Supplier<I> register(String path, Supplier<? extends I> factory) {
        if (bound) throw new IllegalStateException("Registry already bound: " + key);
        Entry<I> entry = new Entry<>(namespace + ":" + path, factory);
        if (entries.putIfAbsent(path, entry) != null) throw new IllegalArgumentException("Duplicate registry entry " + entry.id);
        return entry;
    }
    public void bind(RegistryBinder binder) {
        if (bound) throw new IllegalStateException("Registry already bound: " + key);
        bound = true;
        RegistryBinder.Registrar<T> nativeRegistry = binder.create(key, namespace);
        entries.forEach((path, entry) -> bindEntry(nativeRegistry, path, entry));
        nativeRegistry.finish();
    }
    private static <T,I extends T> void bindEntry(RegistryBinder.Registrar<T> registry, String path, Entry<I> entry) {
        entry.value = registry.register(path, entry.factory);
    }
    private static final class Entry<I> implements Supplier<I> {
        private final String id;
        private final Supplier<? extends I> factory;
        private Supplier<I> value;
        private Entry(String id, Supplier<? extends I> factory) { this.id = id; this.factory = Objects.requireNonNull(factory); }
        @Override public I get() {
            if (value == null) throw new IllegalStateException("Unbound registry entry " + id);
            return value.get();
        }
    }
}
