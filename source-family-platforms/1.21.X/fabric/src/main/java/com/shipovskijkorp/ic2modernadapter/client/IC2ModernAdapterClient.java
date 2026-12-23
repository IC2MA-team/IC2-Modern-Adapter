package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.content.NativeContent;
import com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group;
import com.shipovskijkorp.ic2modernadapter.platform.client.MenuScreenCatalog;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

/** Fabric 1.21.1 client glue. */
public final class IC2ModernAdapterClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry.getInstance().register(com.shipovskijkorp.ic2modernadapter.particle.ChargepadParticles.type(),com.shipovskijkorp.ic2modernadapter.client.particle.ChargepadParticle.Provider::new);
        MenuScreenCatalog.generators(ClientMenuRegistration.REGISTRAR);
        ClientMenuRegistration.registerRotorRenderers();
        EuItemClientRegistration.register();
        NightVisionClient.register();
        ToolModeClient.register();
        MenuScreenCatalog.storage(ClientMenuRegistration.REGISTRAR);
        MenuScreenCatalog.machines(ClientMenuRegistration.REGISTRAR);
        MenuScreenCatalog.furnaces(ClientMenuRegistration.REGISTRAR);
        MenuScreenCatalog.boxes(ClientMenuRegistration.REGISTRAR);
        IC2PlaceholderColors.register();
        InDevTooltips.register();
        registerRenderLayers();
        FluidClientRegistration.register();
    }

    private static void registerRenderLayers() {
        BlockRenderLayerMap.INSTANCE.putBlock(IC2ContentRegistries.block("rubber_leaves").get(), RenderType.cutoutMipped());
        BlockRenderLayerMap.INSTANCE.putBlock(IC2ContentRegistries.block("crop").get(), RenderType.cutout());
        for (Group path : new Group[] {
                Group.MACHINE, Group.RUBBER_SAPLING, Group.SCAFFOLD, Group.IRON_FENCE, Group.SHEET, Group.REINFORCED_GLASS,
                Group.MINING_PIPE, Group.REINFORCED_DOOR, Group.DYNAMITE
        }) {
            for (var block : IC2ContentRegistries.blockGroup(path)) BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.cutout());
        }
        for (String path : NativeContent.FLUIDS) {
            BlockRenderLayerMap.INSTANCE.putBlock(IC2ContentRegistries.block(path).get(), RenderType.translucent());
        }
    }
}
