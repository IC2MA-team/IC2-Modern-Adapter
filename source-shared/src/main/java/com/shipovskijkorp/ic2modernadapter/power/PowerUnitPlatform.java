package com.shipovskijkorp.ic2modernadapter.power;

import com.shipovskijkorp.ic2modernadapter.menu.PowerUnitMenu;
import com.shipovskijkorp.ic2modernadapter.platform.registry.MenuRegistrar;
import com.shipovskijkorp.ic2modernadapter.platform.registry.RegistryBinder;
import com.shipovskijkorp.ic2modernadapter.platform.events.PlatformEvents;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.inventory.MenuType;

/** Menus are registered only for power units that have an original interface. */
public final class PowerUnitPlatform {
    private static final MenuRegistrar MENUS = new MenuRegistrar();
    private static final Map<PowerUnitSpec, Supplier<MenuType<PowerUnitMenu>>> TYPES = new EnumMap<>(PowerUnitSpec.class);
    static {
        for (PowerUnitSpec spec : PowerUnitSpec.values()) if (spec.hasMenu()) {
            TYPES.put(spec, MENUS.register(spec.id, (id, inv) -> new PowerUnitMenu(menuType(spec), id, inv, spec)));
        }
    }
    public static MenuType<PowerUnitMenu> menuType(PowerUnitSpec spec) { return TYPES.get(spec).get(); }
    public static void register(RegistryBinder binder) {
        MENUS.bind(binder);
        PlatformEvents.onBlockMenu(be -> be instanceof PowerUnitBlockEntityBase unit && unit.spec().hasMenu() ? unit : null);
    }
    private PowerUnitPlatform() {}
}
