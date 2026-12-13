package com.shipovskijkorp.ic2modernadapter.client.screen;
import com.shipovskijkorp.ic2modernadapter.explosive.NukeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class NukeScreen extends AbstractContainerScreen<NukeMenu> {
    private static final ResourceLocation TEXTURE=ResourceLocation.tryParse("ic2ma:textures/gui/guinuke.png");
    public NukeScreen(NukeMenu menu,Inventory inv,Component title) { super(menu,inv,title); imageWidth=176;imageHeight=219; }
    @Override protected void renderBg(GuiGraphics g,float tick,int mouseX,int mouseY) { g.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight); }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my) { }
    @Override public void render(GuiGraphics g,int mx,int my,float tick) {
        renderBackground(g,mx,my,tick);
        super.render(g,mx,my,tick);renderTooltip(g,mx,my);
    }
}
