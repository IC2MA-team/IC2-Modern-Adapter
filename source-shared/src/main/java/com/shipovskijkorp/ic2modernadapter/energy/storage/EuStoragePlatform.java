package com.shipovskijkorp.ic2modernadapter.energy.storage;

import com.shipovskijkorp.ic2modernadapter.platform.registry.RegistryBinder;
import com.shipovskijkorp.ic2modernadapter.platform.registry.MenuRegistrar;
import java.util.function.Supplier;
import com.shipovskijkorp.ic2modernadapter.platform.events.PlatformEvents;
import com.shipovskijkorp.ic2modernadapter.menu.EuStorageMenu;
import com.shipovskijkorp.ic2modernadapter.registry.IC2VariantStacks;
import net.minecraft.world.inventory.MenuType;

/** Common menu registration and interaction rules. */
public final class EuStoragePlatform {
    private static final MenuRegistrar MENUS = new MenuRegistrar();
    private static final Supplier<MenuType<EuStorageMenu>> STORAGE_MENU = MENUS.register(
            "eu_storage",
            (id, inventory) -> new EuStorageMenu(menuType(), id, inventory));

    public static void register(RegistryBinder binder) {
        MENUS.bind(binder);
        EuStorageItemHooks.install(IC2VariantStacks::variantKey);
        PlatformEvents.onBlockMenu(be -> be instanceof AbstractEuStorageBlockEntity storage ? storage : null);
    }

    public static MenuType<EuStorageMenu> menuType() {
        return STORAGE_MENU.get();
    }


    private EuStoragePlatform() {
    }
}
