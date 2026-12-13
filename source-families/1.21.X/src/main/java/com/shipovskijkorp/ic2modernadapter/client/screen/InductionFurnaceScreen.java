package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.energy.util.OriginalEnergyFormat;
import com.shipovskijkorp.ic2modernadapter.menu.InductionFurnaceMenu;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Induction furnace screen. */
public final class InductionFurnaceScreen extends AbstractContainerScreen<InductionFurnaceMenu> {
    private static final ResourceLocation INPUT_OVERLAY = Objects.requireNonNull(
            ResourceLocation.tryParse("ic2ma:textures/gui/overlay/induction_furnace_input.png"));
    private static final ResourceLocation OUTPUT_OVERLAY = Objects.requireNonNull(
            ResourceLocation.tryParse("ic2ma:textures/gui/overlay/induction_furnace_output.png"));
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 166;
    private static final int ENERGY_X = 55;
    private static final int ENERGY_Y = 37;

    public InductionFurnaceScreen(InductionFurnaceMenu menu, Inventory inventory, Component title) {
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
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);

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

        graphics.blit(INPUT_OVERLAY, leftPos + 42, topPos + 16, 0, 0, 34, 18, 34, 18);
        graphics.blit(OUTPUT_OVERLAY, leftPos + 110, topPos + 30, 0, 0, 38, 26, 38, 26);
        CommonGuiAtlas.slot(graphics, leftPos + 50, topPos + 52);
        for (int slot = 0; slot < 2; slot++) {
            CommonGuiAtlas.slot(graphics, leftPos + 151, topPos + 25 + slot * 18);
        }

        CommonGuiAtlas.bolt(graphics, leftPos + ENERGY_X, topPos + ENERGY_Y, GuiAtlasGeometry.ratio(menu.getEuStored(), menu.getEuCapacity()), true);
        CommonGuiAtlas.progress(graphics, leftPos + 81, topPos + 35, GuiAtlasGeometry.ratio(menu.getProgress(), menu.getMaxProgress()), GuiAtlasGeometry.ProgressStrip.FURNACE);

        graphics.drawString(this.font, Component.translatable("ic2ma.generic.text.heat"), leftPos + 10, topPos + 36, 0x404040, false);
        graphics.drawString(this.font, Component.literal(menu.getHeatPercent() + "%"), leftPos + 10, topPos + 46, 0x404040, false);

        int inventoryX = leftPos + 7;
        int inventoryY = topPos + 83;
        CommonGuiAtlas.inventoryFrames(graphics, inventoryX, inventoryY);
    }

}
