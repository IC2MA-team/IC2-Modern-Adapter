package com.shipovskijkorp.ic2modernadapter.machine;

/** Original standard-machine upgrade math, with saturation instead of integer overflow. */
public record ProcessingUpgradeRates(int ticks, int operations, int demand, int capacity, int tier) {
    public static ProcessingUpgradeRates calculate(int baseTicks, int baseDemand, int baseCapacity, int baseTier,
                                                   int overclockers, int transformers, int storage) {
        double length = baseTicks * Math.pow(0.7, Math.max(0, overclockers));
        int operations = Math.max(1, saturate(Math.ceil(1.0 / length)));
        int ticks = Math.max(1, saturate(length * operations));
        int demand = Math.max(1, saturate(baseDemand * Math.pow(1.6, Math.max(0, overclockers))));
        int capacity = saturate((double) baseCapacity + 10000.0 * Math.max(0, storage) + (double) ticks * demand);
        return new ProcessingUpgradeRates(ticks, operations, demand, capacity, baseTier + Math.max(0, transformers));
    }
    public static int rescaleProgress(int progress, int previousTicks, int newTicks) {
        return Math.max(0, Math.min(Math.max(1,newTicks)-1,
                (int)Math.floor(Math.max(0,progress)*(double)Math.max(1,newTicks)/Math.max(1,previousTicks)+0.1)));
    }
    private static int saturate(double value) { return (int)Math.min(Integer.MAX_VALUE, Math.max(0L, Math.round(value))); }
}
