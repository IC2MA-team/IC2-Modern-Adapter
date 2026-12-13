package com.shipovskijkorp.ic2modernadapter.explosive;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExplosiveActivationTest {
    @Test void onlyItntPrimesOnPlayerRemoval() {
        assertTrue(ExplosiveKind.ITNT.primesOnRemoval());
        assertFalse(ExplosiveKind.NUKE.primesOnRemoval());
    }

    @Test void unchangedRedstoneCannotRetryAFailedIgnition() {
        var input = new ExplosiveRedstoneInput();
        assertFalse(input.initialized());
        assertFalse(input.update(0));
        assertTrue(input.initialized());
        for (int strength = 1; strength <= 15; strength++) {
            assertTrue(input.update(strength));
            assertFalse(input.update(strength));
        }
        assertFalse(input.update(0));
        assertTrue(input.update(15));
        assertFalse(input.update(15));
    }

    @Test void firstRedstoneSampleAlsoWorksForLoadedPoweredBlocks() {
        for (int strength = 0; strength <= 15; strength++) {
            var input = new ExplosiveRedstoneInput();
            assertEquals(strength > 0, input.update(strength));
            assertFalse(input.update(strength));
            assertTrue(input.initialized());
        }
    }
}
