package com.shipovskijkorp.ic2modernadapter;

import com.shipovskijkorp.ic2modernadapter.creative.IC2CreativeTab;
import com.shipovskijkorp.ic2modernadapter.platform.registry.PlatformRegistryBinder;
import com.shipovskijkorp.ic2modernadapter.platform.events.PlatformEvents;
import com.shipovskijkorp.ic2modernadapter.energy.net.EuNetwork;
import com.shipovskijkorp.ic2modernadapter.generator.GeneratorPlatform;
import com.shipovskijkorp.ic2modernadapter.furnace.FurnacePlatform;
import com.shipovskijkorp.ic2modernadapter.machine.MachinePlatform;
import com.shipovskijkorp.ic2modernadapter.toolbox.ToolBoxPlatform;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStoragePlatform;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import com.shipovskijkorp.ic2modernadapter.worldgen.OreContent;
import com.shipovskijkorp.ic2modernadapter.worldgen.OreWorldGen;
import com.shipovskijkorp.ic2modernadapter.resource.IC2RuntimeResources;
import net.fabricmc.api.ModInitializer;

/** Fabric common entrypoint. */
public final class IC2ModernAdapter implements ModInitializer {
    public static final String MOD_ID = "ic2ma";

    @Override
    public void onInitialize() {
        net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback.EVENT.register((dispatcher,registryAccess,environment)->com.shipovskijkorp.ic2modernadapter.recipe.RecipeDiagnostics.register(dispatcher));
        com.shipovskijkorp.ic2modernadapter.config.GeneralConfig.load(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir());
        var registries = new PlatformRegistryBinder();
        IC2ContentRegistries.register(registries);
        com.shipovskijkorp.ic2modernadapter.particle.ChargepadParticles.register(registries);
        com.shipovskijkorp.ic2modernadapter.storage.StorageAccess.register();
        com.shipovskijkorp.ic2modernadapter.platform.storage.FabricFluidCellStorage.register();
        net.fabricmc.fabric.api.registry.FuelRegistry.INSTANCE.add(IC2ContentRegistries.item("coke").get(),3200);
        com.shipovskijkorp.ic2modernadapter.loot.ChestLootPlatform.register();
        OreContent.register();
        OreWorldGen.register();
        IC2RuntimeResources.register();
        com.shipovskijkorp.ic2modernadapter.content.item.tool.ToolInteractionPlatform.register();
        GeneratorPlatform.register(registries);
        com.shipovskijkorp.ic2modernadapter.reactor.ReactorFluidStorage.register();
        com.shipovskijkorp.ic2modernadapter.power.PowerFluidStorage.register();
        FurnacePlatform.register(registries);
        EuStoragePlatform.register(registries);
        com.shipovskijkorp.ic2modernadapter.storage.StoragePlatform.register(registries);
        MachinePlatform.register(registries);
        ToolBoxPlatform.register(registries);
        com.shipovskijkorp.ic2modernadapter.laser.MiningToolsPlatform.register(registries);
        com.shipovskijkorp.ic2modernadapter.explosive.ExplosivePlatform.register(registries);
        com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackSounds.register(registries);
        com.shipovskijkorp.ic2modernadapter.containment.ContainmentBoxPlatform.register(registries);
        IC2CreativeTab.register();
        PlatformEvents.onServerLevelTickEnd(EuNetwork::onLevelTickEnd);
        PlatformEvents.onServerLevelTickEnd(com.shipovskijkorp.ic2modernadapter.power.WindField::tick);
        com.shipovskijkorp.ic2modernadapter.network.ToolModeNetworking.register();
        com.shipovskijkorp.ic2modernadapter.network.NightVisionNetworking.register();
    }
}
