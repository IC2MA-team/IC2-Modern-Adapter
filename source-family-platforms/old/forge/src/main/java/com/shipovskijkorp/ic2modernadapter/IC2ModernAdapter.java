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
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(IC2ModernAdapter.MOD_ID)
public final class IC2ModernAdapter {
    public static final String MOD_ID = "ic2ma";

    public IC2ModernAdapter() {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.RegisterCommandsEvent event)->com.shipovskijkorp.ic2modernadapter.recipe.RecipeDiagnostics.register(event.getDispatcher()));
        com.shipovskijkorp.ic2modernadapter.config.GeneralConfig.load(net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get());
        var modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        var registries = new PlatformRegistryBinder(modEventBus);
        IC2ContentRegistries.register(registries);
        com.shipovskijkorp.ic2modernadapter.particle.ChargepadParticles.register(registries);
        com.shipovskijkorp.ic2modernadapter.loot.ChestLootPlatform.register();
        OreContent.register(modEventBus);
        com.shipovskijkorp.ic2modernadapter.worldgen.RubberTreeWorldGen.register(modEventBus);
        com.shipovskijkorp.ic2modernadapter.content.item.tool.ToolInteractionPlatform.register();
        GeneratorPlatform.register(registries);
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
        MinecraftForge.EVENT_BUS.addListener(InDevTooltips::onItemTooltip);
        MinecraftForge.EVENT_BUS.addGenericListener(net.minecraft.world.level.block.entity.BlockEntity.class, com.shipovskijkorp.ic2modernadapter.upgrade.ForgeMachineStorage::attach);
        PlatformEvents.onServerLevelTickEnd(EuNetwork::onLevelTickEnd);
        PlatformEvents.onServerLevelTickEnd(com.shipovskijkorp.ic2modernadapter.power.WindField::tick);
        com.shipovskijkorp.ic2modernadapter.network.ToolModeNetworking.register();
        com.shipovskijkorp.ic2modernadapter.network.NightVisionNetworking.register();
        com.shipovskijkorp.ic2modernadapter.content.item.armor.NanoArmorPlatform.register();
    }
}
