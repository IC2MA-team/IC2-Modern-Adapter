package com.shipovskijkorp.ic2modernadapter.platform.client;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Client-only bridge. The loader chooses the proper registration phase. */
public interface ScreenRegistrar {
    <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void register(MenuType<M> type, Factory<M,S> factory);
    @FunctionalInterface interface Factory<M extends AbstractContainerMenu,S extends Screen & MenuAccess<M>> {
        S create(M menu, Inventory inventory, Component title);
    }
}
