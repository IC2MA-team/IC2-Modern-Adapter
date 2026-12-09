package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.NightVisionModule;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.QuantumMotion;
import java.util.function.IntConsumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** The same configurable bindings are registered by all four client entry points. */
public final class QuantumClientControls {
    public static final KeyMapping BOOST = new KeyMapping("key.ic2_modern_adapter.quantum_boost", GLFW.GLFW_KEY_R, NightVisionModule.CATEGORY);
    public static final KeyMapping HOVER = new KeyMapping("key.ic2_modern_adapter.quantum_hover", GLFW.GLFW_KEY_H, NightVisionModule.CATEGORY);
    public static final KeyMapping HUD = new KeyMapping("key.ic2_modern_adapter.quantum_hud", GLFW.GLFW_KEY_J, NightVisionModule.CATEGORY);
    private static boolean sending;
    private QuantumClientControls() {}
    public static void tick(Minecraft client, IntConsumer send) {
        boolean hover = false, hud = false;
        while (HOVER.consumeClick()) hover = true;
        while (HUD.consumeClick()) hud = true;
        if (client.player == null) { sending = false; return; }
        if (!QuantumMotion.wearsQuantum(client.player)) {
            if (sending) send.accept(0);
            sending = false;
            return;
        }
        int flags = 0;
        if (client.screen == null) {
            if (client.options.keyJump.isDown()) flags |= QuantumMotion.JUMP;
            if (client.options.keyUp.isDown()) flags |= QuantumMotion.FORWARD;
            if (BOOST.isDown() || client.options.keySprint.isDown()) flags |= QuantumMotion.BOOST;
            if (client.options.keyShift.isDown()) flags |= QuantumMotion.SNEAK;
            if (hover) flags |= QuantumMotion.HOVER_TOGGLE;
            if (hud) flags |= QuantumMotion.HUD_TOGGLE;
        }
        send.accept(flags); sending = true;
        QuantumMotion.clientTick(client.player, flags);
    }
}
