package com.shipovskijkorp.ic2modernadapter.radiation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class RadioactivitySpecTest {
    @Test
    void preservesOriginalNuclearResourceExposureValues() {
        assertExposure("enriched_uranium", 60, 100);
        assertExposure("uranium_235", 150, 100);
        assertExposure("uranium_238", 10, 90);
        assertExposure("plutonium", 150, 100);
        assertExposure("mox_fuel", 300, 100);
        assertExposure("rtg_pellet", 2, 90);
        assertExposure("near_depleted_uranium_fuel_rod", 15, 100);
        assertExposure("re_enriched_uranium_fuel_rod", 30, 100);
    }

    @Test
    void radioactiveFuelRodsUseOriginalInventoryExposure() {
        for (String itemPath : RadioactivitySpec.radioactiveFuelRods()) {
            RadioactivitySpec spec = RadioactivitySpec.forItemPath(itemPath);
            assertEquals(200, spec.durationTicks());
            assertEquals(100, spec.amplifier());
        }
    }

    @Test
    void nonRadioactiveItemsAreIgnored() {
        assertNull(RadioactivitySpec.forItemPath("uranium_ore"));
        assertNull(RadioactivitySpec.forItemPath("uranium_dust"));
        assertNull(RadioactivitySpec.forItemPath("unknown"));
        assertNull(RadioactivitySpec.forItemPath("iodine_tablet"));
    }

    private static void assertExposure(String variantKey, int seconds, int amplifier) {
        RadioactivitySpec spec = RadioactivitySpec.forItemPath(variantKey);
        assertEquals(seconds * 20, spec.durationTicks());
        assertEquals(amplifier, spec.amplifier());
    }
}
