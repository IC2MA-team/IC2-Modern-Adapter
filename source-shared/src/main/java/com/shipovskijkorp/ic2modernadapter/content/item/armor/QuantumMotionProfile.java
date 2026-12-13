package com.shipovskijkorp.ic2modernadapter.content.item.armor;

/** Quantum equipment motion policy, independent of player state and energy mutation. */
public final class QuantumMotionProfile {
    private QuantumMotionProfile() {}
    public static int nextStrideTick(int previous) { return Math.floorMod(previous, 10) + 1; }
    public static float decayJump(float charge) {
        charge *= .75F;
        return charge < .005F ? 0 : charge;
    }
    public static long flightCost(long charge, boolean hover) { return Math.min(charge, hover ? 7L : 8L); }
    public static float power(long charge) { return Math.min(1F, charge / 500_000F); }
    public static float forwardInput(float power, boolean hover) { return .4F * power * (hover ? 2F : .3F); }
    public static float altitudePower(float power, int worldHeight, double y) {
        double ceiling = worldHeight / .9;
        if (y > ceiling - 25) power *= (float) Math.max(0, (ceiling - y) / 25);
        return power;
    }
    public static double vertical(float power, double previous, boolean hover, boolean jump, boolean sneak) {
        double next = Math.min(previous + power * .2F, .6F);
        if (hover) {
            double target = (jump ? .1 : 0) - (sneak ? .1 : 0);
            if (next > target) next = Math.max(target, previous);
        }
        return next;
    }
}
