package com.shipovskijkorp.ic2modernadapter.client.screen;

/** Layout and pixel scaling for the 212 × 243 reactor window. */
final class ReactorScreenLayout {
    static boolean legacyHover(int px, int py, int x, int y, int width, int height) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }

    static boolean heatHovered(int x, int y) {
        return legacyHover(x, y, 6, 135, 102, 15);
    }

    static boolean modeHovered(int x, int y) {
        return legacyHover(x, y, 5, 160, 18, 18);
    }

    static double heatPercent(int heat, int maxHeat) {
        return maxHeat <= 0 ? 0 : heat * 100.0 / maxHeat;
    }

    static int heatWidth(int heat, int maxHeat, boolean liquid) {
        double percent = Math.max(0, Math.min(100, heatPercent(heat, maxHeat)));
        return liquid ? (int) Math.round(percent) : (int) percent;
    }

    static int flowWidth(int heat, int maxHeat) {
        if (maxHeat < 100) return 0;
        long cappedHeat = Math.max(0, Math.min(heat, maxHeat));
        return (int) (160L * cappedHeat / (maxHeat / 100L * 85L));
    }

    private ReactorScreenLayout() {}
}
