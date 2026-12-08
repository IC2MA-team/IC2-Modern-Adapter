package com.shipovskijkorp.ic2modernadapter.platform.registry;
import com.shipovskijkorp.ic2modernadapter.IC2ModernAdapter;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Common declaration of menu IDs and construction. Native registration is still loader-owned. */
public final class MenuRegistrar {
    private final DeferredRegistry<MenuType<?>> menus = DeferredRegistry.create(Registries.MENU, IC2ModernAdapter.MOD_ID);
    public <M extends AbstractContainerMenu> Supplier<MenuType<M>> register(String path, MenuFactory<M> factory) {
        return menus.register(path, () -> new MenuType<>(factory::create, FeatureFlags.DEFAULT_FLAGS));
    }
    public void bind(RegistryBinder binder) { menus.bind(binder); }
}
