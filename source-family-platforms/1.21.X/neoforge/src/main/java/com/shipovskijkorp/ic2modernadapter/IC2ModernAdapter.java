package com.shipovskijkorp.ic2modernadapter;

import com.shipovskijkorp.ic2modernadapter.client.InDevTooltips;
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
import com.shipovskijkorp.ic2modernadapter.resource.IC2RuntimeResources;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(IC2ModernAdapter.MOD_ID)
public final class IC2ModernAdapter {
    public static final String MOD_ID = "ic2ma";

    public IC2ModernAdapter(IEventBus modEventBus) {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.RegisterCommandsEvent event)->com.shipovskijkorp.ic2modernadapter.recipe.RecipeDiagnostics.register(event.getDispatcher()));
        com.shipovskijkorp.ic2modernadapter.config.GeneralConfig.load(net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get());
        var registries = new PlatformRegistryBinder(modEventBus);
        IC2ContentRegistries.register(registries);
        com.shipovskijkorp.ic2modernadapter.particle.ChargepadParticles.register(registries);
        modEventBus.addListener(com.shipovskijkorp.ic2modernadapter.storage.StorageAccess::register);
        modEventBus.addListener(com.shipovskijkorp.ic2modernadapter.fluid.NeoFluidCellCapabilities::register);
        OreContent.register(modEventBus);
        com.shipovskijkorp.ic2modernadapter.worldgen.RubberTreeWorldGen.register(modEventBus);
        com.shipovskijkorp.ic2modernadapter.content.item.tool.ToolInteractionPlatform.register();
        GeneratorPlatform.register(registries);
        modEventBus.addListener(com.shipovskijkorp.ic2modernadapter.reactor.NeoReactorCapabilities::register);
        FurnacePlatform.register(registries);
        EuStoragePlatform.register(registries);
        com.shipovskijkorp.ic2modernadapter.storage.StoragePlatform.register(registries);
        MachinePlatform.register(registries);
        ToolBoxPlatform.register(registries);
        com.shipovskijkorp.ic2modernadapter.laser.MiningToolsPlatform.register(registries);
        com.shipovskijkorp.ic2modernadapter.explosive.ExplosivePlatform.register(registries);
        com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackSounds.register(registries);
        com.shipovskijkorp.ic2modernadapter.containment.ContainmentBoxPlatform.register(registries);
        IC2CreativeTab.register(modEventBus);
        modEventBus.addListener(IC2RuntimeResources::onAddPackFinders);
        NeoForge.EVENT_BUS.addListener(InDevTooltips::onItemTooltip);
        PlatformEvents.onServerLevelTickEnd(EuNetwork::onLevelTickEnd);
        PlatformEvents.onServerLevelTickEnd(com.shipovskijkorp.ic2modernadapter.power.WindField::tick);
        com.shipovskijkorp.ic2modernadapter.network.ToolModeNetworking.register(modEventBus);
        com.shipovskijkorp.ic2modernadapter.network.NightVisionNetworking.register(modEventBus);
        com.shipovskijkorp.ic2modernadapter.content.item.armor.NanoArmorPlatform.register();
    }
}
