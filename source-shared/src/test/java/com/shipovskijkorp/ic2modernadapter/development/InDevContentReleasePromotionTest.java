package com.shipovskijkorp.ic2modernadapter.development;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class InDevContentReleasePromotionTest {
    @Test
    void implementedItemsAreNoLongerMarkedAsInDev() {
        assertFalse(InDevContent.isItem("ic2ma", "fertilizer"));
        assertFalse(InDevContent.isItem("ic2ma", "scrap_box"));
        for (String id : java.util.List.of("pump", "solar_distiller", "fluid_heat_generator", "solid_heat_generator", "rt_heat_generator", "liquid_heat_exchanger", "stirling_generator", "teleporter", "frequency_transmitter")) {
            assertFalse(InDevContent.isItem("ic2ma", id));
            assertFalse(!com.shipovskijkorp.ic2modernadapter.creative.CreativeTabContent.belongsToTab("ic2ma", id, false));
        }
    }
}
