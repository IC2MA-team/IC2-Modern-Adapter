package com.shipovskijkorp.ic2modernadapter.creative;

import com.shipovskijkorp.ic2modernadapter.content.NativeContent;
import com.shipovskijkorp.ic2modernadapter.development.InDevContent;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** The creative catalogue is partitioned by the same manifest as the In Dev tooltip. */
public final class CreativeTabContent {
    public static final String DEV_TITLE_TRANSLATION_KEY = "itemGroup.ic2ma.dev";

    // These identities are supplied by the existing ore, tritium and dynamic fluid-cell providers.
    // In particular, a generic filled cell must have real fluid data, not an empty default stack.
    private static final Set<String> ADDITIONAL_ITEMS = Set.of(
            "silver_ore", "tritium_fuel_rod", "water_fluid_cell", "lava_fluid_cell", "filled_fluid_cell");
    private static final List<String> ORDER = buildOrder();

    private static List<String> buildOrder() {
        var ordered = new LinkedHashSet<>(NativeContent.CREATIVE_ITEMS);
        // Preserve the existing order and append native legacy items formerly hidden from the tab.
        // Once a marker is removed, these items move to the release tab without a second list edit.
        NativeContent.items().stream().map(NativeContent.Entry::id)
                .filter(path -> !ADDITIONAL_ITEMS.contains(path)).forEach(ordered::add);
        return List.copyOf(ordered);
    }

    public static boolean belongsToTab(String namespace, String path, boolean development) {
        return InDevContent.isItem(namespace, path) == development;
    }

    public static List<String> paths(boolean development) {
        return ORDER.stream().filter(path -> belongsToTab(NativeContent.NAMESPACE, path, development)).toList();
    }

    private CreativeTabContent() {}
}
