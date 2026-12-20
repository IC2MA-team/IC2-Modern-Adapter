package com.shipovskijkorp.ic2modernadapter.client.screen;

/** Fill and hover bounds for the two apertures in the fluid-cooled reactor GUI. */
record ReactorTankGauge(int x, int y, int width, int height) {
    static final ReactorTankGauge COLD = new ReactorTankGauge(10, 54, 12, 47);
    static final ReactorTankGauge HOT = new ReactorTankGauge(190, 54, 12, 47);

    boolean hovered(int mouseX, int mouseY) {
        return ReactorScreenLayout.legacyHover(mouseX, mouseY, x, y, width, height);
    }

    int fillTop(int amount, int capacity) {
        int bottom = y + height;
        if (amount <= 0 || capacity <= 0) return bottom;
        int filled = (int) ((long) height * Math.min(amount, capacity) / capacity);
        // Keep small, nonempty amounts visible without moving the bottom of the fill.
        return bottom - Math.max(1, filled);
    }
}
