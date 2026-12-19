package com.shipovskijkorp.ic2modernadapter.power;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SolidFireboxCombustionTest {
    @Test void coalProvidesFourHundredTicksAndEightThousandHeatAtDefaultBalance() {
        var firebox = new SolidFireboxCombustion();
        int rate = UtilityRules.solidHeat();
        assertEquals(20, rate);
        firebox.ignite(1600 / 4);
        for (int tick = 0; tick < 399; tick++) assertFalse(firebox.burn(rate));
        assertTrue(firebox.burn(rate)); // one opportunity to produce ash on completion
        assertFalse(firebox.burn(rate));
        assertEquals(8000, firebox.storedHeat());
        assertFalse(firebox.needsFuel());
    }

    @Test void heatExtractionHonorsTheTickBudgetAndSimulationDoesNotConsume() {
        var firebox = new SolidFireboxCombustion();
        firebox.restore(100, 400, 40);
        assertEquals(20, firebox.extract(100, 20, 0, true));
        assertEquals(40, firebox.storedHeat());
        assertEquals(7, firebox.extract(7, 20, 0, false));
        assertEquals(13, firebox.extract(100, 20, 7, false));
        assertEquals(0, firebox.extract(1, 20, 20, false));
        assertEquals(20, firebox.extract(100, 20, 0, false));
        assertEquals(0, firebox.storedHeat());
        assertFalse(firebox.needsFuel());
    }

    @Test void persistedBurnAndHeatResumeWithoutRefueling() {
        var firebox = new SolidFireboxCombustion();
        firebox.restore(1, 400, 7980);
        assertEquals(400, firebox.totalTicks());
        assertFalse(firebox.burn(0));
        assertEquals(1, firebox.remainingTicks());
        assertTrue(firebox.burn(20));
        for (int tick = 0; tick < 400; tick++) assertEquals(20, firebox.extract(100, 20, 0, false));
        assertTrue(firebox.needsFuel());
    }
}
