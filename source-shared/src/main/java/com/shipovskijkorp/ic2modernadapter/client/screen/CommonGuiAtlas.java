package com.shipovskijkorp.ic2modernadapter.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Minecraft adapter for the shared atlas geometry. No resource loading or state changes occur here. */
final class CommonGuiAtlas {
    private static final ResourceLocation TEXTURE = ResourceLocation.tryParse("ic2ma:textures/gui/common.png");

    private static GuiAtlasGeometry.Blitter target(GuiGraphics graphics) {
        return (x, y, u, v, width, height) -> graphics.blit(TEXTURE, x, y, u, v, width, height);
    }

    static void panel(GuiGraphics g, int x, int y, int width, int height) {
        GuiAtlasGeometry.panel(target(g), x, y, width, height);
    }
    static void slot(GuiGraphics g, int x, int y) { GuiAtlasGeometry.slot(target(g), x, y); }
    static void largeSlot(GuiGraphics g, int x, int y) { GuiAtlasGeometry.largeSlot(target(g), x, y); }
    static void inventoryFrames(GuiGraphics g, int x, int y) { GuiAtlasGeometry.inventoryFrames(target(g), x, y); }
    static void bolt(GuiGraphics g, int x, int y, float ratio, boolean frame) {
        GuiAtlasGeometry.bolt(target(g), x, y, ratio, frame);
    }
    static void fuel(GuiGraphics g, int x, int y, float ratio) { GuiAtlasGeometry.fuel(target(g), x, y, ratio); }
    static void fuel(GuiGraphics g, int x, int y, int fuel, int total) { GuiAtlasGeometry.fuel(target(g), x, y, fuel, total); }
    static void energyBar(GuiGraphics g, int x, int y, int stored, int capacity) {
        GuiAtlasGeometry.energyBar(target(g), x, y, stored, capacity);
    }
    static void progress(GuiGraphics g, int x, int y, float ratio, GuiAtlasGeometry.ProgressStrip strip) {
        strip.draw(target(g), x, y, ratio);
    }
    private CommonGuiAtlas() {}
}
