package com.shipovskijkorp.ic2modernadapter.content.item.tool;

import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WrenchHitGridTest {
    @Test void allSixFacesHaveTheSameWorldAlignedNineTargets() {
        for (Direction face : Direction.values()) {
            Direction west = face.getAxis() == Direction.Axis.X ? Direction.NORTH : Direction.WEST;
            Direction east = west.getOpposite();
            Direction below = face.getAxis() == Direction.Axis.Y ? Direction.NORTH : Direction.DOWN;
            Direction above = below.getOpposite();
            Direction far = face.getOpposite();
            double[] sample = {.12, .5, .88};
            Direction[][] expected = {{far, below, far}, {west, face, east}, {far, above, far}};
            for (int v = 0; v < 3; v++) {
                for (int u = 0; u < 3; u++) {
                    assertEquals(expected[v][u], select(face, sample[u], sample[v]), face + " cell " + u + ',' + v);
                }
            }
        }
    }

    @Test void quarterBoundariesBelongToEdgesAndCorners() {
        for (Direction face : Direction.values()) {
            Direction minU = face.getAxis() == Direction.Axis.X ? Direction.NORTH : Direction.WEST;
            Direction minV = face.getAxis() == Direction.Axis.Y ? Direction.NORTH : Direction.DOWN;
            assertEquals(minU, select(face, .25, .5));
            assertEquals(minU.getOpposite(), select(face, .75, .5));
            assertEquals(minV, select(face, .5, .25));
            assertEquals(minV.getOpposite(), select(face, .5, .75));
            assertEquals(face.getOpposite(), select(face, .25, .75));
            assertEquals(face, select(face, Math.nextUp(.25), Math.nextDown(.75)));
        }
    }

    private static Direction select(Direction face, double u, double v) {
        double depth = face.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1 : 0;
        return switch (face.getAxis()) {
            case X -> WrenchHitGrid.select(face, depth, v, u);
            case Y -> WrenchHitGrid.select(face, u, depth, v);
            case Z -> WrenchHitGrid.select(face, u, v, depth);
        };
    }
}
