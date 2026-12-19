package com.shipovskijkorp.ic2modernadapter.power;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LiquidHeatExchangeTest {
    @Test void coolingUsesTheTwoRegisteredRecipes() {
        var coolant = LiquidHeatExchange.recipe("ic2ma:hot_coolant");
        var lava = LiquidHeatExchange.recipe("minecraft:lava");
        assertEquals("coolant", coolant.output);
        assertEquals("pahoehoe_lava", lava.output);
        assertEquals(20, coolant.heatPerMb());
        assertEquals(20, lava.heatPerMb());
        assertNull(LiquidHeatExchange.recipe("ic2ma:hot_water"));
        assertNull(LiquidHeatExchange.recipe("minecraft:water"));
        assertNull(LiquidHeatExchange.recipe("ic2ma:coolant"));
    }

    @Test void tenConductorsBoundTheHeatOutput() {
        assertEquals(0, LiquidHeatExchange.bandwidth(0));
        assertEquals(10, LiquidHeatExchange.bandwidth(1));
        assertEquals(100, LiquidHeatExchange.bandwidth(10));
        assertEquals(100, LiquidHeatExchange.bandwidth(11));
    }

    @Test void batchesRequireEnoughHeatSpaceAndPreserveFluidVolumeAtCapacity() {
        assertEquals(5, LiquidHeatExchange.batch(2000, 0, true, 100, 20));
        assertEquals(1, LiquidHeatExchange.batch(2000, 1999, true, 100, 20));
        assertEquals(1, LiquidHeatExchange.batch(1, 0, true, 100, 20));
        assertEquals(0, LiquidHeatExchange.batch(2000, 2000, true, 100, 20));
        assertEquals(0, LiquidHeatExchange.batch(2000, 0, true, 19, 20));
        int heatPerMb = LiquidHeatExchange.Recipe.COOLANT.heatPerMb();
        // One conductor's buffer cannot hold one millibucket's heat; two can.
        assertEquals(0, LiquidHeatExchange.batch(2000, 0, true, LiquidHeatExchange.bandwidth(1), heatPerMb));
        assertEquals(1, LiquidHeatExchange.batch(2000, 0, true, LiquidHeatExchange.bandwidth(2), heatPerMb));
        assertEquals(0, LiquidHeatExchange.batch(2000, 0, true, 100, 0));
        assertEquals(0, LiquidHeatExchange.batch(2000, 1000, false, 100, 20));
    }

    @Test void tankSizesAndPowerPathsMatch() {
        var spec = PowerUnitSpec.LIQUID_EXCHANGER;
        assertEquals(2000, spec.tankCapacity);
        assertEquals(2000, spec.outputTankCapacity());
        assertTrue(spec.fluidFuel());
        assertTrue(spec.utility());
        assertFalse(spec.electricSink());
        assertEquals(17, spec.slots);
        for (int i = 7; i < 17; i++) assertEquals(1, PowerUnitBlockEntityBase.slotLimit(spec, i));
    }
}
