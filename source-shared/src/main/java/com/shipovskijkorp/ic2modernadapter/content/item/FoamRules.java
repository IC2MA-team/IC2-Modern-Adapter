package com.shipovskijkorp.ic2modernadapter.content.item;

/** Construction foam balance, independent of the Minecraft runtime. */
public final class FoamRules {
    public static final int SPRAYER_CAPACITY = 8_000, PACK_CAPACITY = 80_000, COST = 100;
    private FoamRules() {}
    public static int clamp(int amount, int capacity) { return Math.max(0, Math.min(capacity, amount)); }
    public static int limit(int sprayer, int pack, boolean single) {
        return Math.min(single ? 1 : 10, Math.max(0, sprayer) / COST + Math.max(0, pack) / COST);
    }
    public static int packUse(int pack, int blocks) { return Math.min(Math.max(0, pack), blocks * COST); }
    public static double cureChance(int light, boolean reinforced) {
        return 1.0 / (20.0 * (reinforced ? 600 : 300) * (16 - Math.max(0, Math.min(15, light))));
    }
    public static int accepted(int stored, int capacity, int offered) { return Math.min(capacity - clamp(stored, capacity), Math.max(0, offered)); }
}
