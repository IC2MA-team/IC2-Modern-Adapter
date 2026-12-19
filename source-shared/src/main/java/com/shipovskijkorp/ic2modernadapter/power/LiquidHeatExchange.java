package com.shipovskijkorp.ic2modernadapter.power;

/** Batch accounting for cooling a fluid into an equal volume of its product. */
final class LiquidHeatExchange {
    static final int TANK_CAPACITY = 2000;
    static final int HOT_CONTAINER = 0, HOT_RETURN = 1, COLD_CONTAINER = 2, COLD_RETURN = 3;
    static final int UPGRADE_START = 4, UPGRADE_END = 7, CONDUCTOR_START = 7, CONDUCTOR_END = 17;

    enum Recipe {
        LAVA("minecraft:lava", "pahoehoe_lava"),
        COOLANT("ic2ma:hot_coolant", "coolant");

        final String input, output;
        Recipe(String input, String output) {
            this.input = input;
            this.output = output;
        }
        int heatPerMb() {
            return this == COOLANT ? HeatTransferRates.hotCoolantHuPerMb() : HeatTransferRates.lavaHuPerMb();
        }
    }

    private LiquidHeatExchange() { }

    static Recipe recipe(String input) {
        for (Recipe recipe : Recipe.values()) if (recipe.input.equals(input)) return recipe;
        return null;
    }

    static int bandwidth(int conductors) { return 10 * Math.max(0, Math.min(CONDUCTOR_END - CONDUCTOR_START, conductors)); }

    static int batch(int hotAmount, int coldAmount, boolean compatible, int heatSpace, int heatPerMb) {
        if (!compatible || heatPerMb <= 0) return 0;
        return Math.max(0, Math.min(Math.min(hotAmount, TANK_CAPACITY - coldAmount), heatSpace / heatPerMb));
    }
}
