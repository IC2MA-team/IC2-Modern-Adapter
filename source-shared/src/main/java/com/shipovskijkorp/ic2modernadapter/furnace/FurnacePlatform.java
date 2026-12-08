package com.shipovskijkorp.ic2modernadapter.furnace;

import com.shipovskijkorp.ic2modernadapter.platform.registry.RegistryBinder;
import com.shipovskijkorp.ic2modernadapter.platform.registry.MenuRegistrar;
import java.util.function.Supplier;
import com.shipovskijkorp.ic2modernadapter.platform.item.PlatformFuel;
import com.shipovskijkorp.ic2modernadapter.platform.events.PlatformEvents;
import com.shipovskijkorp.ic2modernadapter.menu.ElectricFurnaceMenu;
import com.shipovskijkorp.ic2modernadapter.menu.IronFurnaceMenu;
import com.shipovskijkorp.ic2modernadapter.menu.InductionFurnaceMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.MenuProvider;

/** Common menu registration and interaction rules. */
public final class FurnacePlatform {
    private static final MenuRegistrar MENUS = new MenuRegistrar();
    private static final Supplier<MenuType<IronFurnaceMenu>> IRON_MENU = MENUS.register(
            "iron_furnace",
            (id, inventory) -> new IronFurnaceMenu(ironMenuType(), id, inventory));
    private static final Supplier<MenuType<ElectricFurnaceMenu>> ELECTRIC_MENU = MENUS.register(
            "electric_furnace",
            (id, inventory) -> new ElectricFurnaceMenu(electricMenuType(), id, inventory));
    private static final Supplier<MenuType<InductionFurnaceMenu>> INDUCTION_MENU = MENUS.register(
            "induction_furnace",
            (id, inventory) -> new InductionFurnaceMenu(inductionMenuType(), id, inventory));

    public static void register(RegistryBinder binder) {
        MENUS.bind(binder);
        FurnaceFuelHooks.install(
                PlatformFuel::burnTime,
                PlatformFuel::craftingRemainder);
        PlatformEvents.onBlockMenu(be -> be instanceof AbstractIronFurnaceBlockEntity
                || be instanceof AbstractElectricFurnaceBlockEntity || be instanceof AbstractInductionFurnaceBlockEntity
                ? (MenuProvider) be : null);
    }

    public static MenuType<IronFurnaceMenu> ironMenuType() {
        return IRON_MENU.get();
    }

    public static MenuType<ElectricFurnaceMenu> electricMenuType() {
        return ELECTRIC_MENU.get();
    }

    public static MenuType<InductionFurnaceMenu> inductionMenuType() {
        return INDUCTION_MENU.get();
    }


    private FurnacePlatform() {
    }
}
