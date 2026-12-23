package com.shipovskijkorp.ic2modernadapter.machine;

import com.shipovskijkorp.ic2modernadapter.platform.registry.RegistryBinder;
import com.shipovskijkorp.ic2modernadapter.platform.registry.MenuRegistrar;
import java.util.function.Supplier;
import com.shipovskijkorp.ic2modernadapter.platform.events.PlatformEvents;
import com.shipovskijkorp.ic2modernadapter.menu.BlastFurnaceMenu;
import com.shipovskijkorp.ic2modernadapter.menu.MachineMenu;
import com.shipovskijkorp.ic2modernadapter.menu.CannerMenu;
import com.shipovskijkorp.ic2modernadapter.menu.SolidCannerMenu;
import com.shipovskijkorp.ic2modernadapter.menu.MetalFormerMenu;
import com.shipovskijkorp.ic2modernadapter.menu.OreWashingPlantMenu;
import com.shipovskijkorp.ic2modernadapter.menu.ThermalCentrifugeMenu;
import net.minecraft.world.inventory.MenuType;

/** Common menu registration and interaction rules. */
public final class MachinePlatform {
    private static final MenuRegistrar MENUS = new MenuRegistrar();
    private static final Supplier<MenuType<com.shipovskijkorp.ic2modernadapter.crop.CropAnalyzerMenu>> CROP_ANALYZER = MENUS.register("cropnalyzer", com.shipovskijkorp.ic2modernadapter.crop.CropAnalyzerMenu::new);
    public static MenuType<com.shipovskijkorp.ic2modernadapter.crop.CropAnalyzerMenu> cropAnalyzerMenuType(){return CROP_ANALYZER.get();}
    private static final Supplier<MenuType<com.shipovskijkorp.ic2modernadapter.crop.CropMachineMenu>> CROP_MATRON = MENUS.register(
            "cropmatron", (id,inv)->new com.shipovskijkorp.ic2modernadapter.crop.CropMachineMenu(cropMachineMenuType(true),id,inv,true));
    private static final Supplier<MenuType<com.shipovskijkorp.ic2modernadapter.crop.CropMachineMenu>> CROP_HARVESTER = MENUS.register(
            "crop_harvester", (id,inv)->new com.shipovskijkorp.ic2modernadapter.crop.CropMachineMenu(cropMachineMenuType(false),id,inv,false));
    public static MenuType<com.shipovskijkorp.ic2modernadapter.crop.CropMachineMenu> cropMachineMenuType(boolean matron) {
        return (matron?CROP_MATRON:CROP_HARVESTER).get();
    }
    private static final Supplier<MenuType<com.shipovskijkorp.ic2modernadapter.menu.MagnetizerMenu>> MAGNETIZER_MENU = MENUS.register(
            "magnetizer", (id, inv) -> new com.shipovskijkorp.ic2modernadapter.menu.MagnetizerMenu(magnetizerMenuType(), id, inv));
    public static MenuType<com.shipovskijkorp.ic2modernadapter.menu.MagnetizerMenu> magnetizerMenuType() {
        return MAGNETIZER_MENU.get();
    }
    private static final Supplier<MenuType<com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeFilterMenu>> FILTER_MENU = MENUS.register(
            "upgrade_filter", com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeFilterMenu::new);
    public static MenuType<com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeFilterMenu> upgradeFilterMenuType(){return FILTER_MENU.get();}
    private static final Supplier<MenuType<MachineMenu>> MACERATOR_MENU = registerStandardMenu(MachineSpec.MACERATOR);
    private static final Supplier<MenuType<MachineMenu>> COMPRESSOR_MENU = registerStandardMenu(MachineSpec.COMPRESSOR);
    private static final Supplier<MenuType<MachineMenu>> EXTRACTOR_MENU = registerStandardMenu(MachineSpec.EXTRACTOR);
    private static final Supplier<MenuType<MachineMenu>> RECYCLER_MENU = registerStandardMenu(MachineSpec.RECYCLER);
    private static final Supplier<MenuType<com.shipovskijkorp.ic2modernadapter.menu.BottlerMenu>> BOTTLER_MENU = MENUS.register(
            "fluid_bottler", (id, inv) -> new com.shipovskijkorp.ic2modernadapter.menu.BottlerMenu(menuType(MachineSpec.FLUID_BOTTLER), id, inv));
    private static final Supplier<MenuType<CannerMenu>> CANNER_MENU = MENUS.register(
            "canner",
            (id, inventory) -> new CannerMenu(menuType(MachineSpec.CANNER), id, inventory));
    private static final Supplier<MenuType<SolidCannerMenu>> SOLID_CANNER_MENU = MENUS.register(
            "solid_canner",
            (id, inventory) -> new SolidCannerMenu(menuType(MachineSpec.SOLID_CANNER), id, inventory));
    private static final Supplier<MenuType<MetalFormerMenu>> METAL_FORMER_MENU = MENUS.register(
            "metal_former",
            (id, inventory) -> new MetalFormerMenu(menuType(MachineSpec.METAL_FORMER), id, inventory));
    private static final Supplier<MenuType<OreWashingPlantMenu>> ORE_WASHING_MENU = MENUS.register(
            "ore_washing_plant",
            (id, inventory) -> new OreWashingPlantMenu(menuType(MachineSpec.ORE_WASHING_PLANT), id, inventory));
    private static final Supplier<MenuType<ThermalCentrifugeMenu>> THERMAL_CENTRIFUGE_MENU = MENUS.register(
            "thermal_centrifuge",
            (id, inventory) -> new ThermalCentrifugeMenu(menuType(MachineSpec.THERMAL_CENTRIFUGE), id, inventory));

    private static final Supplier<MenuType<BlastFurnaceMenu>> BLAST_FURNACE_MENU = MENUS.register(
            AbstractBlastFurnaceBlockEntity.PATH,
            (id, inventory) -> new BlastFurnaceMenu(menuType(MachineSpec.BLAST_FURNACE), id, inventory));

    public static void register(RegistryBinder binder) {
        MENUS.bind(binder);
        PlatformEvents.onHandledBlockBreak((player,pos,state)->{
            if(player.isCreative() || !player.level().mayInteract(player,pos)
                    || !(player.level().getBlockEntity(pos) instanceof com.shipovskijkorp.ic2modernadapter.crop.CropPlotEntityBase plot)
                    || plot.crop()==com.shipovskijkorp.ic2modernadapter.crop.CropKind.EMPTY)return false;
            for(var stack:plot.pick())net.minecraft.world.level.block.Block.popResource(player.level(),pos,stack);
            return true;
        });
        PlatformEvents.onBlockMenu(be -> be instanceof com.shipovskijkorp.ic2modernadapter.crop.CropMachineEntityBase crop ? crop
                : be instanceof AbstractBlastFurnaceBlockEntity blastFurnace ? blastFurnace
                : be instanceof AbstractElectricMachineBlockEntity machine ? machine
                : be instanceof com.shipovskijkorp.ic2modernadapter.magnetizer.AbstractMagnetizerBlockEntity magnetizer ? magnetizer : null);
    }

    @SuppressWarnings("unchecked")
    public static <T extends net.minecraft.world.inventory.AbstractContainerMenu> MenuType<T> menuType(MachineSpec spec) {
        if (spec == MachineSpec.BLAST_FURNACE) return (MenuType<T>) BLAST_FURNACE_MENU.get();
        if (spec == MachineSpec.RECYCLER) return (MenuType<T>) RECYCLER_MENU.get();
        if (spec == MachineSpec.FLUID_BOTTLER) return (MenuType<T>) BOTTLER_MENU.get();
        if (spec == MachineSpec.COMPRESSOR) {
            return (MenuType<T>) COMPRESSOR_MENU.get();
        }
        if (spec == MachineSpec.EXTRACTOR) {
            return (MenuType<T>) EXTRACTOR_MENU.get();
        }
        if (spec == MachineSpec.CANNER) {
            return (MenuType<T>) CANNER_MENU.get();
        }
        if (spec == MachineSpec.SOLID_CANNER) {
            return (MenuType<T>) SOLID_CANNER_MENU.get();
        }
        if (spec == MachineSpec.METAL_FORMER) {
            return (MenuType<T>) METAL_FORMER_MENU.get();
        }
        if (spec == MachineSpec.ORE_WASHING_PLANT) {
            return (MenuType<T>) ORE_WASHING_MENU.get();
        }
        if (spec == MachineSpec.THERMAL_CENTRIFUGE) {
            return (MenuType<T>) THERMAL_CENTRIFUGE_MENU.get();
        }
        return (MenuType<T>) MACERATOR_MENU.get();
    }

    private static Supplier<MenuType<MachineMenu>> registerStandardMenu(MachineSpec spec) {
        return MENUS.register(
                "standard_machine_" + spec.recipeIdPrefix(),
                (id, inventory) -> new MachineMenu(menuType(spec), id, inventory, spec));
    }


    private MachinePlatform() {
    }
}
