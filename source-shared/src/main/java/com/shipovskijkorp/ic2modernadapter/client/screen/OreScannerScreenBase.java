package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.scanner.OreScannerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** The original handheld scanner texture and positions; only the transport protocol is modern. */
public abstract class OreScannerScreenBase extends AbstractContainerScreen<OreScannerMenu> {
    private static final ResourceLocation GUI = ResourceLocation.tryParse("ic2ma:textures/gui/guitoolscanner.png");
    protected OreScannerScreenBase(OreScannerMenu menu, Inventory inv, Component title) {
        super(menu,inv,title); imageWidth=176; imageHeight=230;
    }
    @Override protected void renderBg(GuiGraphics graphics, float partial, int mouseX, int mouseY) {
        graphics.blit(GUI,leftPos,topPos,0,0,imageWidth,imageHeight);
        for (int i=0;i<OreScannerMenu.RESULTS;i++) if (!menu.result(i).isEmpty())
            graphics.renderItem(menu.result(i),leftPos+135+(i&1)*15,topPos+28+i*11);
    }
    @Override protected void renderLabels(GuiGraphics graphics,int mouseX,int mouseY) {
        graphics.drawString(font,title,8,6,0x404040,false);
        graphics.drawString(font,Component.translatable("ic2ma.itemScanner.found"),10,20,0x20eb3e,false);
        for (int i=0;i<OreScannerMenu.RESULTS;i++) {
            var stack=menu.result(i);
            if (stack.isEmpty()) continue;
            String line=menu.resultCount(i)+"x "+stack.getHoverName().getString();
            graphics.drawString(font,font.plainSubstrByWidth(line,123),10,34+11*i,0x57c4da,false);
        }
    }
    protected void renderScanTooltip(GuiGraphics graphics,int mouseX,int mouseY) {
        for (int i=0;i<OreScannerMenu.RESULTS;i++) {
            int x=leftPos+135+(i&1)*15,y=topPos+28+i*11;
            if (!menu.result(i).isEmpty() && mouseX>=x && mouseX<x+16 && mouseY>=y && mouseY<y+16) {
                graphics.renderTooltip(font,menu.result(i),mouseX,mouseY); return;
            }
        }
        renderTooltip(graphics,mouseX,mouseY);
    }
}
