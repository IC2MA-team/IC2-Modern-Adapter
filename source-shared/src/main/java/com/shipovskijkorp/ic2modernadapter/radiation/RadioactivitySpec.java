package com.shipovskijkorp.ic2modernadapter.radiation;

import java.util.Map;
import java.util.Set;

/** Original IC2 radioactive inventory exposure values for item stacks. */
public record RadioactivitySpec(int durationTicks, int amplifier) {
    private static final int TICKS_PER_SECOND = 20;
    private static final RadioactivitySpec FUEL_ROD_EXPOSURE = new RadioactivitySpec(200, 100);
    private static final Set<String> RADIOACTIVE_FUEL_RODS = Set.of(
            "uranium_fuel_rod",
            "dual_uranium_fuel_rod",
            "quad_uranium_fuel_rod",
            "mox_fuel_rod",
            "dual_mox_fuel_rod",
            "quad_mox_fuel_rod");

    private static final Map<String, RadioactivitySpec> NUCLEAR_RESOURCES = Map.ofEntries(
            entry("enriched_uranium", 60, 100),
            entry("uranium_235", 150, 100),
            entry("uranium_238", 10, 90),
            entry("plutonium", 150, 100),
            entry("mox_fuel", 300, 100),
            entry("small_uranium_235", 150, 100),
            entry("small_uranium_238", 10, 90),
            entry("small_plutonium", 150, 100),
            entry("uranium_pellet", 60, 100),
            entry("mox_pellet", 300, 100),
            entry("rtg_pellet", 2, 90),
            entry("depleted_uranium_fuel_rod", 10, 100),
            entry("depleted_dual_uranium_fuel_rod", 10, 100),
            entry("depleted_quad_uranium_fuel_rod", 10, 100),
            entry("depleted_mox_fuel_rod", 10, 100),
            entry("depleted_dual_mox_fuel_rod", 10, 100),
            entry("depleted_quad_mox_fuel_rod", 10, 100),
            entry("near_depleted_uranium_fuel_rod", 15, 100),
            entry("re_enriched_uranium_fuel_rod", 30, 100));

    public static RadioactivitySpec forItemPath(String itemPath) {
        if (itemPath == null) return null;
        return RADIOACTIVE_FUEL_RODS.contains(itemPath) ? FUEL_ROD_EXPOSURE : NUCLEAR_RESOURCES.get(itemPath);
    }

    public static Map<String, RadioactivitySpec> nuclearResources() {
        return NUCLEAR_RESOURCES;
    }

    public static Set<String> radioactiveFuelRods() {
        return RADIOACTIVE_FUEL_RODS;
    }

    private static Map.Entry<String, RadioactivitySpec> entry(String path, int seconds, int amplifier) {
        return Map.entry(path, new RadioactivitySpec(seconds * TICKS_PER_SECOND, amplifier));
    }
}
