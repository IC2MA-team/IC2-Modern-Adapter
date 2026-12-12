package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.energy.util.OriginalEnergyFormat;
import com.shipovskijkorp.ic2modernadapter.magnetizer.MagnetizerRules;
import com.shipovskijkorp.ic2modernadapter.menu.MagnetizerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** 176x166 reference GUI, sourced at runtime from the user's IC2 archive. */
public final class MagnetizerScreen extends AbstractContainerScreen<MagnetizerMenu> {
    private static final ResourceLocation GUI = ResourceLocation.tryParse("ic2ma:textures/gui/guimagnetizer.png");
    private static final ResourceLocation COMMON = ResourceLocation.tryParse("ic2ma:textures/gui/common.png");
    public MagnetizerScreen(MagnetizerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 176; imageHeight = 166;
    }
    @Override protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
        titleLabelY = 6;
        inventoryLabelY = 10000;
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(7, 27, 16, 16, mouseX, mouseY)) graphics.renderTooltip(font,
                Component.literal(OriginalEnergyFormat.gauge(menu.energy(), menu.capacity()))
                        .append(Component.translatable("ic2ma.generic.text.EU")), mouseX, mouseY);
    }
    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(GUI, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        graphics.blit(COMMON, leftPos + 7, topPos + 27, 96, 64, 16, 16);
        int height = MagnetizerRules.gaugeHeight(menu.energy(), menu.capacity());
        if (height > 0) graphics.blit(COMMON, leftPos + 11, topPos + 28 + 13 - height, 116, 65 + 13 - height, 7, height);
    }
    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        boolean metal = menu.hasMetalBoots();
        Component label = Component.translatable(metal ? "ic2ma.Magnetizer.gui.hasMetalShoes" : "ic2ma.Magnetizer.gui.noMetalShoes");
        // Some translated status strings are longer than the original 134px available width.
        float scale = Math.min(1.0F, 132.0F / Math.max(1, font.width(label)));
        graphics.pose().pushPose();
        graphics.pose().translate(18, 66, 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.drawString(font, label, 0, 0, metal ? 0x40FF40 : 0xFF4040, false);
        graphics.pose().popPose();
    }
}
