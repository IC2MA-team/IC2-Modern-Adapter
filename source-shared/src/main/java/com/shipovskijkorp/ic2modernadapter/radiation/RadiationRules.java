package com.shipovskijkorp.ic2modernadapter.radiation;

/** Pure gameplay rules shared by the four runtime bridges. */
public final class RadiationRules {
    private RadiationRules() {}
    public static float damage(int amplifier) {
        return (Math.max(0, amplifier) / 100) + .5F;
    }
    public static boolean ticks(int duration, int amplifier) {
        int period = 25 >> Math.max(0, amplifier);
        return period <= 0 || duration % period == 0;
    }
    public static long quantumTreatmentCost(int amplifier) {
        return 10_000L * (Math.max(0, amplifier) + 1L);
    }
    public static boolean completeProtection(boolean head, boolean chest, boolean legs, boolean feet) {
        return head && chest && legs && feet;
    }
}
