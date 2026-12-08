package com.shipovskijkorp.ic2modernadapter.generator;

import com.shipovskijkorp.ic2modernadapter.platform.registry.RegistryBinder;
import com.shipovskijkorp.ic2modernadapter.platform.registry.MenuRegistrar;
import java.util.function.Supplier;
import com.shipovskijkorp.ic2modernadapter.platform.item.PlatformFuel;
import com.shipovskijkorp.ic2modernadapter.platform.events.PlatformEvents;
import com.shipovskijkorp.ic2modernadapter.menu.GeneratorMenu;
import com.shipovskijkorp.ic2modernadapter.menu.ReactorMenu;
import com.shipovskijkorp.ic2modernadapter.menu.ReactorPortMenu;
import com.shipovskijkorp.ic2modernadapter.reactor.*;
import com.shipovskijkorp.ic2modernadapter.registry.IC2VariantStacks;
import net.minecraft.world.inventory.MenuType;

/** Common menu registration and interaction rules. */
public final class GeneratorPlatform {
    private static final MenuRegistrar MENUS = new MenuRegistrar();
    private static final Supplier<MenuType<GeneratorMenu>> GENERATOR_MENU = MENUS.register(
            "generator",
            (id, inventory) -> new GeneratorMenu(menuType(), id, inventory));

    private static final Supplier<MenuType<ReactorMenu>> REACTOR_MENU = MENUS.register("nuclear_reactor",
            (id, inv) -> new ReactorMenu(reactorMenuType(), id, inv));
    private static final Supplier<MenuType<ReactorPortMenu>> REACTOR_PORT_MENU = MENUS.register("reactor_fluid_port",
            (id, inv) -> new ReactorPortMenu(reactorPortMenuType(), id, inv));
    public static MenuType<ReactorPortMenu> reactorPortMenuType() { return REACTOR_PORT_MENU.get(); }
    public static MenuType<ReactorMenu> reactorMenuType() { return REACTOR_MENU.get(); }

    public static void register(RegistryBinder binder) {
        MENUS.bind(binder);
        GeneratorFuelHooks.install(
                PlatformFuel::burnTime,
                PlatformFuel::craftingRemainder,
                IC2VariantStacks::variantKey);
        PlatformEvents.onBlockMenu(clicked -> {
            if (clicked instanceof ReactorPartBlockEntity port && port.isFluidPort()) return port;
            ReactorBlockEntityBase reactor = clicked instanceof ReactorBlockEntityBase core ? core : clicked instanceof ReactorPartBlockEntity part ? part.menuReactor() : null;
            if (reactor != null) return reactor;
            return clicked instanceof GeneratorBlockEntityBase generator ? generator : null;
        });
    }

    public static MenuType<GeneratorMenu> menuType() {
        return GENERATOR_MENU.get();
    }


    private GeneratorPlatform() {
    }
}
