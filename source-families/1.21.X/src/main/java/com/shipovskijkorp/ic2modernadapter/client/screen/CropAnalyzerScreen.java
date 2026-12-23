package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.crop.CropAnalyzerMenu;
import com.shipovskijkorp.ic2modernadapter.crop.CropSeeds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class CropAnalyzerScreen extends AbstractContainerScreen<CropAnalyzerMenu>{
    private static final ResourceLocation GUI=ResourceLocation.tryParse("ic2ma:textures/gui/guicropnalyzer.png");
    public CropAnalyzerScreen(CropAnalyzerMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=176;imageHeight=223;}
    @Override protected void init(){super.init();titleLabelX=74;titleLabelY=11;inventoryLabelY=10000;}
    @Override protected void renderBg(GuiGraphics g,float delta,int mouseX,int mouseY){g.blit(GUI,leftPos,topPos,0,0,imageWidth,imageHeight);}
    @Override protected void renderLabels(GuiGraphics g,int x,int y){
        super.renderLabels(g,x,y);
        var seed=menu.seed();if(seed==null)return;
        g.drawString(font,seed.scan()==0?Component.translatable("ic2ma.crop.unknown"):CropSeeds.name(seed.kind()),8,37,0xffffff,false);
        if(seed.scan()>=2){
            g.drawString(font,Component.translatable("ic2ma.crop.tier",seed.kind().tier),8,50,0xffffff,false);
            g.drawString(font,Component.translatable("ic2ma.crop.discovered"),8,73,0xffffff,false);
            g.drawString(font,Component.literal(com.shipovskijkorp.ic2modernadapter.crop.CropTraits.discoveredBy(seed.kind())),8,86,0xffffff,false);
        }
        if(seed.scan()>=3){
            var traits=com.shipovskijkorp.ic2modernadapter.crop.CropTraits.of(seed.kind());
            var text=Component.literal(String.join(", ",traits.tags().stream().sorted().toList()));
            var lines=font.split(text,102);
            for(int i=0;i<Math.min(lines.size(),2);i++)g.drawString(font,lines.get(i),8,109+13*i,0xffffff,false);
        }
        if(seed.scan()>=4){
            stat(g,Component.translatable("ic2ma.crop.label.growth"),seed.genome().growth(),37);
            stat(g,Component.translatable("ic2ma.crop.label.gain"),seed.genome().gain(),73);
            stat(g,Component.translatable("ic2ma.crop.label.resistance"),seed.genome().resistance(),109);
        }
    }
    private void stat(GuiGraphics g,Component label,int value,int y){
        float scale=Math.min(1F,50F/Math.max(1,font.width(label)));
        g.pose().pushPose();g.pose().translate(118,y,0);g.pose().scale(scale,scale,1);
        g.drawString(font,label,0,0,0xffffff,false);g.pose().popPose();
        g.drawString(font,Integer.toString(value),118,y+13,0xffffff,false);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float delta){
        renderBackground(g,mouseX,mouseY,delta);super.render(g,mouseX,mouseY,delta);renderTooltip(g,mouseX,mouseY);
    }
}
