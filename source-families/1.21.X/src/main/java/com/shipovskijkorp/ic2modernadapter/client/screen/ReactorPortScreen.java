package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.menu.ReactorPortMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** The GUI texture is provided by the runtime resource pack, not bundled. */
public final class ReactorPortScreen extends AbstractContainerScreen<ReactorPortMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.tryParse("ic2ma:textures/gui/guireactorfluidport.png");
    public ReactorPortScreen(ReactorPortMenu menu, Inventory inv, Component title) {
        super(menu,inv,title); imageWidth=176; imageHeight=166;
    }
    @Override protected void init() { super.init(); titleLabelX=(imageWidth-font.width(title))/2; titleLabelY=6; }
    @Override protected void renderBg(GuiGraphics graphics,float partialTick,int mouseX,int mouseY) {
        graphics.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
        renderBackground(graphics,mouseX,mouseY,partialTick);
        super.render(graphics,mouseX,mouseY,partialTick); renderTooltip(graphics,mouseX,mouseY);
        if (menu.getSlot(0).getItem().isEmpty() && isHovering(79,42,18,18,mouseX,mouseY))
            graphics.renderTooltip(font,Component.translatable("ic2ma.ReactorFluidPort.gui.info"),mouseX,mouseY);
    }
}
