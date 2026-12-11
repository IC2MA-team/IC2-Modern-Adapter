package com.shipovskijkorp.ic2modernadapter.power;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WaterMillLogicTest {
    @Test
    void passiveWaterAccumulatesOneHundredMicroEuPerEu() {
        WaterMillLogic.PassiveOutput flow = WaterMillLogic.accumulate(26, 0);
        assertEquals(0, flow.energy());
        assertEquals(26, flow.microStorage());

        flow = WaterMillLogic.accumulate(26, flow.microStorage());
        assertEquals(0, flow.energy());
        assertEquals(52, flow.microStorage());

        flow = WaterMillLogic.accumulate(26, flow.microStorage());
        assertEquals(0, flow.energy());
        assertEquals(78, flow.microStorage());

        flow = WaterMillLogic.accumulate(26, flow.microStorage());
        assertEquals(1, flow.energy());
        assertEquals(4, flow.microStorage());
    }

    @Test
    void fuelBufferAcceptsOnlyWholeFiveHundredTickBatches() {
        assertTrue(WaterMillLogic.canAcceptContainer(0));
        assertTrue(WaterMillLogic.canAcceptContainer(1500));
        assertFalse(WaterMillLogic.canAcceptContainer(1501));
        assertFalse(WaterMillLogic.canAcceptContainer(2000));
    }

    @Test
    void classicWaterCellsAreConsumedAndProduceTwoEuPerTick() {
        assertFalse(WaterMillLogic.returnsContainer("water_cell", true));
        assertEquals(2, WaterMillLogic.containerOutputRate(false));
        assertTrue(WaterMillLogic.canConsumeContainer(0, 64, false));
    }

    @Test
    void bucketsAndFluidCellsReturnTheirEmptyContainerAndProduceOneEuPerTick() {
        assertTrue(WaterMillLogic.returnsContainer("water_fluid_cell", true));
        assertTrue(WaterMillLogic.returnsContainer("", true));
        assertEquals(1, WaterMillLogic.containerOutputRate(true));
        assertTrue(WaterMillLogic.canConsumeContainer(0, 1, true));
        assertFalse(WaterMillLogic.canConsumeContainer(0, 2, true));
    }

    @Test
    void storedFuelContinuesToConvertEvenWhenOutputCannotBeStored() {
        assertFalse(WaterMillLogic.canConvert(0));
        assertTrue(WaterMillLogic.canConvert(1));
        assertTrue(WaterMillLogic.canConvert(2000));
    }

    @Test
    void bucketGaugeShowsRemainingFuelRatherThanNearbyWater() {
        assertEquals(0.0, WaterMillLogic.fuelRatio(0), 0.0001);
        assertEquals(0.5, WaterMillLogic.fuelRatio(1000), 0.0001);
        assertEquals(1.0, WaterMillLogic.fuelRatio(2000), 0.0001);
        assertEquals(0.0, WaterMillLogic.fuelRatio(-10), 0.0001);
        assertEquals(1.0, WaterMillLogic.fuelRatio(2500), 0.0001);
    }

    @Test
    void rotorSpeedUsesFuelOrNearbyWater() {
        assertEquals(1.0F, WaterMillLogic.rotorSpeed(1, 0), 0.0001F);
        assertEquals(0.52F, WaterMillLogic.rotorSpeed(0, 13), 0.0001F);
        assertEquals(0.0F, WaterMillLogic.rotorSpeed(0, 0), 0.0001F);
    }

    @Test
    void legacyMillsAndKineticGeneratorsExposeRotorVisuals() {
        assertFalse(PowerUnitSpec.WIND.rotor());
        assertFalse(PowerUnitSpec.WATER.rotor());
        assertTrue(PowerUnitSpec.WIND.rotorVisual());
        assertTrue(PowerUnitSpec.WATER.rotorVisual());
        assertTrue(PowerUnitSpec.WIND_KU.rotorVisual());
        assertTrue(PowerUnitSpec.WATER_KU.rotorVisual());
        assertFalse(PowerUnitSpec.SOLAR.rotorVisual());
    }
}
