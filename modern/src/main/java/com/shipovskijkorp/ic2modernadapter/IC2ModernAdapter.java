package com.shipovskijkorp.ic2modernadapter;

import com.shipovskijkorp.ic2modernadapter.client.InDevTooltips;
import com.shipovskijkorp.ic2modernadapter.creative.IC2CreativeTab;
import com.shipovskijkorp.ic2modernadapter.energy.NeoForgeEuNetworkLifecycle;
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
    public static final String MOD_ID = "ic2_modern_adapter";

    public IC2ModernAdapter(IEventBus modEventBus) {
        IC2ContentRegistries.register(modEventBus);
        OreContent.register(modEventBus);
        com.shipovskijkorp.ic2modernadapter.worldgen.RubberTreeWorldGen.register(modEventBus);
        com.shipovskijkorp.ic2modernadapter.content.item.tool.ToolInteractionPlatform.register();
        GeneratorPlatform.register(modEventBus);
        modEventBus.addListener(com.shipovskijkorp.ic2modernadapter.reactor.NeoReactorCapabilities::register);
        FurnacePlatform.register(modEventBus);
        EuStoragePlatform.register(modEventBus);
        MachinePlatform.register(modEventBus);
        ToolBoxPlatform.register(modEventBus);
        com.shipovskijkorp.ic2modernadapter.containment.ContainmentBoxPlatform.register(modEventBus);
        IC2CreativeTab.register(modEventBus);
        modEventBus.addListener(IC2RuntimeResources::onAddPackFinders);
        NeoForge.EVENT_BUS.addListener(InDevTooltips::onItemTooltip);
        NeoForgeEuNetworkLifecycle.register();
        com.shipovskijkorp.ic2modernadapter.network.ToolModeNetworking.register(modEventBus);
        com.shipovskijkorp.ic2modernadapter.network.NightVisionNetworking.register(modEventBus);
        com.shipovskijkorp.ic2modernadapter.content.item.armor.NanoArmorPlatform.register();
    }
}
