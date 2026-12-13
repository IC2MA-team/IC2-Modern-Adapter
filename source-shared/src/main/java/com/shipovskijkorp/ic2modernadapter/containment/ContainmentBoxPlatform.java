package com.shipovskijkorp.ic2modernadapter.containment;

import com.shipovskijkorp.ic2modernadapter.platform.registry.RegistryBinder;
import com.shipovskijkorp.ic2modernadapter.platform.registry.MenuRegistrar;
import java.util.function.Supplier;
import net.minecraft.world.inventory.MenuType;

/** Common menu registration and interaction rules. */
public final class ContainmentBoxPlatform {
    private static final MenuRegistrar MENUS = new MenuRegistrar();
    private static final Supplier<MenuType<ContainmentBoxMenu>> TOOL_BOX_MENU = MENUS.register(
            "containment_box",
            ContainmentBoxMenu::new);

    public static void register(RegistryBinder binder) {
        MENUS.bind(binder);
    }

    public static MenuType<ContainmentBoxMenu> menuType() {
        return TOOL_BOX_MENU.get();
    }

    private ContainmentBoxPlatform() {
    }
}
