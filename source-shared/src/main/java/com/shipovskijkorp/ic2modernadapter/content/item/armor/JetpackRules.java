package com.shipovskijkorp.ic2modernadapter.content.item.armor;

/** Balance and motion rules for the two classic IC2 jetpacks, independent of Minecraft. */
public final class JetpackRules {
    public static final int CAPACITY = 30_000;
    public enum Type {
        BIOGAS(1.0F, 0.2F, 0.2F, 1.0F, 0),
        ELECTRIC(0.7F, 0.05F, 0.1F, 1.28F, 6);
        public final float power, dropFraction, hoverSpeed, heightDivisor;
        private final int extraCost;
        Type(float power, float dropFraction, float hoverSpeed, float heightDivisor, int extraCost) {
            this.power = power; this.dropFraction = dropFraction; this.hoverSpeed = hoverSpeed;
            this.heightDivisor = heightDivisor; this.extraCost = extraCost;
        }
        public int cost(boolean hover) { return extraCost + (hover ? 1 : 2); }
    }
    private JetpackRules() {}
    /** The legacy craft output explicitly requests damage 27 (empty). */
    public static int recipeDamage(int fuel) {
        return fuel <= 0 ? 27 : 26 - (25 * clampFuel(fuel) / CAPACITY);
    }
    public static int fuelForRecipeDamage(int damage) {
        if (damage >= 27) return 0;
        if (damage <= 1) return CAPACITY;
        return Math.max(1, (26 - damage) * CAPACITY / 25);
    }
    public static int clampFuel(int fuel) { return Math.max(0, Math.min(CAPACITY, fuel)); }
    public static int accepted(int stored, int offered) { return Math.min(CAPACITY - clampFuel(stored), Math.max(0, offered)); }
    public static int drained(int stored, int requested) { return Math.min(clampFuel(stored), Math.max(0, requested)); }
    public static float power(Type type, long stored, long capacity) {
        if (capacity <= 0 || stored <= 0) return 0;
        return (float) (type.power * Math.min(1.0, (double) stored / capacity / type.dropFraction));
    }
    public static float altitudePower(Type type, float power, double y, int worldHeight) {
        int ceiling = (int) (worldHeight / type.heightDivisor);
        return power * (float) Math.max(0.0, Math.min(1.0, (ceiling - y) / 25.0));
    }
    public static float forwardInput(float power, boolean hover) {
        return 0.4F * power * (hover ? 2.0F : 0.3F);
    }
    public static double vertical(Type type, float power, double previous, boolean hover, boolean jump, boolean sneak) {
        double next = Math.min(previous + power * 0.2F, 0.6F);
        if (hover) {
            float limit = (jump ? type.hoverSpeed : 0) - (sneak ? type.hoverSpeed : 0);
            if (next > limit) next = Math.max(previous, limit);
        }
        return next;
    }
}
