package com.shipovskijkorp.ic2modernadapter.platform.registry;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/** Internal registry bridge. Forge-family factories run during native registry events;
 * Fabric factories run during the common initialization phase. */
public interface RegistryBinder {
    <T> Registrar<T> create(ResourceKey<? extends Registry<T>> key, String namespace);
    interface Registrar<T> {
        <I extends T> Supplier<I> register(String path, Supplier<? extends I> factory);
        void finish();
    }
}
