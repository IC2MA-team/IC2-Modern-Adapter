package com.shipovskijkorp.ic2modernadapter.fluid;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FluidCellMathTest {
    @Test
    void capacityIsExactlyOneBucket() {
        assertEquals(81_000L, FluidCellMath.CAPACITY_DROPLETS);
        assertEquals(1_000, FluidCellMath.toMillibuckets(FluidCellMath.CAPACITY_DROPLETS));
    }

    @Test
    void fillAcceptsOnlyRemainingCapacity() {
        assertEquals(81_000L, FluidCellMath.accepted(0L, 100_000L));
        assertEquals(40_500L, FluidCellMath.accepted(40_500L, 81_000L));
        assertEquals(0L, FluidCellMath.accepted(81_000L, 1L));
    }

    @Test
    void subMillibucketTransfersAreRejected() {
        assertEquals(0L, FluidCellMath.quantizeDroplets(80L));
        assertEquals(81L, FluidCellMath.quantizeDroplets(161L));
        assertEquals(0L, FluidCellMath.accepted(0L, 80L));
        assertEquals(162L, FluidCellMath.accepted(0L, 162L));
    }

    @Test
    void drainCannotRemoveMoreThanStored() {
        assertEquals(40_500L, FluidCellMath.drained(40_500L, 81_000L));
        assertEquals(19_926L, FluidCellMath.drained(40_500L, 20_000L));
        assertEquals(0L, FluidCellMath.drained(0L, 81_000L));
    }

    @Test
    void millibucketConversionsAreExactAndOverflowSafe() {
        assertEquals(1_000, FluidCellMath.toMillibuckets(81_000L));
        assertEquals(20_250L, FluidCellMath.toDroplets(250));
        assertEquals(3, FluidCellMath.toMillibuckets(243L));
        assertEquals(81_000L, FluidCellMath.toDroplets(Long.MAX_VALUE));
    }
}
