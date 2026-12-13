package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.energy.util.OriginalEnergyFormat;
import com.shipovskijkorp.ic2modernadapter.machine.MachineSpec;
import com.shipovskijkorp.ic2modernadapter.menu.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Standard processing screen for macerators and compressors. */
public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 166;
    private static final int ENERGY_X = 59;
    private static final int ENERGY_Y = 37;

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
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
        CommonGuiAtlas.slot(graphics, leftPos + 55, topPos + 52);
        CommonGuiAtlas.largeSlot(graphics, leftPos + 111, topPos + 30);
        for (int slot = 0; slot < 4; slot++) {
            CommonGuiAtlas.slot(graphics, leftPos + 151, topPos + 7 + slot * 18);
        }

        CommonGuiAtlas.bolt(graphics, leftPos + ENERGY_X, topPos + ENERGY_Y, GuiAtlasGeometry.ratio(menu.getEuStored(), menu.getEuCapacity()), true);
        drawProgress(graphics, menu.getMachineSpec(), GuiAtlasGeometry.ratio(menu.getProgress(), menu.getMaxProgress()));

        int inventoryX = leftPos + 6;
        int inventoryY = topPos + 82;
        CommonGuiAtlas.inventoryFrames(graphics, inventoryX, inventoryY);
    }

    private void drawProgress(GuiGraphics graphics, MachineSpec spec, float ratio) {
        GuiAtlasGeometry.ProgressStrip strip = switch (spec.progressStyle()) {
            case RECYCLER -> GuiAtlasGeometry.ProgressStrip.RECYCLER;
            case TRIANGLE -> GuiAtlasGeometry.ProgressStrip.TRIANGLE;
            case DROP -> GuiAtlasGeometry.ProgressStrip.DROP;
            default -> GuiAtlasGeometry.ProgressStrip.CRUSH;
        };
        int y = topPos + (strip == GuiAtlasGeometry.ProgressStrip.CRUSH ? 38 : 35);
        CommonGuiAtlas.progress(graphics, leftPos + 80, y, ratio, strip);
    }

}
