package com.shipovskijkorp.ic2modernadapter.network;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.NightVisionModule;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.QuantumMotion;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class NightVisionNetworking {
    private NightVisionNetworking() {}
    public static void register() {
        PayloadTypeRegistry.playC2S().register(QuantumInputPayload.TYPE, QuantumInputPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(QuantumInputPayload.TYPE,
                (payload, context) -> QuantumMotion.receive(context.player(), payload.flags()));
        PayloadTypeRegistry.playC2S().register(ToggleNightVisionPayload.TYPE, ToggleNightVisionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ToggleNightVisionPayload.TYPE,
                (payload, context) -> NightVisionModule.toggle(context.player()));
    }
}
