package com.shipovskijkorp.ic2modernadapter.magnetizer;

/** Integral sub-EU accounting keeps the cost exactly 2 EU even with 3 connected machines. */
public final class MagnetizerRules {
    public static final int RANGE = 20;
    public static final int UNITS_PER_EU = 840;
    public static final int BASE_CAPACITY = 100;
    public static final int STORAGE_PER_UPGRADE = 10_000;
    public static final int MAX_UPGRADES = 4 * 64;
    public static final int CAPACITY_UNITS = BASE_CAPACITY * UNITS_PER_EU;
    // A final indivisible consumable (energium dust) can overflow the nominal capacity in IC2.
    public static final int MAX_CONSUMABLE_EU = 16_000;
    public static final long MAX_STORED_UNITS = (long) (BASE_CAPACITY + MAX_UPGRADES * STORAGE_PER_UPGRADE + MAX_CONSUMABLE_EU) * UNITS_PER_EU;
    public static final int BOOST_UNITS = 2 * UNITS_PER_EU;
    private MagnetizerRules() {}
    public static int capacity(int storageUpgrades) {
        return BASE_CAPACITY + Math.max(0, Math.min(MAX_UPGRADES, storageUpgrades)) * STORAGE_PER_UPGRADE;
    }
    public static int tier(int transformers) {
        return 1 + Math.max(0, Math.min(MAX_UPGRADES, transformers));
    }
    public static long freeUnits(long stored, int capacity) {
        return Math.max(0L, (long) capacity * UNITS_PER_EU - stored);
    }
    public static long acceptedEu(long offered, long stored, int capacity) {
        return Math.min(Math.max(0L, offered), freeUnits(stored, capacity) / UNITS_PER_EU);
    }
    public static int comparator(int count, int maxStackSize) {
        if (count <= 0 || maxStackSize <= 0) return 0;
        int used = (int) Math.min(64L, (long) count * 64 / maxStackSize);
        return used == 0 ? 0 : 1 + used * 14 / 64;
    }
    public static boolean acceptsUpgrade(String path) {
        return com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeProfiles.accepts("magnetizer",path);
    }
    public static int gaugeHeight(double energy, double capacity) {
        return (int) Math.round(13 * Math.max(0, Math.min(1, energy / Math.max(1, capacity))));
    }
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
