package com.shipovskijkorp.ic2modernadapter.client;
import com.shipovskijkorp.ic2modernadapter.platform.client.MenuScreenCatalog;
import com.shipovskijkorp.ic2modernadapter.platform.client.ScreenRegistrar;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.client.gui.screens.MenuScreens;

public final class ClientMenuRegistration {
    private ClientMenuRegistration() {}
    public static final ScreenRegistrar REGISTRAR = new ScreenRegistrar() {
        @Override public <M extends AbstractContainerMenu,S extends Screen & MenuAccess<M>> void register(MenuType<M> type, Factory<M,S> factory) {
            MenuScreens.register(type, factory::create);
        }
    };
}
