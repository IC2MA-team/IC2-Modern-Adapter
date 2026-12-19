package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.menu.BlastFurnaceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class BlastFurnaceScreen extends AbstractBlastFurnaceScreen {
    public BlastFurnaceScreen(BlastFurnaceMenu menu, Inventory inv, Component title) { super(menu,inv,title); }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics,mouseX,mouseY,partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderGaugesTooltips(graphics, mouseX, mouseY);
    }
}
