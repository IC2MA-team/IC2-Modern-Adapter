package com.shipovskijkorp.ic2modernadapter.creative;

import com.shipovskijkorp.ic2modernadapter.content.ContentIds;
import com.shipovskijkorp.ic2modernadapter.content.NativeContent;
import com.shipovskijkorp.ic2modernadapter.content.OriginalContentManifest;
import com.shipovskijkorp.ic2modernadapter.content.OriginalCreativeTabLayout;
import com.shipovskijkorp.ic2modernadapter.development.InDevContent;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreativeTabContentTest {
    private static final String NAMESPACE = NativeContent.NAMESPACE;
    private static final Set<String> ADDITIONAL_ITEMS = Set.of(
            "silver_ore", "deepslate_silver_ore", "deepslate_tin_ore", "deepslate_lead_ore",
            "deepslate_uranium_ore", "water_fluid_cell", "lava_fluid_cell", "filled_fluid_cell");

    @Test
    void staticCatalogueMatchesOriginalVisibleNativeItems() {
        // Compare with the reference catalogue, not the native registry: its extra identities
        // must never become visible just because they have been implemented.
        Set<String> expected = ContentIds.items().stream()
                .filter(item -> OriginalCreativeTabLayout.entries().stream().anyMatch(original ->
                        original.itemPath().equals(item.originalRoot())
                                && Objects.equals(original.variantKey(), item.originalKey())))
                .map(ContentIds.Entry::id)
                .collect(Collectors.toSet());
        // Explicit IC2MA presentation overrides, not changes to original reference metadata.
        expected.add("lappack");
        expected.removeAll(Set.of("near_depleted_uranium_fuel_rod", "re_enriched_uranium_fuel_rod",
                "refined_iron_ingot", "uranium_ingot"));
        assertEquals(expected, new HashSet<>(NativeContent.CREATIVE_ITEMS));
        assertEquals(expected.size(), NativeContent.CREATIVE_ITEMS.size());
        for (String path : expected) {
            var entry = NativeContent.get(path);
            assertNotNull(entry, path);
            assertTrue(entry.item(), path);
        }
    }

    @Test
    void releaseAndDevelopmentPartitionOnlyTheVisibleCatalogueInStableOrder() {
        List<String> release = CreativeTabContent.paths(false);
        List<String> development = CreativeTabContent.paths(true);
        Set<String> all = new HashSet<>(release);
        assertEquals(all.size(), release.size());
        for (String path : development) assertTrue(all.add(path), "Duplicate across tabs: " + path);
        assertEquals(new HashSet<>(NativeContent.CREATIVE_ITEMS), all);
        for (boolean dev : List.of(false, true)) {
            assertEquals(NativeContent.CREATIVE_ITEMS.stream()
                            .filter(path -> InDevContent.isItem(NAMESPACE, path) == dev).toList(),
                    CreativeTabContent.paths(dev));
        }
        assertTrue(release.contains("mining_laser"));
        assertTrue(release.contains("pump"));
        assertFalse(development.contains("pump"));
        for (String path : List.of("mug", "cold_coffee_mug", "dark_coffee_mug", "coffee_mug")) {
            assertTrue(development.contains(path), path);
        }
    }

    @Test
    void lappackIsAnExplicitReleaseTabException() {
        List<String> release = CreativeTabContent.paths(false);
        assertTrue(release.contains("lappack"));
        assertEquals(release.indexOf("jetpack_electric") + 1, release.indexOf("lappack"));
        assertTrue(CreativeTabContent.belongsToTab(NAMESPACE, "lappack", false));
        assertFalse(CreativeTabContent.belongsToTab(NAMESPACE, "lappack", true));
        assertFalse(CreativeTabContent.paths(true).contains("lappack"));
    }

    @Test
    void legacyAndTechnicalItemsStayRegisteredButHiddenFromBothTabs() {
        for (String path : List.of("debug_item", "booze_mug", "empty_cell", "water_cell", "lava_cell",
                "air_cell", "electrolyzed_water_cell", "biofuel_cell", "coalfuel_cell", "bio_cell",
                "hydrated_coal_cell", "weed_ex_cell", "hydration_cell", "mining_pipe_tip",
                "heatpack", "depleted_isotope_fuel_rod", "tritium_fuel_rod", "crop_seed_bag",
                "near_depleted_uranium_fuel_rod", "re_enriched_uranium_fuel_rod",
                "refined_iron_ingot", "uranium_ingot")) {
            assertNotNull(NativeContent.get(path), path);
            for (boolean dev : List.of(false, true)) {
                assertFalse(CreativeTabContent.paths(dev).contains(path), path);
                assertFalse(CreativeTabContent.belongsToTab(NAMESPACE, path, dev), path);
            }
        }
    }

    @Test
    void steelAndEnrichedUraniumRemainInReleaseTab() {
        for (String path : List.of("steel_ingot", "enriched_uranium", "uranium_235", "uranium_238")) {
            assertTrue(CreativeTabContent.belongsToTab(NAMESPACE, path, false), path);
            assertFalse(CreativeTabContent.belongsToTab(NAMESPACE, path, true), path);
        }
    }

    @Test
    void experimentalReactorFuelAndSpentRodsRemainVisible() {
        for (String path : List.of("uranium_fuel_rod", "dual_uranium_fuel_rod", "quad_uranium_fuel_rod",
                "mox_fuel_rod", "dual_mox_fuel_rod", "quad_mox_fuel_rod", "lithium_fuel_rod",
                "depleted_uranium_fuel_rod", "depleted_dual_uranium_fuel_rod", "depleted_quad_uranium_fuel_rod",
                "depleted_mox_fuel_rod", "depleted_dual_mox_fuel_rod", "depleted_quad_mox_fuel_rod")) {
            assertTrue(CreativeTabContent.isVisible(NAMESPACE, path), path);
            assertTrue(CreativeTabContent.belongsToTab(NAMESPACE, path, false), path);
            assertFalse(CreativeTabContent.belongsToTab(NAMESPACE, path, true), path);
        }
    }

    @Test
    void additionalProvidersAreRestrictedToKnownOresCellsAndOriginalFluidBuckets() {
        Set<String> expected = new HashSet<>(NativeContent.CREATIVE_ITEMS);
        expected.addAll(ADDITIONAL_ITEMS);
        for (String fluid : OriginalContentManifest.get().registries().fluidPaths()) {
            expected.add(fluid + "_bucket");
        }
        for (String path : expected) {
            boolean dev = InDevContent.isItem(NAMESPACE, path);
            assertTrue(CreativeTabContent.belongsToTab(NAMESPACE, path, dev), path);
            assertFalse(CreativeTabContent.belongsToTab(NAMESPACE, path, !dev), path);
            assertFalse(CreativeTabContent.belongsToTab("minecraft", path, false), path);
            assertFalse(CreativeTabContent.belongsToTab("minecraft", path, true), path);
        }
        for (NativeContent.Entry entry : NativeContent.items()) {
            assertEquals(expected.contains(entry.id()),
                    CreativeTabContent.belongsToTab(NAMESPACE, entry.id(), false)
                            || CreativeTabContent.belongsToTab(NAMESPACE, entry.id(), true), entry.id());
        }
        for (String path : ADDITIONAL_ITEMS) {
            assertFalse(CreativeTabContent.paths(false).contains(path), path);
            assertFalse(CreativeTabContent.paths(true).contains(path), path);
        }
        for (String path : List.of("future_machine", "future_bucket", "deepslate_fake_ore")) {
            assertFalse(CreativeTabContent.belongsToTab(NAMESPACE, path, false), path);
            assertFalse(CreativeTabContent.belongsToTab(NAMESPACE, path, true), path);
        }
    }
}
