package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.IC2ModernAdapter;
import com.shipovskijkorp.ic2modernadapter.client.screen.GeneratorScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.ReactorScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.ReactorPortScreen;
import com.shipovskijkorp.ic2modernadapter.generator.GeneratorPlatform;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Client-only Forge registration for the Generator screen. */
@Mod.EventBusSubscriber(
        modid = IC2ModernAdapter.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT)
public final class GeneratorClientRegistration {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(GeneratorPlatform.menuType(), GeneratorScreen::new);
            MenuScreens.register(GeneratorPlatform.reactorMenuType(), ReactorScreen::new);
            MenuScreens.register(GeneratorPlatform.reactorPortMenuType(), ReactorPortScreen::new);
        });
    }

    private GeneratorClientRegistration() {
    }
}
