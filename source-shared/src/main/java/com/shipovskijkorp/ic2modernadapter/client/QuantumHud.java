package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.NightVisionModule;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.QuantumMotion;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.SuitArmorProtection;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class QuantumHud {
    private static final ResourceLocation BACKGROUND = ResourceLocation.tryParse("ic2ma:textures/gui/guioverlay.png");
    private static final EquipmentSlot[] SLOTS = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
    private QuantumHud() {}
    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || player.isSpectator()) return;
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        int mode = QuantumMotion.hudMode(helmet);
        if (mode == 0 || EuItemManager.stored(helmet) <= 0) return;
        graphics.blit(BACKGROUND, 0, 0, 0, 0, 71, 69);
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = player.getItemBySlot(SLOTS[i]);
            if (stack.isEmpty()) continue;
            long capacity = com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel.isPack(stack) ? com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel.CAPACITY : EuItemManager.capacity(stack);
            long stored = com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel.isPack(stack) ? com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel.stored(stack) : EuItemManager.stored(stack);
            int percent = capacity > 0 ? (int) (100.0 * stored / capacity)
                    : stack.isDamageableItem() ? (int) (100.0 * (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage()) : -1;
            if (percent < 0) continue;
            graphics.renderItem(stack, 5, 4 + 16 * i);
            graphics.drawString(mc.font, percent + "%", 25, 9 + 16 * i, 0xFFFFFF);
        }
        if (NightVisionModule.active(helmet)) graphics.renderItem(new ItemStack(IC2ContentRegistries.item("nightvision_goggles").get()), 50, 4);
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (QuantumMotion.hover(chest)) {
            String icon = com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel.isPack(chest)
                    ? "jetpack" : "jetpack_electric";
            graphics.renderItem(new ItemStack(IC2ContentRegistries.item(icon).get()), 50, 20);
        }
        if (mode >= 2) {
            int y = QuantumHudVersion.drawHeld(graphics, player, player.getMainHandItem(), 74, mode == 3);
            QuantumHudVersion.drawHeld(graphics, player, player.getOffhandItem(), y, mode == 3);
        }
    }

    /** IC2's armor display is charge-sensitive, unlike its actual special-armor damage limit. */
    public static int armorDisplay(Player player) {
        int armor = player.getArmorValue();
        int[] points = {3, 10, 6, 3};
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = player.getItemBySlot(SLOTS[i]);
            if (com.shipovskijkorp.ic2modernadapter.content.item.armor.SuitArmor.quantum(stack)
                    && EuItemManager.stored(stack) >= SuitArmorProtection.QUANTUM_COST) armor += points[i];
            else if (com.shipovskijkorp.ic2modernadapter.content.item.armor.HazmatSuit.isHazmatPiece(stack)) armor++;
        }
        return Math.min(20, armor);
    }
}
