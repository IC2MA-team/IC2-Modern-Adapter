package com.shipovskijkorp.ic2modernadapter.fluid;

/** Unit conversions shared by Forge, NeoForge and Fabric fluid-cell adapters. */
public final class FluidCellMath {
    /** Fabric Transfer API uses 81 droplets for one millibucket. */
    public static final long DROPLETS_PER_MILLIBUCKET = 81L;
    public static final long CAPACITY_DROPLETS = 1_000L * DROPLETS_PER_MILLIBUCKET;

    private FluidCellMath() {}

    public static long toDroplets(long millibuckets) {
        if (millibuckets <= 0L) return 0L;
        return Math.min(1_000L, millibuckets) * DROPLETS_PER_MILLIBUCKET;
    }

    /**
     * Fluid cells store whole millibuckets, matching the original FluidStack-backed item.
     * Sub-millibucket Fabric transfers are rejected instead of becoming stranded contents.
     */
    public static long quantizeDroplets(long droplets) {
        if (droplets <= 0L) return 0L;
        long bounded = Math.min(CAPACITY_DROPLETS, droplets);
        return bounded - bounded % DROPLETS_PER_MILLIBUCKET;
    }

    public static int toMillibuckets(long droplets) {
        return (int) (quantizeDroplets(droplets) / DROPLETS_PER_MILLIBUCKET);
    }

    public static long accepted(long currentDroplets, long offeredDroplets) {
        long current = quantizeDroplets(currentDroplets);
        long offered = quantizeDroplets(offeredDroplets);
        long free = CAPACITY_DROPLETS - current;
        free = quantizeDroplets(free);
        return Math.min(free, offered);
    }

    public static long drained(long currentDroplets, long requestedDroplets) {
        long current = quantizeDroplets(currentDroplets);
        long requested = requestedDroplets < 0L ? current : quantizeDroplets(requestedDroplets);
        return Math.min(current, requested);
    }
}
