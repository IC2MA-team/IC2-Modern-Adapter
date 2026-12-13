package com.shipovskijkorp.ic2modernadapter.content.block;

/** Physics and span limits of the IC2 construction sheets. */
public final class SheetRules {
    public static final int MAX_SPAN_SEARCH = 16;
    private SheetRules() {}
    public static boolean canBounce(double verticalSpeed) { return verticalSpeed <= -0.4; }
    public static double bounce(double verticalSpeed, boolean jump, boolean sneak) {
        return -verticalSpeed * (jump ? 1.3 : sneak ? 0.1 : 0.8);
    }
    public static boolean woolPassThrough(boolean sneak, double feet, double top, double stepHeight) {
        return sneak || feet < top - stepHeight;
    }
}
