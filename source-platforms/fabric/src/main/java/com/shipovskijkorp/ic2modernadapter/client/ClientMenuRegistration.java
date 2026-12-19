package com.shipovskijkorp.ic2modernadapter.client;
import com.shipovskijkorp.ic2modernadapter.platform.client.ScreenRegistrar;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.client.gui.screens.MenuScreens;

public final class ClientMenuRegistration {
    private ClientMenuRegistration() {}
    public static void registerRotorRenderers() {
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(com.shipovskijkorp.ic2modernadapter.laser.MiningToolsPlatform.laserType(),
                com.shipovskijkorp.ic2modernadapter.client.render.MiningLaserRenderer::new);
        for(var kind:com.shipovskijkorp.ic2modernadapter.boat.BoatKind.values()) net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(com.shipovskijkorp.ic2modernadapter.boat.VehicleExplosivePlatform.boatType(kind),com.shipovskijkorp.ic2modernadapter.client.render.IndustrialBoatRenderer::new);
        for(var kind:com.shipovskijkorp.ic2modernadapter.explosive.ExplosiveKind.values()) net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(com.shipovskijkorp.ic2modernadapter.boat.VehicleExplosivePlatform.explosiveType(kind),com.shipovskijkorp.ic2modernadapter.client.render.IndustrialExplosiveRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(com.shipovskijkorp.ic2modernadapter.client.render.PersonalSafeRenderer.type(), com.shipovskijkorp.ic2modernadapter.client.render.PersonalSafeRenderer::new);
        for(var spec:com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec.values()) if(spec.rotorVisual())
            net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(com.shipovskijkorp.ic2modernadapter.client.render.KineticRotorRenderer.type(spec),com.shipovskijkorp.ic2modernadapter.client.render.KineticRotorRenderer::new);
    }
    public static final ScreenRegistrar REGISTRAR = new ScreenRegistrar() {
        @Override public <M extends AbstractContainerMenu,S extends Screen & MenuAccess<M>> void register(MenuType<M> type, Factory<M,S> factory) {
            MenuScreens.register(type, factory::create);
        }
    };
}
