package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.machine.Ic2FluidKind;
import com.shipovskijkorp.ic2modernadapter.menu.ReactorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Original GUI is supplied only by the user's runtime archive. */
public final class ReactorScreen extends AbstractContainerScreen<ReactorMenu> {
    private static final ResourceLocation ELECTRIC = ResourceLocation.tryParse("ic2ma:textures/gui/guinuclearreactor.png");
    private static final ResourceLocation FLUID = ResourceLocation.tryParse("ic2ma:textures/gui/guinuclearreactorfluid.png");
    public ReactorScreen(ReactorMenu menu, Inventory inv, Component title) {
        super(menu, inv, title); imageWidth=212; imageHeight=243;
    }
    @Override protected void init() { super.init(); titleLabelX=(imageWidth-font.width(title))/2; titleLabelY=6; }
    @Override protected void renderLabels(GuiGraphics graphics,int mouseX,int mouseY) {
        graphics.drawString(font,title,titleLabelX,titleLabelY,0x404040,false);
        graphics.drawString(font,menu.fluidMode() ? Component.translatable("ic2ma.NuclearReactor.gui.info.HUoutput",menu.emittedHu()) : Component.translatable("ic2ma.NuclearReactor.gui.info.EUoutput",menu.output()),107,139,0x57595A,false);
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
        renderBackground(graphics,mouseX,mouseY,partialTick);
        super.render(graphics,mouseX,mouseY,partialTick); renderTooltip(graphics,mouseX,mouseY);
        if (isHovering(7,136,100,13,mouseX,mouseY)) graphics.renderTooltip(font,Component.literal(menu.heat()+" / "+menu.maxHeat()+" heat"),mouseX,mouseY);
        if (menu.fluidMode() && isHovering(10,54,12,55,mouseX,mouseY)) graphics.renderTooltip(font,Component.literal(menu.coldKind().displayName()+": "+menu.coldAmount()+" / 10000 mB"),mouseX,mouseY);
        if (menu.fluidMode() && isHovering(190,54,12,55,mouseX,mouseY)) graphics.renderTooltip(font,Component.literal(menu.hotKind().displayName()+": "+menu.hotAmount()+" / 10000 mB"),mouseX,mouseY);
    }
    @Override protected void renderBg(GuiGraphics graphics,float partialTick,int mouseX,int mouseY) {
        ResourceLocation texture=menu.fluidMode()?FLUID:ELECTRIC;
        graphics.blit(texture,leftPos,topPos,0,0,imageWidth,imageHeight);
        for(int y=0;y<6;y++) for(int x=menu.columns();x<9;x++) graphics.blit(texture,leftPos+26+x*18,topPos+25+y*18,213,1,16,16);
        int heat=Math.max(0,Math.min(100,100*menu.heat()/menu.maxHeat()));
        if(heat>0) graphics.blit(ELECTRIC,leftPos+7,topPos+136,0,243,heat,13);
        if(menu.fluidMode()) {
            tank(graphics,10,54,menu.coldKind(),menu.coldAmount());
            tank(graphics,190,54,menu.hotKind(),menu.hotAmount());
            int line=Math.max(0,Math.min(160,160*menu.heat()/menu.maxHeat()));
            if(line>0) for(int y=23;y<=131;y+=18) graphics.blit(FLUID,leftPos+186-line,topPos+y,0,243,line,2);
        }
    }
    private void tank(GuiGraphics graphics,int x,int y,Ic2FluidKind kind,int amount) {
        int h=Math.max(0,Math.min(55,55*amount/10000));
        if(h>0 && !kind.isEmpty()) graphics.fill(leftPos+x,topPos+y+55-h,leftPos+x+12,topPos+y+55,0xFF000000 | (kind.tintArgb() & 0xFFFFFF));
    }
}
