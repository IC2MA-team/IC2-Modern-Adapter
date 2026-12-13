package com.shipovskijkorp.ic2modernadapter.platform.registry;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

public final class PlatformRegistryBinder implements RegistryBinder {
    private final IEventBus bus;
    public PlatformRegistryBinder(IEventBus bus) { this.bus = Objects.requireNonNull(bus); }
    @Override public <T> Registrar<T> create(ResourceKey<? extends Registry<T>> key, String namespace) {
        DeferredRegister<T> nativeRegistry = DeferredRegister.create(key, namespace);
        return new Registrar<T>() {
            @Override public <I extends T> Supplier<I> register(String path, Supplier<? extends I> factory) {
                return nativeRegistry.register(path, factory);
            }
            @Override public void finish() { nativeRegistry.register(bus); }
        };
    }
}
