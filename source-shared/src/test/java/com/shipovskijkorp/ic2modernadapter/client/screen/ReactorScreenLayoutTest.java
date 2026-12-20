package com.shipovskijkorp.ic2modernadapter.client.screen;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReactorScreenLayoutTest {
    @Test void heatAndModeHitboxesIncludeTheirLegacyEdges() {
        assertTrue(ReactorScreenLayout.heatHovered(6, 135));
        assertTrue(ReactorScreenLayout.heatHovered(108, 150));
        assertFalse(ReactorScreenLayout.heatHovered(109, 150));
        assertFalse(ReactorScreenLayout.heatHovered(6, 151));
        assertTrue(ReactorScreenLayout.modeHovered(5, 160));
        assertTrue(ReactorScreenLayout.modeHovered(23, 178));
        assertFalse(ReactorScreenLayout.modeHovered(24, 178));
        assertFalse(ReactorScreenLayout.modeHovered(5, 179));
    }

    @Test void heatUsesCapacityAndKeepsElectricPixelRounding() {
        assertEquals(29.41, ReactorScreenLayout.heatPercent(2941, 10000), 1e-10);
        assertEquals(29, ReactorScreenLayout.heatWidth(2960, 10000, false));
        assertEquals(30, ReactorScreenLayout.heatWidth(2960, 10000, true));
        assertEquals(100, ReactorScreenLayout.heatWidth(11000, 10000, true));
        assertEquals(0, ReactorScreenLayout.heatWidth(100, 0, true));
    }

    @Test void fluidLinesReachTheirFullLengthAtEightyFivePercentHeat() {
        assertEquals(0, ReactorScreenLayout.flowWidth(0, 10000));
        assertEquals(18, ReactorScreenLayout.flowWidth(1000, 10000));
        assertEquals(160, ReactorScreenLayout.flowWidth(8500, 10000));
        assertEquals(160, ReactorScreenLayout.flowWidth(8500, 10099));
        assertEquals(188, ReactorScreenLayout.flowWidth(10000, 10000));
        assertEquals(188, ReactorScreenLayout.flowWidth(Integer.MAX_VALUE, Integer.MAX_VALUE));
        assertEquals(0, ReactorScreenLayout.flowWidth(99, 99));
    }
}
