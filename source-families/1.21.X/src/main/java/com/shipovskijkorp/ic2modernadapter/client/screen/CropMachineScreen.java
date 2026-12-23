package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.crop.CropMachineMenu;
import com.shipovskijkorp.ic2modernadapter.crop.CropMachineEntityBase;
import com.shipovskijkorp.ic2modernadapter.energy.util.OriginalEnergyFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class CropMachineScreen extends AbstractContainerScreen<CropMachineMenu>{
    private final ResourceLocation gui;
    public CropMachineScreen(CropMachineMenu menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=176;imageHeight=menu.matron()?192:166;
        gui=ResourceLocation.tryParse("ic2ma:textures/gui/"+(menu.matron()?"guicropmatron":"guicropharvester")+".png");
    }
    @Override protected void init(){super.init();titleLabelX=(imageWidth-font.width(title))/2;titleLabelY=6;inventoryLabelY=10000;}
    @Override protected void renderBg(GuiGraphics g,float delta,int mouseX,int mouseY){
        g.blit(gui,leftPos,topPos,0,0,imageWidth,imageHeight);
        CommonGuiAtlas.bolt(g,leftPos+(menu.matron()?138:19),topPos+(menu.matron()?82:37),GuiAtlasGeometry.ratio(menu.energy(),menu.capacity()),true);
        if(menu.matron()){
            tank(g,11,26,menu.water(),0xff3f76e4);
            tank(g,105,26,menu.weedEx(),0xff5dba37);
        }
    }
    private void tank(GuiGraphics g,int x,int y,int amount,int color){
        int height=Math.round(47*GuiAtlasGeometry.clamp01(amount/(float)CropMachineEntityBase.TANK_CAPACITY));
        if(height>0)g.fill(leftPos+x,topPos+y+47-height,leftPos+x+24,topPos+y+47,color);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float delta){
        renderBackground(g,mouseX,mouseY,delta);
        super.render(g,mouseX,mouseY,delta);renderTooltip(g,mouseX,mouseY);
        if(isHovering(menu.matron()?134:15,menu.matron()?81:36,16,16,mouseX,mouseY))
            g.renderTooltip(font,Component.literal(OriginalEnergyFormat.gauge(menu.energy(),menu.capacity())).append(Component.translatable("ic2ma.generic.text.EU")),mouseX,mouseY);
        if(menu.matron()){
            if(isHovering(11,26,24,47,mouseX,mouseY))g.renderTooltip(font,Component.translatable("block.minecraft.water").append(" "+menu.water()+"/2000 mB"),mouseX,mouseY);
            if(isHovering(105,26,24,47,mouseX,mouseY))g.renderTooltip(font,Component.translatable("ic2ma.weed_ex").append(" "+menu.weedEx()+"/2000 mB"),mouseX,mouseY);
        }
    }
}
