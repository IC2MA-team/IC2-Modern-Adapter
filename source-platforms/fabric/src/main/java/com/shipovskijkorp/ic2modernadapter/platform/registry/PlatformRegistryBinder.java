package com.shipovskijkorp.ic2modernadapter.platform.registry;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public final class PlatformRegistryBinder implements RegistryBinder {
    @Override public <T> Registrar<T> create(ResourceKey<? extends Registry<T>> key, String namespace) {
        @SuppressWarnings("unchecked") Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.get(key.location());
        if (registry == null) throw new IllegalArgumentException("Unknown registry " + key);
        return new Registrar<T>() {
            @Override public <I extends T> Supplier<I> register(String path, Supplier<? extends I> factory) {
                ResourceLocation id = Objects.requireNonNull(ResourceLocation.tryParse(namespace + ":" + path));
                if (registry.containsKey(id)) throw new IllegalArgumentException("Duplicate registry entry " + id);
                I value = Registry.register(registry, id, factory.get());
                return () -> value;
            }
            @Override public void finish() { /* Fabric registers immediately during initialization. */ }
        };
    }
}
