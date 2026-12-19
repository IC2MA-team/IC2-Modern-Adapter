package com.shipovskijkorp.ic2modernadapter.reactor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReactorHeatConversionTest {
    @Test void coolantReusesVentedHeatWithoutGeneratingDirectEu() {
        var grid = new ReactorCycle.Cell[ReactorCycle.SLOTS];
        grid[0] = new ReactorCycle.Cell("uranium_fuel_rod", 0, 1);
        grid[1] = new ReactorCycle.Cell("heat_vent", 0, 1);
        var cycle = new ReactorCycle(grid, ReactorCycle.COLS, 0, true, true).run();
        assertEquals(0, cycle.euPerTick());
        assertEquals(new ReactorHeatConversion.Result(8, 160, 0, 0),
                ReactorHeatConversion.convert(cycle.emittedHeat(), 0, 1000, 10000, 20));
    }

    @Test void liquidHeatCostCanFollowConfiguredExchangerRates() {
        assertEquals(new ReactorHeatConversion.Result(5, 200, 0, 0),
                ReactorHeatConversion.convert(5, 0, 100, 100, 40, 40));
        assertEquals(new ReactorHeatConversion.Result(15, 300, 0, 0),
                ReactorHeatConversion.convert(5, 0, 100, 100, 20, 60));
    }

    @Test void unsupportedOrBlockedConversionReturnsHeatToHull() {
        assertEquals(new ReactorHeatConversion.Result(0, 0, 4, 17),
                ReactorHeatConversion.convert(4, 17, 100, 0, 20, 40));
        assertEquals(new ReactorHeatConversion.Result(0, 0, 4, 17),
                ReactorHeatConversion.convert(4, 17, 100, 100, 0, 40));
        assertEquals(new ReactorHeatConversion.Result(0, 0, 4, 0),
                ReactorHeatConversion.convert(4, 17, 100, 100, 20, 0));
    }
}
