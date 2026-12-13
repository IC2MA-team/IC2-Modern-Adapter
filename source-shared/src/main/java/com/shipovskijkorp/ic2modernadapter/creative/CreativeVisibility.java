package com.shipovskijkorp.ic2modernadapter.creative;

import com.shipovskijkorp.ic2modernadapter.content.NativeContent;
import java.util.List;
import java.util.Set;

/** Native catalogue membership, independent of development classification and stack creation. */
public final class CreativeVisibility {
    private static final List<String> ORDER = NativeContent.CREATIVE_ITEMS;
    private static final Set<String> STATIC_ITEMS = Set.copyOf(ORDER);

    // OreContent provides the additional stone/deepslate ores. FluidCellCreativeItems supplies
    // water, lava and other registered fluids with real contents, never an empty generic stack.
    private static final Set<String> ADDITIONAL_ITEMS = Set.of(
            "silver_ore", "deepslate_silver_ore", "deepslate_tin_ore", "deepslate_lead_ore",
            "deepslate_uranium_ore", "water_fluid_cell", "lava_fluid_cell", "filled_fluid_cell");

    // Bucket items exposed by the fluid catalogue. Do not automatically expose
    // every newly registered bucket or any other item that merely exists in the registry.
    private static final Set<String> FLUID_BUCKETS = Set.of(
            "uu_matter_bucket", "construction_foam_bucket", "coolant_bucket", "creosote_bucket",
            "hot_coolant_bucket", "pahoehoe_lava_bucket", "biomass_bucket", "biogas_bucket",
            "distilled_water_bucket", "superheated_steam_bucket", "steam_bucket", "hot_water_bucket",
            "weed_ex_bucket", "air_bucket", "hydrogen_bucket", "oxygen_bucket", "heavy_water_bucket",
            "milk_bucket");

    /** Membership in either creative tab, independent of development status. */
    public static boolean isVisible(String namespace, String path) {
        return NativeContent.NAMESPACE.equals(namespace)
                && (STATIC_ITEMS.contains(path) || ADDITIONAL_ITEMS.contains(path) || FLUID_BUCKETS.contains(path));
    }

    public static List<String> orderedStaticItems() {
        return ORDER;
    }

    private CreativeVisibility() {}
}
