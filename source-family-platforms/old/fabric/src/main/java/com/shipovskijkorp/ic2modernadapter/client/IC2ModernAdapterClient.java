package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.content.OriginalContentManifest;
import com.shipovskijkorp.ic2modernadapter.platform.client.MenuScreenCatalog;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import com.shipovskijkorp.ic2modernadapter.resource.IC2RuntimeResources;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

/** Fabric 1.20.1 client glue. */
public final class IC2ModernAdapterClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreenCatalog.generators(ClientMenuRegistration.REGISTRAR);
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
        IC2RuntimeResources.register();
    }

    private static void registerRenderLayers() {
        BlockRenderLayerMap.INSTANCE.putBlock(IC2ContentRegistries.block("leaves").get(), RenderType.cutoutMipped());
        for (String path : new String[] {
                "te", "sapling", "scaffold", "fence", "sheet", "glass",
                "mining_pipe", "reinforced_door", "dynamite"
        }) {
            BlockRenderLayerMap.INSTANCE.putBlock(IC2ContentRegistries.block(path).get(), RenderType.cutout());
        }
        for (String path : OriginalContentManifest.get().registries().fluidPaths()) {
            BlockRenderLayerMap.INSTANCE.putBlock(IC2ContentRegistries.block(path).get(), RenderType.translucent());
        }
    }
}
