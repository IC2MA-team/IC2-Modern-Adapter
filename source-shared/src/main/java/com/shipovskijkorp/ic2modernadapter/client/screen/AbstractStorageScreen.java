package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.storage.StorageMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluids;

public abstract class AbstractStorageScreen extends AbstractContainerScreen<StorageMenu> {
    private static final ResourceLocation COMMON=ResourceLocation.tryParse("ic2ma:textures/gui/common.png");
    protected AbstractStorageScreen(StorageMenu menu, Inventory inv, Component title) {
        super(menu,inv,title); imageWidth=menu.spec().width(); imageHeight=menu.spec().height();
    }
    @Override protected void init() {
        super.init(); titleLabelX=(imageWidth-font.width(title))/2; titleLabelY=6;
        inventoryLabelX=(imageWidth-176)/2+8; inventoryLabelY=menu.spec().playerY()-11;
    }
    protected abstract void drawVersionBackground(GuiGraphics g,int mx,int my,float tick);
    @Override public void render(GuiGraphics g,int mx,int my,float tick) {
        drawVersionBackground(g,mx,my,tick); super.render(g,mx,my,tick); renderTooltip(g,mx,my);
        if (!menu.spec().box() && isHovering(79,35,18,18,mx,my)) {
            Component name=menu.amount()==0 || menu.fluid()==Fluids.EMPTY ? Component.translatable("ic2ma.storage.empty") : AbstractPowerUnitScreen.fluidName(menu.fluid(),menu.amount());
            g.renderTooltip(font,name.copy().append(": "+menu.amount()+" / "+menu.spec().capacity+" mB"),mx,my);
        }
    }
    @Override protected void renderBg(GuiGraphics g,float tick,int mx,int my) {
        AbstractPowerUnitScreen.drawDefaultBackground(g,leftPos,topPos,imageWidth,imageHeight);
        for (var slot : menu.slots) AbstractPowerUnitScreen.drawSlot(g,leftPos+slot.x-1,topPos+slot.y-1);
        if (menu.spec().box()) return;
        g.blit(COMMON,leftPos+79,topPos+35,8,160,18,18);
        if (menu.amount()>0 && menu.fluid()!=Fluids.EMPTY) {
            var a=PowerFluidClient.appearance(menu.fluid(),menu.amount()); int c=a.argb();
            g.blit(leftPos+80,topPos+36,0,16,16,a.sprite(),((c>>>16)&255)/255f,((c>>>8)&255)/255f,(c&255)/255f,(c>>>24)/255f);
        }
    }
}
