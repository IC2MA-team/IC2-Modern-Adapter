package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeFilterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class UpgradeFilterScreen extends AbstractUpgradeFilterScreen {
    public UpgradeFilterScreen(UpgradeFilterMenu menu, Inventory inv, Component title) { super(menu,inv,title); }
    @Override protected void drawVersionBackground(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
        renderBackground(graphics,mouseX,mouseY,partialTick);
    }
}
