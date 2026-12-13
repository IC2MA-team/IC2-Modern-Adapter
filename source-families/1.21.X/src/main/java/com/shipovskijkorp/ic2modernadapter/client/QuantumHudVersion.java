package com.shipovskijkorp.ic2modernadapter.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public final class QuantumHudVersion {
    private QuantumHudVersion() {}
    public static int drawHeld(GuiGraphics graphics, Player player, ItemStack stack, int y, boolean advanced) {
        if (stack.isEmpty()) return y;
        var font = Minecraft.getInstance().font;
        graphics.renderItem(stack, 5, y);
        graphics.drawString(font, stack.getHoverName(), 30, y + 4, 0xFFFFFF);
        int lineY = y + 18;
        var lines = stack.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(player.level()), player, advanced ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL);
        for (int i = 1; i < lines.size() && lineY + 10 < graphics.guiHeight(); i++) {
            graphics.drawString(font, lines.get(i), 8, lineY, 0xFFFFFF);
            lineY += 12;
        }
        return lineY + 6;
    }
}
