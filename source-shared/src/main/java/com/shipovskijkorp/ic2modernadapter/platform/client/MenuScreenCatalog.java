package com.shipovskijkorp.ic2modernadapter.platform.client;
import com.shipovskijkorp.ic2modernadapter.client.screen.BlastFurnaceScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.CannerScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.CompressorScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.ContainmentBoxScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.ElectricFurnaceScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.EuStorageScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.ExtractorScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.GeneratorScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.InductionFurnaceScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.IronFurnaceScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.MaceratorScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.MetalFormerScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.OreWashingPlantScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.ReactorPortScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.ReactorScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.SolidCannerScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.ThermalCentrifugeScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.ToolBoxScreen;
import com.shipovskijkorp.ic2modernadapter.containment.ContainmentBoxPlatform;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStoragePlatform;
import com.shipovskijkorp.ic2modernadapter.furnace.FurnacePlatform;
import com.shipovskijkorp.ic2modernadapter.generator.GeneratorPlatform;
import com.shipovskijkorp.ic2modernadapter.machine.MachinePlatform;
import com.shipovskijkorp.ic2modernadapter.machine.MachineSpec;
import com.shipovskijkorp.ic2modernadapter.menu.BlastFurnaceMenu;
import com.shipovskijkorp.ic2modernadapter.menu.CannerMenu;
import com.shipovskijkorp.ic2modernadapter.menu.MachineMenu;
import com.shipovskijkorp.ic2modernadapter.menu.MetalFormerMenu;
import com.shipovskijkorp.ic2modernadapter.menu.OreWashingPlantMenu;
import com.shipovskijkorp.ic2modernadapter.menu.SolidCannerMenu;
import com.shipovskijkorp.ic2modernadapter.menu.ThermalCentrifugeMenu;
import com.shipovskijkorp.ic2modernadapter.toolbox.ToolBoxPlatform;

/** One definition for every menu-to-screen binding, for all supported loaders. */
public final class MenuScreenCatalog {
    private MenuScreenCatalog() {}
    public static void registerAll(ScreenRegistrar registrar) {
        generators(registrar); storage(registrar); machines(registrar); furnaces(registrar); boxes(registrar);
    }
    public static void generators(ScreenRegistrar registrar) {
        registrar.register(GeneratorPlatform.menuType(), GeneratorScreen::new);
        for (var spec : com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec.values()) {
            if (spec.hasMenu()) registrar.register(com.shipovskijkorp.ic2modernadapter.power.PowerUnitPlatform.menuType(spec),
                    com.shipovskijkorp.ic2modernadapter.client.screen.PowerUnitScreen::new);
        }
        registrar.register(GeneratorPlatform.reactorMenuType(), ReactorScreen::new);
        registrar.register(GeneratorPlatform.reactorPortMenuType(), ReactorPortScreen::new);
    }
    public static void storage(ScreenRegistrar registrar) {
        registrar.register(EuStoragePlatform.menuType(), EuStorageScreen::new);
        for (var spec : com.shipovskijkorp.ic2modernadapter.storage.StorageSpec.values())
            registrar.register(com.shipovskijkorp.ic2modernadapter.storage.StoragePlatform.type(spec),
                    com.shipovskijkorp.ic2modernadapter.client.screen.StorageScreen::new);
    }
    public static void machines(ScreenRegistrar registrar) {
        registrar.register(MachinePlatform.cropAnalyzerMenuType(), com.shipovskijkorp.ic2modernadapter.client.screen.CropAnalyzerScreen::new);
        for(boolean matron:new boolean[]{false,true}) registrar.register(MachinePlatform.cropMachineMenuType(matron), com.shipovskijkorp.ic2modernadapter.client.screen.CropMachineScreen::new);
        registrar.register(MachinePlatform.<BlastFurnaceMenu>menuType(MachineSpec.BLAST_FURNACE), BlastFurnaceScreen::new);
        registrar.register(MachinePlatform.upgradeFilterMenuType(), com.shipovskijkorp.ic2modernadapter.client.screen.UpgradeFilterScreen::new);
        registrar.register(MachinePlatform.magnetizerMenuType(), com.shipovskijkorp.ic2modernadapter.client.screen.MagnetizerScreen::new);
        registrar.register(MachinePlatform.<MachineMenu>menuType(MachineSpec.MACERATOR), MaceratorScreen::new);
        registrar.register(MachinePlatform.<MachineMenu>menuType(MachineSpec.COMPRESSOR), CompressorScreen::new);
        registrar.register(MachinePlatform.<MachineMenu>menuType(MachineSpec.EXTRACTOR), ExtractorScreen::new);
        registrar.register(MachinePlatform.<MachineMenu>menuType(MachineSpec.RECYCLER), com.shipovskijkorp.ic2modernadapter.client.screen.RecyclerScreen::new);
        registrar.register(MachinePlatform.<com.shipovskijkorp.ic2modernadapter.menu.BottlerMenu>menuType(MachineSpec.FLUID_BOTTLER), com.shipovskijkorp.ic2modernadapter.client.screen.BottlerScreen::new);
        registrar.register(MachinePlatform.<CannerMenu>menuType(MachineSpec.CANNER), CannerScreen::new);
        registrar.register(MachinePlatform.<SolidCannerMenu>menuType(MachineSpec.SOLID_CANNER), SolidCannerScreen::new);
        registrar.register(MachinePlatform.<MetalFormerMenu>menuType(MachineSpec.METAL_FORMER), MetalFormerScreen::new);
        registrar.register(MachinePlatform.<OreWashingPlantMenu>menuType(MachineSpec.ORE_WASHING_PLANT), OreWashingPlantScreen::new);
        registrar.register(MachinePlatform.<ThermalCentrifugeMenu>menuType(MachineSpec.THERMAL_CENTRIFUGE), ThermalCentrifugeScreen::new);
    }
    public static void furnaces(ScreenRegistrar registrar) {
        registrar.register(FurnacePlatform.ironMenuType(), IronFurnaceScreen::new);
        registrar.register(FurnacePlatform.electricMenuType(), ElectricFurnaceScreen::new);
        registrar.register(FurnacePlatform.inductionMenuType(), InductionFurnaceScreen::new);
    }
    public static void boxes(ScreenRegistrar registrar) {
        registrar.register(com.shipovskijkorp.ic2modernadapter.explosive.ExplosivePlatform.menuType(),com.shipovskijkorp.ic2modernadapter.client.screen.NukeScreen::new);
        registrar.register(com.shipovskijkorp.ic2modernadapter.laser.MiningToolsPlatform.scannerMenu(),
                com.shipovskijkorp.ic2modernadapter.client.screen.OreScannerScreen::new);
        registrar.register(ToolBoxPlatform.menuType(), ToolBoxScreen::new);
        registrar.register(ContainmentBoxPlatform.menuType(), ContainmentBoxScreen::new);
    }
}
