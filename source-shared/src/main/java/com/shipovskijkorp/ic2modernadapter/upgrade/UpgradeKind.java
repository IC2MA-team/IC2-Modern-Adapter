package com.shipovskijkorp.ic2modernadapter.upgrade;

/** Stable IC2MA item IDs and the capabilities required by each module. */
public enum UpgradeKind {
    OVERCLOCKER("overclocker_upgrade", 1), TRANSFORMER("transformer_upgrade", 2),
    ENERGY_STORAGE("energy_storage_upgrade", 4), REDSTONE_INVERTER("redstone_inverter_upgrade", 8),
    EJECTOR("ejector_upgrade", 16), ADVANCED_EJECTOR("advanced_ejector_upgrade", 16),
    PULLING("pulling_upgrade", 32), ADVANCED_PULLING("advanced_pulling_upgrade", 32),
    FLUID_EJECTOR("fluid_ejector_upgrade", 64), FLUID_PULLING("fluid_pulling_upgrade", 128),
    REMOTE_INTERFACE("remote_interface_upgrade", 256);

    public final String id;
    final int property;
    UpgradeKind(String id, int property) { this.id = id; this.property = property; }
    public static UpgradeKind of(String id) {
        for (UpgradeKind kind : values()) if (kind.id.equals(id)) return kind;
        return null;
    }
    public boolean directional() { return property >= 16 && property <= 128; }
    public boolean advanced() { return this == ADVANCED_EJECTOR || this == ADVANCED_PULLING; }
    public boolean fluid() { return this == FLUID_EJECTOR || this == FLUID_PULLING; }
    public boolean pulling() { return this == PULLING || this == ADVANCED_PULLING || this == FLUID_PULLING; }
    public static int itemRate(int count) { return count <= 0 ? 0 : 1 << (2 * Math.min(4, count - 1)); }
    public static int fluidRate(int count) { return 50 * itemRate(count); }
    public static boolean allowsSide(int encoded, int side) { return encoded < 1 || encoded > 6 || encoded == side + 1; }
}
