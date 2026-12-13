package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.menu.PlayerInventoryLayout;

/** Geometry of the common runtime atlas, independent of Minecraft's rendering API.
 * Atlas coordinates preserve compatibility with the user's locally supplied IC2 GUI resources.
 * Emits primitives in draw order; the caller owns the texture and render state. */
public final class GuiAtlasGeometry {
    @FunctionalInterface
    public interface Blitter {
        void blit(int x, int y, int u, int v, int width, int height);
    }

    private record Region(int u, int v, int width, int height) {
        void draw(Blitter out, int x, int y) { out.blit(x, y, u, v, width, height); }
    }

    private static final Region SLOT = new Region(103, 7, 18, 18);
    private static final Region LARGE_SLOT = new Region(99, 35, 26, 26);
    private static final Region BOLT_FRAME = new Region(96, 64, 16, 16);
    // Compatibility atlas regions previously used by GaugeStyle.Fuel and EnergyGaugeStyle.Bar.
    private static final Region FUEL_FRAME = new Region(96, 80, 16, 16);
    // The energy bar occupies the original GuiElectricBlock atlas region.
    private static final Region EU_FRAME = new Region(128, 0, 32, 32);
    private static final Region[] CORNERS = {
            new Region(0, 0, 32, 32), new Region(64, 0, 32, 32),
            new Region(0, 64, 32, 32), new Region(64, 64, 32, 32)
    };

    public enum ProgressStrip {
        FURNACE(160, 0, 165, 16, 22, 15, 0, false),
        RECYCLER(128, 64, 133, 80, 18, 15, 0, true),
        TRIANGLE(160, 64, 165, 80, 22, 15, 0, false),
        DROP(160, 96, 165, 112, 22, 15, 0, false),
        CRUSH(160, 32, 165, 52, 21, 11, -3, true);

        private final Region frame;
        private final Region fill;
        private final int frameDy;
        private final boolean nearest;

        ProgressStrip(int frameU, int frameV, int fillU, int fillV, int width, int height,
                      int frameDy, boolean nearest) {
            this.frame = new Region(frameU, frameV, 32, 16);
            this.fill = new Region(fillU, fillV, width, height);
            this.frameDy = frameDy;
            this.nearest = nearest;
        }

        public void draw(Blitter out, int x, int y, float fraction) {
            frame.draw(out, x - 5, y + frameDy);
            float extent = fill.width() * clamp01(fraction);
            int pixels = nearest ? Math.round(extent) : (int) Math.floor(extent);
            if (pixels > 0) out.blit(x, y, fill.u(), fill.v(), pixels, fill.height());
        }
    }

    public static void panel(Blitter out, int x, int y, int width, int height) {
        // Order is significant for overlapping corner/edge sprites and alpha blending.
        for (int corner = 0; corner < CORNERS.length; corner++) {
            int dx = (corner & 1) == 0 ? -16 : width - 16;
            int dy = (corner & 2) == 0 ? -16 : height - 16;
            CORNERS[corner].draw(out, x + dx, y + dy);
        }
        for (int dx = 16; dx < width - 16; dx += 32) {
            int span = Math.min(32, width - 16 - dx);
            out.blit(x + dx, y - 16, 32, 0, span, 32);
            out.blit(x + dx, y + height - 16, 32, 64, span, 32);
        }
        for (int dy = 16; dy < height - 16; dy += 32) {
            int span = Math.min(32, height - 16 - dy);
            out.blit(x - 16, y + dy, 0, 32, 32, span);
            out.blit(x + width - 16, y + dy, 64, 32, 32, span);
            for (int dx = 16; dx < width - 16; dx += 32) {
                out.blit(x + dx, y + dy, 32, 32, Math.min(32, width - 16 - dx), span);
            }
        }
    }

    public static void slot(Blitter out, int x, int y) { SLOT.draw(out, x, y); }
    public static void largeSlot(Blitter out, int x, int y) { LARGE_SLOT.draw(out, x, y); }
    public static void inventoryFrames(Blitter out, int x, int y) {
        PlayerInventoryLayout.visit(x, y, (index, sx, sy) -> slot(out, sx, sy));
    }

    private static void verticalFill(Blitter out, int x, int y, Region region, int pixels) {
        if (pixels <= 0) return;
        int offset = region.height() - pixels;
        out.blit(x, y + offset, region.u(), region.v() + offset, region.width(), pixels);
    }

    private static final Region BOLT_FILL = new Region(116, 65, 7, 13);
    private static final Region FUEL_FILL = new Region(112, 80, 13, 13);

    public static void bolt(Blitter out, int x, int y, float fraction, boolean frame) {
        if (frame) BOLT_FRAME.draw(out, x - 4, y - 1);
        verticalFill(out, x, y, BOLT_FILL, Math.round(13.0F * clamp01(fraction)));
    }

    public static void fuel(Blitter out, int x, int y, float fraction) {
        FUEL_FRAME.draw(out, x, y);
        verticalFill(out, x, y, FUEL_FILL, Math.round(13.0F * clamp01(fraction)));
    }

    public static void fuel(Blitter out, int x, int y, int fuel, int total) {
        FUEL_FRAME.draw(out, x, y);
        // Preserve the generator's multiply-before-divide floating-point rounding.
        verticalFill(out, x, y, FUEL_FILL, scaledPixels(fuel, total, 13));
    }

    public static void energyBar(Blitter out, int x, int y, int stored, int capacity) {
        EU_FRAME.draw(out, x - 4, y - 11);
        int pixels = scaledPixels(stored, capacity, 24);
        if (pixels > 0) out.blit(x, y, 132, 43, pixels, 9);
    }

    private static int scaledPixels(int value, int capacity, int extent) {
        if (value <= 0 || capacity <= 0) return 0;
        return Math.max(0, Math.min(extent, Math.round((float) extent * value / (float) capacity)));
    }

    public static float ratio(int value, int max) { return max <= 0 ? 0.0F : value / (float) max; }
    public static float clamp01(float value) {
        if (value < 0.0F) return 0.0F;
        return value > 1.0F ? 1.0F : value;
    }

    private GuiAtlasGeometry() {}
}
