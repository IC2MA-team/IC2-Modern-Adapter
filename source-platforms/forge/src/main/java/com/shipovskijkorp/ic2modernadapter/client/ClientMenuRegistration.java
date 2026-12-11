package com.shipovskijkorp.ic2modernadapter.client;
import com.shipovskijkorp.ic2modernadapter.platform.client.MenuScreenCatalog;
import com.shipovskijkorp.ic2modernadapter.platform.client.ScreenRegistrar;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import com.shipovskijkorp.ic2modernadapter.IC2ModernAdapter;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = IC2ModernAdapter.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientMenuRegistration {
    private ClientMenuRegistration() {}
    @SubscribeEvent public static void registerRotorRenderers(net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(com.shipovskijkorp.ic2modernadapter.laser.MiningToolsPlatform.laserType(),
                com.shipovskijkorp.ic2modernadapter.client.render.MiningLaserRenderer::new);
        for(var spec:com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec.values()) if(spec.rotorVisual())
            event.registerBlockEntityRenderer(com.shipovskijkorp.ic2modernadapter.client.render.KineticRotorRenderer.type(spec),com.shipovskijkorp.ic2modernadapter.client.render.KineticRotorRenderer::new);
    }
    @SubscribeEvent public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreenCatalog.registerAll(new ScreenRegistrar() {
            @Override public <M extends AbstractContainerMenu,S extends Screen & MenuAccess<M>> void register(MenuType<M> type, Factory<M,S> factory) {
                MenuScreens.register(type, factory::create);
            }
        }));
    }
}
