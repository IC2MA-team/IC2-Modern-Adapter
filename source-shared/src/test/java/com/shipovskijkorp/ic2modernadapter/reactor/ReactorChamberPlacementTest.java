package com.shipovskijkorp.ic2modernadapter.reactor;

import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReactorChamberPlacementTest {
    @Test void chamberRequiresOneAndOnlyOneAdjacentCore() {
        assertFalse(ReactorStructure.hasSingleChamberCore(side -> false));
        for (Direction side : Direction.values()) {
            assertTrue(ReactorStructure.hasSingleChamberCore(neighbor -> neighbor == side));
        }
        assertFalse(ReactorStructure.hasSingleChamberCore(side -> side == Direction.UP || side == Direction.EAST));
    }
}
