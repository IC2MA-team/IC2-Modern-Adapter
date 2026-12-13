package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.energy.util.OriginalEnergyFormat;
import com.shipovskijkorp.ic2modernadapter.menu.GeneratorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** IC2 Experimental 2.8.222 Generator GUI recreated from guidef/generator.xml and common.png. */
public final class GeneratorScreen extends AbstractContainerScreen<GeneratorMenu> {
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 166;
    private static final int ENERGY_X = 100;
    private static final int ENERGY_Y = 39;

    public GeneratorScreen(GeneratorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);

        if (isHovering(ENERGY_X - 4, ENERGY_Y - 11, 32, 32, mouseX, mouseY)) {
            graphics.renderTooltip(
                    this.font,
                    Component.literal(OriginalEnergyFormat.gauge(menu.getEuStored(), menu.getEuCapacity()))
                            .append(Component.translatable("ic2ma.generic.text.EU")),
                    mouseX,
                    mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        CommonGuiAtlas.panel(graphics, leftPos, topPos, imageWidth, imageHeight);

        CommonGuiAtlas.slot(graphics, leftPos + 56, topPos + 16);
        CommonGuiAtlas.slot(graphics, leftPos + 56, topPos + 52);

        int inventoryX = leftPos + 7;
        int inventoryY = topPos + 83;
        CommonGuiAtlas.inventoryFrames(graphics, inventoryX, inventoryY);

        CommonGuiAtlas.fuel(graphics, leftPos + 57, topPos + 36, menu.getFuel(), menu.getTotalFuel());
        CommonGuiAtlas.energyBar(graphics, leftPos + ENERGY_X, topPos + ENERGY_Y, menu.getEuStored(), menu.getEuCapacity());
    }

}
