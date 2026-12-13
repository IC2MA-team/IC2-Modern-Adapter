package com.shipovskijkorp.ic2modernadapter.reactor;

/** Shared upgrade direction and transfer budget; independent of a loader. */
public record ReactorPortUpgrade(boolean pulling, int count, int direction) {
    public static ReactorPortUpgrade of(String variant, int count, int direction) {
        if (count < 1 || (!"fluid_pulling_upgrade".equals(variant) && !"fluid_ejector_upgrade".equals(variant))) return null;
        return new ReactorPortUpgrade("fluid_pulling_upgrade".equals(variant), Math.min(64, count), direction);
    }
    public int rate() { return 50 << (2 * Math.min(4, count - 1)); }
    public boolean allows(int side) { return direction < 1 || direction > 6 || direction == side + 1; }
}
