package com.shipovskijkorp.ic2modernadapter.content.item.tool;

import net.minecraft.core.Direction;

/** Aiming coordinates on the two world axes tangent to the clicked face. */
public final class WrenchHitGrid {
    public static final double LOW = 0.25;
    public static final double HIGH = 0.75;

    private WrenchHitGrid() {}

    public static Direction select(Direction face, double x, double y, double z) {
        Direction horizontal = face.getAxis() == Direction.Axis.X
                ? edge(z, Direction.NORTH, Direction.SOUTH) : edge(x, Direction.WEST, Direction.EAST);
        Direction vertical = face.getAxis() == Direction.Axis.Y
                ? edge(z, Direction.NORTH, Direction.SOUTH) : edge(y, Direction.DOWN, Direction.UP);
        if (horizontal != null && vertical != null) return face.getOpposite();
        if (horizontal != null) return horizontal;
        return vertical != null ? vertical : face;
    }

    private static Direction edge(double coordinate, Direction lower, Direction higher) {
        if (coordinate <= LOW) return lower;
        if (coordinate >= HIGH) return higher;
        return null;
    }
}
