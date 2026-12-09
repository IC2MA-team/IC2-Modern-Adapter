package com.shipovskijkorp.ic2modernadapter.laser;

/** Original shot budgets. Unbounded range still has finite power and lifetime. */
public enum LaserMode {
    MINING("mining", 1250, 5, Float.POSITIVE_INFINITY, Integer.MAX_VALUE, "laser_mining"),
    LOW_FOCUS("lowFocus", 100, 5, 4, 1, "laser_low_focus"),
    LONG_RANGE("longRange", 5000, 20, Float.POSITIVE_INFINITY, Integer.MAX_VALUE, "laser_long_range"),
    HORIZONTAL("horizontal", 3000, 5, Float.POSITIVE_INFINITY, Integer.MAX_VALUE, "laser_mining"),
    SUPER_HEAT("superHeat", 2500, 8, Float.POSITIVE_INFINITY, Integer.MAX_VALUE, "laser_mining"),
    SCATTER("scatter", 10000, 12, Float.POSITIVE_INFINITY, Integer.MAX_VALUE, "laser_scatter"),
    EXPLOSIVE("explosive", 5000, 12, Float.POSITIVE_INFINITY, Integer.MAX_VALUE, "laser_explosive"),
    GRID("3x3", 3000, 5, Float.POSITIVE_INFINITY, Integer.MAX_VALUE, "laser_scatter");
    public final String key, sound;
    public final int eu, blocks;
    public final float power, range;
    LaserMode(String key, int eu, float power, float range, int blocks, String sound) {
        this.key = key; this.eu = eu; this.power = power; this.range = range; this.blocks = blocks; this.sound = sound;
    }
    public boolean blockAimed() { return this == HORIZONTAL || this == GRID; }
    public static LaserMode from(int index) { return values()[Math.floorMod(index, values().length)]; }
}
