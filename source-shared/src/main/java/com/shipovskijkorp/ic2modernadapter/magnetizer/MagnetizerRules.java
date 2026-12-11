package com.shipovskijkorp.ic2modernadapter.magnetizer;

/** Integral sub-EU accounting keeps the cost exactly 2 EU even with 3 connected machines. */
public final class MagnetizerRules {
    public static final int RANGE = 20;
    public static final int UNITS_PER_EU = 840;
    public static final int CAPACITY_UNITS = 100 * UNITS_PER_EU;
    public static final int BOOST_UNITS = 2 * UNITS_PER_EU;
    private MagnetizerRules() {}
    public static int share(int providers) {
        if (providers < 1 || providers > 8) throw new IllegalArgumentException("provider count");
        return BOOST_UNITS / providers;
    }
    public static double vertical(double velocity, boolean powered, boolean descending, boolean metal, boolean slowMode) {
        // Original 2.8.222's slow predicate uses OR, so its descending branch never modifies Y.
        if (!powered || descending) return velocity;
        double next = velocity + 0.075;
        if (next > 0) next *= 1.03;
        return Math.min(next, slowMode ? 0.1 : metal ? 1.5 : 0.5);
    }
}
