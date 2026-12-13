package com.shipovskijkorp.ic2modernadapter.reactor;

import java.util.LinkedHashMap;
import java.util.Map;

/** Gameplay parameters of the IC2 Experimental reactor, independent of Minecraft APIs. */
public record ReactorComponent(Kind kind, int capacity, int a, int b, boolean mox, float modifier) {
    public enum Kind { FUEL, STORAGE, VENT, SPREAD, EXCHANGER, REFLECTOR, PLATING, CONDENSATOR, HEATPACK, BREEDER }
    private static final Map<String, ReactorComponent> COMPONENTS = new LinkedHashMap<>();
    static {
        for (int i : new int[]{1, 2, 4}) {
            String prefix = i == 1 ? "" : i == 2 ? "dual_" : "quad_";
            COMPONENTS.put(prefix + "uranium_fuel_rod", new ReactorComponent(Kind.FUEL, 20000, i, 0, false, 1));
            COMPONENTS.put(prefix + "mox_fuel_rod", new ReactorComponent(Kind.FUEL, 10000, i, 0, true, 1));
        }
        add("heat_storage", Kind.STORAGE, 10000, 0, 0);
        add("tri_heat_storage", Kind.STORAGE, 30000, 0, 0);
        add("hex_heat_storage", Kind.STORAGE, 60000, 0, 0);
        add("heat_vent", Kind.VENT, 1000, 6, 0);
        add("reactor_heat_vent", Kind.VENT, 1000, 5, 5);
        add("overclocked_heat_vent", Kind.VENT, 1000, 20, 36);
        add("advanced_heat_vent", Kind.VENT, 1000, 12, 0);
        add("component_heat_vent", Kind.SPREAD, 0, 4, 0);
        add("heat_exchanger", Kind.EXCHANGER, 2500, 12, 4);
        add("reactor_heat_exchanger", Kind.EXCHANGER, 5000, 0, 72);
        add("component_heat_exchanger", Kind.EXCHANGER, 5000, 36, 0);
        add("advanced_heat_exchanger", Kind.EXCHANGER, 10000, 24, 8);
        add("neutron_reflector", Kind.REFLECTOR, 30000, 0, 0);
        add("thick_neutron_reflector", Kind.REFLECTOR, 120000, 0, 0);
        add("iridium_reflector", Kind.REFLECTOR, 0, 0, 0);
        plating("plating", 1000, .95F);
        plating("heat_plating", 2000, .99F);
        plating("containment_plating", 500, .90F);
        add("rsh_condensator", Kind.CONDENSATOR, 20000, 0, 0);
        add("lzh_condensator", Kind.CONDENSATOR, 100000, 0, 0);
        add("heatpack", Kind.HEATPACK, 0, 1000, 1);
        add("lithium_fuel_rod", Kind.BREEDER, 10000, 0, 0);
        add("depleted_isotope_fuel_rod", Kind.BREEDER, 10000, 1, 0);
    }
    private static void add(String path, Kind kind, int capacity, int a, int b) {
        COMPONENTS.put(path, new ReactorComponent(kind, capacity, a, b, false, 1));
    }
    private static void plating(String path, int heat, float modifier) {
        COMPONENTS.put(path, new ReactorComponent(Kind.PLATING, 0, heat, 0, false, modifier));
    }
    public static ReactorComponent find(String path) { return COMPONENTS.get(path); }
    public static java.util.Set<String> paths() { return java.util.Collections.unmodifiableSet(COMPONENTS.keySet()); }
    public boolean storesHeat() { return switch (kind) { case STORAGE, VENT, EXCHANGER, CONDENSATOR -> true; default -> false; }; }
    /** Legacy fuel metadata is binary: fresh or used, not elapsed reactor cycles. */
    public int recipeMetadata(int wear) { return kind == Kind.FUEL ? (wear > 0 ? 1 : 0) : wear; }
    public int stackLimit() { return 64; }
    public String depletedKey() { return "depleted_" + (a == 2 ? "dual_" : a == 4 ? "quad_" : "") + (mox ? "mox" : "uranium") + "_fuel_rod"; }
}
