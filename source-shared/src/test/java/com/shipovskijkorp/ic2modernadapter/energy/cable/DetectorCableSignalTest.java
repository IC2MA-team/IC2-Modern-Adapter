package com.shipovskijkorp.ic2modernadapter.energy.cable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DetectorCableSignalTest {
    @Test
    void samplesOnceEveryThirtyTwoTicksAndHoldsTheLastReading() {
        var detector = new DetectorCableSignal();
        for (int tick = 1; tick < 32; tick++) {
            assertFalse(detector.advance());
        }
        assertTrue(detector.advance());
        detector.sample(4096);
        for (int tick = 1; tick < 32; tick++) {
            assertFalse(detector.advance());
            assertEquals(15, detector.redstone());
            assertEquals(7, detector.comparator());
        }
        assertTrue(detector.advance());
        detector.sample(0);
        assertEquals(0, detector.redstone());
        assertEquals(0, detector.comparator());
    }

    @Test
    void weakOutputAndComparatorScaleIndependently() {
        var detector = new DetectorCableSignal();
        detector.sample(1);
        assertEquals(15, detector.redstone());
        assertEquals(0, detector.comparator());
        detector.sample(546);
        assertEquals(0, detector.comparator());
        detector.sample(547);
        assertEquals(1, detector.comparator());
        detector.sample(8191);
        assertEquals(14, detector.comparator());
        detector.sample(8192);
        assertEquals(15, detector.comparator());
        detector.sample(16384);
        assertEquals(15, detector.comparator());
        detector.sample(-1);
        assertEquals(0, detector.redstone());
        assertEquals(0, detector.comparator());
    }

    @Test
    void aRecreatedDetectorStartsWithNoSignalAndAFreshSamplingInterval() {
        var old = new DetectorCableSignal();
        old.sample(8192);
        assertFalse(old.advance());

        var reloaded = new DetectorCableSignal();
        assertEquals(0, reloaded.redstone());
        assertEquals(0, reloaded.comparator());
        for (int tick = 1; tick < 32; tick++) {
            assertFalse(reloaded.advance());
        }
        assertTrue(reloaded.advance());
    }
}
