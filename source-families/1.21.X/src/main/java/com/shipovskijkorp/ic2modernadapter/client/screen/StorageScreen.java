package com.shipovskijkorp.ic2modernadapter.client.screen;
import com.shipovskijkorp.ic2modernadapter.storage.StorageMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class StorageScreen extends AbstractStorageScreen {
    public StorageScreen(StorageMenu menu, Inventory inv, Component title) { super(menu,inv,title); }
    @Override protected void drawVersionBackground(GuiGraphics g,int mx,int my,float tick) { renderBackground(g,mx,my,tick); }
}
