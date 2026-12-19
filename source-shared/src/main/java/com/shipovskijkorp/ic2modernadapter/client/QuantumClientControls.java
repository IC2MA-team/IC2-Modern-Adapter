package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.NightVisionModule;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.QuantumMotion;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.WrenchAction;
import java.util.function.IntConsumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** The same configurable bindings are registered by all four client entry points. */
public final class QuantumClientControls {
    public static final KeyMapping BOOST = new KeyMapping("key.ic2ma.quantum_boost", GLFW.GLFW_KEY_R, NightVisionModule.CATEGORY);
    public static final KeyMapping LIFT_SLOW = new KeyMapping("key.ic2ma.magnetizer_slow", GLFW.GLFW_KEY_LEFT_ALT, NightVisionModule.CATEGORY);
    public static final KeyMapping HOVER = new KeyMapping("key.ic2ma.quantum_hover", GLFW.GLFW_KEY_H, NightVisionModule.CATEGORY);
    public static final KeyMapping HUD = new KeyMapping("key.ic2ma.quantum_hud", GLFW.GLFW_KEY_J, NightVisionModule.CATEGORY);
    public static final KeyMapping MODE = new KeyMapping(com.shipovskijkorp.ic2modernadapter.content.item.tool.ToolModeModule.KEY, GLFW.GLFW_KEY_M, NightVisionModule.CATEGORY);
    private static boolean sending, previousCombo;
    public static boolean flightModeCombo(Minecraft client) {
        return client.player != null && client.screen == null && client.options.keyJump.isDown()
                && QuantumMotion.hasFlight(client.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST));
    }
    private QuantumClientControls() {}
    public static void tick(Minecraft client, IntConsumer send) {
        boolean hover = false, hud = false;
        while (HOVER.consumeClick()) hover = true;
        while (HUD.consumeClick()) hud = true;
        if (client.player == null) { sending = false; previousCombo = false; JetpackAudio.update(client); return; }
        boolean combo = flightModeCombo(client) && MODE.isDown();
        hover |= combo && !previousCombo;
        previousCombo = combo;
        if (!QuantumMotion.usesControls(client.player)) {
            boolean wrenchAlt = client.screen == null && LIFT_SLOW.isDown() && WrenchAction.held(client.player);
            if (wrenchAlt || sending) send.accept(wrenchAlt ? QuantumMotion.LIFT_SLOW : 0);
            sending = wrenchAlt;
            QuantumMotion.clientTick(client.player, 0);
            JetpackAudio.update(client);
            return;
        }
        int flags = 0;
        if (client.screen == null) {
            if (client.options.keyJump.isDown()) flags |= QuantumMotion.JUMP;
            if (client.options.keyUp.isDown()) flags |= QuantumMotion.FORWARD;
            if (BOOST.isDown() || client.options.keySprint.isDown()) flags |= QuantumMotion.BOOST;
            if (client.options.keyShift.isDown()) flags |= QuantumMotion.SNEAK;
            if (LIFT_SLOW.isDown()) flags |= QuantumMotion.LIFT_SLOW;
            if (hover) flags |= QuantumMotion.HOVER_TOGGLE;
            if (hud) flags |= QuantumMotion.HUD_TOGGLE;
        }
        send.accept(flags); sending = true;
        QuantumMotion.clientTick(client.player, flags);
        JetpackAudio.update(client);
    }
}
