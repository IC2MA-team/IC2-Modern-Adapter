package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.energy.util.OriginalEnergyFormat;
import com.shipovskijkorp.ic2modernadapter.menu.ElectricFurnaceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Electric furnace screen. */
public final class ElectricFurnaceScreen extends AbstractContainerScreen<ElectricFurnaceMenu> {
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 166;
    private static final int XP_BUTTON_ID = 0;
    private static final int XP_BUTTON_X = 6;
    private static final int XP_BUTTON_Y = 50;
    private static final int XP_BUTTON_SIZE = 20;
    private static final ItemStack XP_ICON = new ItemStack(Items.EXPERIENCE_BOTTLE);
    private static final int ENERGY_X = 59;
    private static final int ENERGY_Y = 37;

    public ElectricFurnaceScreen(ElectricFurnaceMenu menu, Inventory inventory, Component title) {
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
        this.inventoryLabelY = 73;

        addRenderableWidget(Button.builder(Component.empty(), button -> requestXpCollection())
                .bounds(leftPos + XP_BUTTON_X, topPos + XP_BUTTON_Y, XP_BUTTON_SIZE, XP_BUTTON_SIZE)
                .build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderXpIcon(graphics);
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(XP_BUTTON_X, XP_BUTTON_Y, XP_BUTTON_SIZE, XP_BUTTON_SIZE, mouseX, mouseY)) {
            graphics.renderTooltip(this.font, Component.translatable("ic2ma.IronFurnace.gui.xp"), mouseX, mouseY);
        }

        if (isHovering(ENERGY_X - 4, ENERGY_Y - 1, 16, 16, mouseX, mouseY)) {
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

        CommonGuiAtlas.slot(graphics, leftPos + 55, topPos + 16);
        CommonGuiAtlas.largeSlot(graphics, leftPos + 111, topPos + 30);
        CommonGuiAtlas.slot(graphics, leftPos + 55, topPos + 52);
        for (int slot = 0; slot < 4; slot++) {
            CommonGuiAtlas.slot(graphics, leftPos + 151, topPos + 7 + slot * 18);
        }

        CommonGuiAtlas.bolt(graphics, leftPos + ENERGY_X, topPos + ENERGY_Y, GuiAtlasGeometry.ratio(menu.getEuStored(), menu.getEuCapacity()), true);
        CommonGuiAtlas.progress(graphics, leftPos + 80, topPos + 35, GuiAtlasGeometry.ratio(menu.getProgress(), menu.getMaxProgress()), GuiAtlasGeometry.ProgressStrip.FURNACE);

        int inventoryX = leftPos + 7;
        int inventoryY = topPos + 83;
        CommonGuiAtlas.inventoryFrames(graphics, inventoryX, inventoryY);
    }

    private void requestXpCollection() {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, XP_BUTTON_ID);
        }
    }

    private void renderXpIcon(GuiGraphics graphics) {
        graphics.renderItem(XP_ICON, leftPos + XP_BUTTON_X + 2, topPos + XP_BUTTON_Y + 2);
    }

}
