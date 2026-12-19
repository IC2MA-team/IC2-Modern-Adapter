package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.machine.AbstractBlastFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.menu.BlastFurnaceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

abstract class AbstractBlastFurnaceScreen extends AbstractContainerScreen<BlastFurnaceMenu> {
    private static final ResourceLocation COMMON = ResourceLocation.tryParse("ic2ma:textures/gui/common.png");
    private static final int HEAT_X = 15, HEAT_Y = 34, HEAT_WIDTH = 20, HEAT_HEIGHT = 4;
    private static final int AIR_X = 55, AIR_Y = 42, AIR_WIDTH = 18, AIR_HEIGHT = 18;

    AbstractBlastFurnaceScreen(BlastFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = 10_000;
    }

    @Override protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
        titleLabelY = 6;
    }

    final void renderGaugesTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(HEAT_X - 1, HEAT_Y - 1, HEAT_WIDTH + 2, HEAT_HEIGHT + 2, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.literal(menu.heat() + " / "
                    + AbstractBlastFurnaceBlockEntity.REQUIRED_HEAT + " HU"), mouseX, mouseY);
        } else if (isHovering(AIR_X, AIR_Y, AIR_WIDTH, AIR_HEIGHT, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("ic2ma.blast_furnace.air")
                    .append(": " + menu.air() + " / " + AbstractBlastFurnaceBlockEntity.AIR_CAPACITY + " mB"), mouseX, mouseY);
        }
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        CommonGuiAtlas.panel(graphics, leftPos, topPos, imageWidth, imageHeight);
        for (var position : BlastFurnaceMenu.POSITIONS) {
            CommonGuiAtlas.slot(graphics, leftPos + position.x() - 1, topPos + position.y() - 1);
        }
        CommonGuiAtlas.inventoryFrames(graphics,
                leftPos + BlastFurnaceMenu.INVENTORY_X - 1, topPos + BlastFurnaceMenu.INVENTORY_Y - 1);
        CommonGuiAtlas.progress(graphics, leftPos + BlastFurnaceMenu.ARROW_X, topPos + BlastFurnaceMenu.ARROW_Y,
                GuiAtlasGeometry.ratio(menu.progress(), menu.duration()), GuiAtlasGeometry.ProgressStrip.FURNACE);

        int hx = leftPos + HEAT_X;
        int hy = topPos + HEAT_Y;
        graphics.drawString(font, Component.translatable("ic2ma.blast_furnace.heat"), hx - 1, hy - 10, 0x404040, false);
        graphics.blit(COMMON, hx - 1, hy - 1, 224, 47, HEAT_WIDTH + 2, HEAT_HEIGHT + 2);
        int hotPixels = Math.round(HEAT_WIDTH * GuiAtlasGeometry.clamp01(
                GuiAtlasGeometry.ratio(menu.heat(), AbstractBlastFurnaceBlockEntity.REQUIRED_HEAT)));
        if (hotPixels > 0) graphics.blit(COMMON, hx, hy, 225, 54, hotPixels, HEAT_HEIGHT);

        int ax = leftPos + AIR_X;
        int ay = topPos + AIR_Y;
        CommonGuiAtlas.slot(graphics, ax, ay);
        int pixels = Math.round(16 * GuiAtlasGeometry.clamp01(
                GuiAtlasGeometry.ratio(menu.air(), AbstractBlastFurnaceBlockEntity.AIR_CAPACITY)));
        if (pixels > 0) graphics.fill(ax + 1, ay + 17 - pixels, ax + 17, ay + 17, 0xCCBDD6E9);
    }
}
