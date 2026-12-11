package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.IC2ModernAdapter;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.NightVisionModule;
import com.shipovskijkorp.ic2modernadapter.network.ToggleNightVisionPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = IC2ModernAdapter.MOD_ID, value = Dist.CLIENT)
public final class NightVisionClient {
    private static final KeyMapping KEY = new KeyMapping(NightVisionModule.KEY, GLFW.GLFW_KEY_N, NightVisionModule.CATEGORY);
    private NightVisionClient() {}
    @SubscribeEvent public static void register(RegisterKeyMappingsEvent event) { event.register(KEY); event.register(QuantumClientControls.BOOST); event.register(QuantumClientControls.LIFT_SLOW); event.register(QuantumClientControls.HOVER); event.register(QuantumClientControls.HUD); }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        QuantumClientControls.tick(Minecraft.getInstance(), flags -> PacketDistributor.sendToServer(new com.shipovskijkorp.ic2modernadapter.network.QuantumInputPayload(flags)));
        while (KEY.consumeClick()) {
            if (Minecraft.getInstance().player != null) PacketDistributor.sendToServer(ToggleNightVisionPayload.INSTANCE);
        }
    }
}
