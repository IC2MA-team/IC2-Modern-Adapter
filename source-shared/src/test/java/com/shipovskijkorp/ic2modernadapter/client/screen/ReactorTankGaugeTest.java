package com.shipovskijkorp.ic2modernadapter.client.screen;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReactorTankGaugeTest {
    private static final int CAPACITY = 10_000;

    @Test void columnsMatchTheTankApertures() {
        assertEquals(new ReactorTankGauge(10, 54, 12, 47), ReactorTankGauge.COLD);
        assertEquals(new ReactorTankGauge(190, 54, 12, 47), ReactorTankGauge.HOT);
    }

    @Test void hoverIncludesLegacyEdgesButNotTheFrame() {
        for (ReactorTankGauge gauge : new ReactorTankGauge[] { ReactorTankGauge.COLD, ReactorTankGauge.HOT }) {
            assertTrue(gauge.hovered(gauge.x(), 54));
            assertTrue(gauge.hovered(gauge.x() + 11, 100));
            assertFalse(gauge.hovered(gauge.x(), 53));
            assertTrue(gauge.hovered(gauge.x(), 101));
            assertFalse(gauge.hovered(gauge.x(), 102));
            assertFalse(gauge.hovered(gauge.x() - 1, 54));
            assertTrue(gauge.hovered(gauge.x() + 12, 54));
            assertFalse(gauge.hovered(gauge.x() + 13, 54));
        }
    }

    @Test void fillStartsAtTheBottomAndStaysInsideEachTank() {
        for (ReactorTankGauge gauge : new ReactorTankGauge[] { ReactorTankGauge.COLD, ReactorTankGauge.HOT }) {
            assertEquals(101, gauge.fillTop(0, CAPACITY));
            assertEquals(101, gauge.fillTop(-1, CAPACITY));
            assertEquals(100, gauge.fillTop(1, CAPACITY));
            assertEquals(78, gauge.fillTop(5_000, CAPACITY));
            assertEquals(55, gauge.fillTop(9_999, CAPACITY));
            assertEquals(54, gauge.fillTop(CAPACITY, CAPACITY));
            assertEquals(54, gauge.fillTop(Integer.MAX_VALUE, CAPACITY));
            assertEquals(101, gauge.fillTop(1, 0));
            int previous = 101;
            for (int amount = 0; amount <= CAPACITY; amount++) {
                int top = gauge.fillTop(amount, CAPACITY);
                assertTrue(top >= 54 && top <= previous, "fill at " + amount + " mB");
                previous = top;
            }
        }
    }
}
