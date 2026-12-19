package com.shipovskijkorp.ic2modernadapter.power;

/** Fuel ticks and paid heat, independent of sided inventory and world access. */
final class SolidFireboxCombustion {
    private int remainingTicks;
    private int totalTicks;
    private int storedHeat;

    int remainingTicks() { return remainingTicks; }
    int totalTicks() { return totalTicks; }
    int storedHeat() { return storedHeat; }

    boolean needsFuel() {
        return remainingTicks == 0 && storedHeat == 0;
    }

    void ignite(int fuelTicks) {
        if (!needsFuel() || fuelTicks <= 0) throw new IllegalStateException("Cannot ignite solid fuel");
        remainingTicks = totalTicks = fuelTicks;
    }

    boolean canBurn(int rate) {
        return remainingTicks > 0 && rate > 0 && storedHeat <= Integer.MAX_VALUE - rate;
    }

    /** Return true exactly once when a piece of fuel finishes burning. */
    boolean burn(int rate) {
        if (!canBurn(rate)) return false;
        storedHeat += rate;
        return --remainingTicks == 0;
    }

    int extract(int requested, int rate, int alreadyDrawn, boolean simulate) {
        int offer = Math.min(Math.max(0, requested), Math.min(storedHeat, Math.max(0, rate - alreadyDrawn)));
        if (!simulate) storedHeat -= offer;
        return offer;
    }

    void restore(int remaining, int total, int stored) {
        remainingTicks = Math.max(0, remaining);
        totalTicks = Math.max(remainingTicks, total);
        storedHeat = Math.max(0, stored);
    }
}
