package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeFilter;
import com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeFilterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Ghost samples and numeric constraints, using the vanilla menu button protocol. */
public abstract class AbstractUpgradeFilterScreen extends AbstractContainerScreen<UpgradeFilterMenu> {
    private final Button[] modes=new Button[3];
    private final EditBox[] fields=new EditBox[4];
    private final boolean[] dirty=new boolean[4];
    private boolean syncing;
    protected AbstractUpgradeFilterScreen(UpgradeFilterMenu menu, Inventory inv, Component title){
        super(menu,inv,title); imageWidth=UpgradeFilterMenu.WIDTH; imageHeight=UpgradeFilterMenu.HEIGHT;
    }
    private static Component tr(String key){return Component.translatable("ic2ma.upgrade.filter."+key);}
    private Component mode(int i){return tr((i==2?"data.":"mode.")+menu.option(i));}
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override protected void init(){
        super.init();
        for(int i=0;i<3;i++){
            final int n=i;
            modes[i]=addRenderableWidget(Button.builder(mode(i),b->send(n)).bounds(leftPos+69,topPos+51+i*22,72,20).build());
        }
        for(int i=0;i<4;i++){
            final int n=i;
            EditBox field=new EditBox(font,leftPos+144+(i%2)*35,topPos+52+(i/2)*22,33,18,tr(i%2==0?"value.a":"value.b"));
            field.setMaxLength(10);field.setFilter(s->s.matches("[0-9]*"));field.setValue(Integer.toString(menu.option(UpgradeFilter.DAMAGE_A+i)));
            field.setResponder(s->{if(!syncing)dirty[n]=true;});fields[i]=addRenderableWidget(field);
        }
        addRenderableWidget(Button.builder(tr("apply"),b->{
            for(int i=0;i<4;i++)if(dirty[i]){
                send(20+i);String value=fields[i].getValue();
                for(int j=0;j<value.length();j++)send(30+value.charAt(j)-'0');
                send(40);dirty[i]=false;
            }
        }).bounds(leftPos+69,topPos+120,82,20).build());
    }
    @Override protected void containerTick(){
        super.containerTick();syncing=true;
        for(int i=0;i<3;i++)modes[i].setMessage(mode(i));
        for(int i=0;i<4;i++)if(!dirty[i]&&!fields[i].isFocused()){
            String value=Integer.toString(menu.option(UpgradeFilter.DAMAGE_A+i));
            if(!value.equals(fields[i].getValue()))fields[i].setValue(value);
        }
        syncing=false;
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
        AbstractPowerUnitScreen.drawDefaultBackground(g,leftPos,topPos,imageWidth,imageHeight);
        for(var slot:menu.slots)AbstractPowerUnitScreen.drawSlot(g,leftPos+slot.x-1,topPos+slot.y-1);
    }
    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY){
        g.drawString(font,title,8,6,0x404040,false);
        g.drawString(font,tr("samples"),8,19,0x404040,false);
        for(int i=0;i<3;i++)g.drawString(font,tr(new String[]{"damage","energy","data"}[i]),8,57+22*i,0x404040,false);
        g.drawString(font,playerInventoryTitle,UpgradeFilterMenu.PLAYER_X,145,0x404040,false);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        drawVersionBackground(g,mouseX,mouseY,partial);super.render(g,mouseX,mouseY,partial);renderTooltip(g,mouseX,mouseY);
    }
    protected abstract void drawVersionBackground(GuiGraphics g,int mouseX,int mouseY,float partial);
}
