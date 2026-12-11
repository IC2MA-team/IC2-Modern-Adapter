package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.network.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;

public final class ToolModeClient {
    private ToolModeClient() {}
    public static void register() {
        KeyMapping key = KeyBindingHelper.registerKeyBinding(QuantumClientControls.MODE);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) {
                if (QuantumClientControls.flightModeCombo(client)) continue;
                if (client.player != null && ClientPlayNetworking.canSend(ToolModeNetworking.ID))
                    ClientPlayNetworking.send(ToolModeNetworking.ID, net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create());
            }
        });
    }
}
