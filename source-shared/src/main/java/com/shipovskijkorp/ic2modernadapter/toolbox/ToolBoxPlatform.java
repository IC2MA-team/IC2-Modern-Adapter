package com.shipovskijkorp.ic2modernadapter.toolbox;

import com.shipovskijkorp.ic2modernadapter.platform.registry.RegistryBinder;
import com.shipovskijkorp.ic2modernadapter.platform.registry.MenuRegistrar;
import java.util.function.Supplier;
import net.minecraft.world.inventory.MenuType;

/** Common menu registration and interaction rules. */
public final class ToolBoxPlatform {
    private static final MenuRegistrar MENUS = new MenuRegistrar();
    private static final Supplier<MenuType<ToolBoxMenu>> TOOL_BOX_MENU = MENUS.register(
            "tool_box",
            ToolBoxMenu::new);

    public static void register(RegistryBinder binder) {
        MENUS.bind(binder);
    }

    public static MenuType<ToolBoxMenu> menuType() {
        return TOOL_BOX_MENU.get();
    }

    private ToolBoxPlatform() {
    }
}
