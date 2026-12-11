package com.shipovskijkorp.ic2modernadapter.tesla;

/** Original Tesla Coil's EU budget and shock cadence. */
public final class TeslaRules {
    public static final int CAPACITY = 10_000, TIER = 2, STANDBY = 1, INTERVAL = 32, EU_PER_DAMAGE = 400, RANGE = 4;
    private TeslaRules() {}
    public static int damage(long energyAfterStandby) { return (int)(Math.max(0,Math.min(CAPACITY,energyAfterStandby))/EU_PER_DAMAGE); }
    public static int cost(int damage) { return Math.max(0,damage)*EU_PER_DAMAGE; }
}
