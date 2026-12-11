package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.machine.AbstractFluidBottlerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.menu.BottlerMenu;
import com.shipovskijkorp.ic2modernadapter.energy.util.OriginalEnergyFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluids;

/** Original 176x184 Bottling Plant layout, using runtime-imported assets. */
public final class BottlerScreen extends AbstractContainerScreen<BottlerMenu> {
    private static final ResourceLocation GUI = ResourceLocation.tryParse("ic2ma:textures/gui/guibottler.png");
    private static final ResourceLocation COMMON = ResourceLocation.tryParse("ic2ma:textures/gui/common.png");
    public BottlerScreen(BottlerMenu menu,Inventory inventory,Component title) {
        super(menu,inventory,title); imageWidth=176; imageHeight=184;
    }
    @Override protected void init() {
        super.init(); titleLabelX=(imageWidth-font.width(title))/2; titleLabelY=6; inventoryLabelY=10000;
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics,mouseX,mouseY,partialTick); renderTooltip(graphics,mouseX,mouseY);
        if (isHovering(8,34,16,16,mouseX,mouseY)) graphics.renderTooltip(font,
                Component.literal(OriginalEnergyFormat.gauge(menu.energy(),menu.capacity())).append(Component.translatable("ic2ma.generic.text.EU")),mouseX,mouseY);
        if (isHovering(78,34,20,55,mouseX,mouseY)) {
            Component fluid = menu.amount()==0 || menu.fluid()==Fluids.EMPTY ? Component.translatable("ic2ma.generic.text.empty")
                    : AbstractPowerUnitScreen.fluidName(menu.fluid(),menu.amount());
            graphics.renderTooltip(font,fluid.copy().append(": "+menu.amount()+" / 8000 mB"),mouseX,mouseY);
        }
    }
    @Override protected void renderBg(GuiGraphics graphics,float partialTick,int mouseX,int mouseY) {
        graphics.blit(GUI,leftPos,topPos,0,0,imageWidth,imageHeight);
        AbstractPowerUnitScreen.drawTank(graphics,leftPos+78,topPos+34,menu.fluid(),menu.amount(),AbstractFluidBottlerBlockEntity.CAPACITY_MB);
        graphics.blit(COMMON,leftPos+8,topPos+34,96,64,16,16);
        int height=Math.round(13*Math.max(0,Math.min(1,menu.energy()/(float)Math.max(1,menu.capacity()))));
        if (height>0) graphics.blit(COMMON,leftPos+12,topPos+35+13-height,116,65+13-height,7,height);
        int width=Math.round(16*Math.max(0,Math.min(1,menu.progress()/(float)menu.maxProgress())));
        if (width>0) {
            graphics.blit(GUI,leftPos+61,topPos+36,198,0,width,13);
            graphics.blit(GUI,leftPos+61,topPos+73,198,0,width,13);
            graphics.blit(GUI,leftPos+99,topPos+55,198,0,width,13);
        }
    }
}
