package com.shipovskijkorp.ic2modernadapter.machine;

import java.util.Set;

/** Original blacklist from general.ini, mapped to flattened modern registry IDs. */
public final class RecyclerRules {
    public static final int CHANCE = 8;
    private static final Set<String> DEFAULT_BLACKLIST = Set.of("minecraft:glass_pane", "minecraft:stick", "minecraft:snowball", "minecraft:snow", "minecraft:snow_block",
            "ic2ma:wood_scaffold", "ic2ma:reinforced_wood_scaffold", "ic2ma:iron_scaffold", "ic2ma:reinforced_iron_scaffold");
    public static boolean producesScrap(String id, Set<String> blacklist, Set<String> whitelist) {
        return whitelist.isEmpty() ? !blacklist.contains(id) : whitelist.contains(id);
    }
    public static boolean producesScrap(String id) { return producesScrap(id, DEFAULT_BLACKLIST, Set.of()); }
    private RecyclerRules() { }
}
