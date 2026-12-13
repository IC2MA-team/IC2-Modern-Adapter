package com.shipovskijkorp.ic2modernadapter.content;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class OriginalCreativeTabLayoutTest {
    private static final OriginalContentManifest MANIFEST = OriginalContentManifest.get();

    @Test
    void staticEntriesMatchIndependentSourceAudit() throws IOException {
        // Derived from the original registration and creative enumeration methods, not from
        // OriginalContentManifest or NativeContent.CREATIVE_ITEMS. This catches false positives
        // even if the registry manifest and the native allowlist are changed together.
        try (var stream = getClass().getResourceAsStream("/ic2ma/reference/creative-experimental-static.txt")) {
            assertTrue(stream != null, "Missing independently audited creative reference");
            try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                List<String> expected = reader.lines()
                        .map(String::strip).filter(line -> !line.isEmpty() && !line.startsWith("#"))
                        .toList();
                List<String> actual = OriginalCreativeTabLayout.entries().stream()
                        .map(e -> e.hasVariant() ? e.variantKey() : e.itemPath()).toList();
                assertEquals(expected.size(), Set.copyOf(expected).size(), "Duplicate audited identity");
                assertEquals(actual.size(), Set.copyOf(actual).size(), "Duplicate creative identity");
                assertEquals(new HashSet<>(expected), new HashSet<>(actual));
            }
        }
    }

    @Test
    void rootOrderCoversEveryRegisteredItemExactlyOnce() {
        List<String> order = OriginalCreativeTabLayout.rootItemOrder();
        assertEquals(MANIFEST.registries().items().size(), order.size());
        assertEquals(new HashSet<>(MANIFEST.registries().items()), new HashSet<>(order));
        assertEquals(order.size(), new HashSet<>(order).size());
    }

    @Test
    void preservesReferenceBlocksItemsRegistrationOrder() {
        List<String> order = OriginalCreativeTabLayout.rootItemOrder();
        assertEquals(List.of(
                "te", "resource", "leaves", "rubber_wood", "sapling", "scaffold", "fence",
                "sheet", "glass", "foam", "wall", "mining_pipe", "reinforced_door",
                "refractory_bricks"), order.subList(0, 14));
        assertTrue(order.indexOf("advanced_batpack") > order.indexOf("milk"));
        assertTrue(order.indexOf("rotor_steel") < order.indexOf("rotor_carbon"));
        assertTrue(order.indexOf("dynamite") > order.indexOf("rotor_carbon"));
        assertTrue(order.indexOf("remote") > order.indexOf("dynamite_sticky"));
        assertTrue(order.indexOf("pipe") > order.indexOf("remote"));
    }

    @Test
    void finiteVariantsExpandInManifestOrderAfterVisibilityFiltering() {
        List<String> cableVariants = OriginalCreativeTabLayout.entries().stream()
                .filter(entry -> entry.itemPath().equals("cable"))
                .map(OriginalCreativeTabLayout.Entry::variantKey)
                .toList();
        assertEquals(MANIFEST.stackVariants("cable").stream()
                .filter(OriginalContentManifest.StackVariant::creativeVisible)
                .map(OriginalContentManifest.StackVariant::key)
                .toList(), cableVariants);
    }

    @Test
    void experimentalTabExcludesHiddenLegacyContent() {
        var exposedRoots = OriginalCreativeTabLayout.entries().stream()
                .map(OriginalCreativeTabLayout.Entry::itemPath)
                .collect(java.util.stream.Collectors.toSet());

        // ItemClassicCell subtypes are disabled in the Experimental release profile.
        assertFalse(exposedRoots.contains("cell"));
        // Debug hides its tab outside development; booze always hides its tab.
        assertFalse(exposedRoots.contains("debug_item"));
        assertFalse(exposedRoots.contains("booze_mug"));
        // The original only emits seed bags populated with crop data.
        assertFalse(exposedRoots.contains("crop_seed_bag"));
        assertEquals(List.of("mug/empty", "mug/cold_coffee", "mug/dark_coffee", "mug/coffee"),
                OriginalCreativeTabLayout.entries().stream().filter(e -> e.itemPath().equals("mug"))
                        .map(OriginalCreativeTabLayout.Entry::variantKey).toList());
        // These legacy nuclear enum values are genuinely enumerated by the supplied source.
        // Hiding them is IC2MA's own policy, not a change to the original reference.
        for (String key : List.of("nuclear/near_depleted_uranium", "nuclear/re_enriched_uranium")) {
            assertTrue(OriginalCreativeTabLayout.entries().stream().anyMatch(e -> key.equals(e.variantKey())), key);
        }

        // The Experimental profile disables these classes even though they are registered.
        for (String path : List.of("lappack", "heatpack", "depleted_isotope_fuel_rod")) {
            assertFalse(exposedRoots.contains(path), path);
        }
        // BlockMiningPipe.getSubBlocks() explicitly skips the tip.
        assertFalse(OriginalCreativeTabLayout.entries().stream()
                .anyMatch(entry -> "mining_pipe/tip".equals(entry.variantKey())));
        assertTrue(OriginalCreativeTabLayout.entries().stream()
                .anyMatch(entry -> "mining_pipe/pipe".equals(entry.variantKey())));

        // ItemFluidCell.getSubItems() deliberately enumerates every registered fluid.
        assertTrue(OriginalCreativeTabLayout.entries().stream()
                .anyMatch(entry -> "fluid_cell/construction_foam".equals(entry.variantKey())));
        assertTrue(OriginalCreativeTabLayout.entries().stream()
                .anyMatch(entry -> "fluid_cell/uu_matter".equals(entry.variantKey())));
    }

    @Test
    void referenceCatalogueStillKeepsHiddenLegacyIdentitiesAvailable() {
        assertTrue(OriginalCreativeTabLayout.allEntries().stream()
                .anyMatch(entry -> entry.itemPath().equals("cell")));
        assertTrue(OriginalCreativeTabLayout.allEntries().stream()
                .anyMatch(entry -> entry.itemPath().equals("debug_item")));
        assertTrue(OriginalCreativeTabLayout.allEntries().stream()
                .anyMatch(entry -> entry.itemPath().equals("booze_mug")));
        for (String path : List.of("lappack", "heatpack", "depleted_isotope_fuel_rod")) {
            assertTrue(OriginalCreativeTabLayout.allEntries().stream()
                    .anyMatch(entry -> entry.itemPath().equals(path)), path);
        }
        assertTrue(OriginalCreativeTabLayout.allEntries().stream()
                .anyMatch(entry -> "mining_pipe/tip".equals(entry.variantKey())));
    }

    @Test
    void retiredBasaltIsAbsentFromBothCataloguesButItsIndexIsReserved() {
        assertFalse(OriginalCreativeTabLayout.entries().stream()
                .anyMatch(entry -> VanillaBasalt.LEGACY_KEY.equals(entry.variantKey())));
        assertFalse(OriginalCreativeTabLayout.allEntries().stream()
                .anyMatch(entry -> VanillaBasalt.LEGACY_KEY.equals(entry.variantKey())));
        assertEquals(0, MANIFEST.stackVariantIndex(VanillaBasalt.LEGACY_KEY));
        assertEquals(1, MANIFEST.stackVariantIndex("resource/lead_ore"));
        assertEquals(2, MANIFEST.stackVariantIndex("resource/tin_ore"));
    }

    @Test
    void fluidsHaveNoInventoryBlockEntriesInEitherCatalogue() {
        for (String fluid : MANIFEST.registries().fluidPaths()) {
            assertTrue(MANIFEST.registries().blocks().contains(fluid));
            assertFalse(MANIFEST.registries().runtimeItems().contains(fluid));
            assertFalse(MANIFEST.registries().runtimeBlockItems().contains(fluid));
            assertFalse(OriginalCreativeTabLayout.entries().stream().anyMatch(e -> e.itemPath().equals(fluid)));
            assertFalse(OriginalCreativeTabLayout.allEntries().stream().anyMatch(e -> e.itemPath().equals(fluid)));
        }
    }

    @Test
    void usesOriginalTabIdentity() {
        assertEquals("itemGroup.IC2", OriginalCreativeTabLayout.TITLE_TRANSLATION_KEY);
        assertEquals("mining_laser", OriginalCreativeTabLayout.ICON_ITEM_PATH);
    }
}
