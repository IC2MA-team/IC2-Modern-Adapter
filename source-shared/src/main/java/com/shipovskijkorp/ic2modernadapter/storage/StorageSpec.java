package com.shipovskijkorp.ic2modernadapter.storage;

/** Capacities, layout and material parameters measured against IC2 2.8.222. */
public enum StorageSpec {
    WOOD_BOX("wooden_storage_box", 27, 0, 1, 10),
    IRON_BOX("iron_storage_box", 45, 0, 1, 15),
    BRONZE_BOX("bronze_storage_box", 45, 0, 1, 15),
    STEEL_BOX("steel_storage_box", 63, 0, 2, 20),
    IRIDIUM_BOX("iridium_storage_box", 126, 0, 3, 100),
    BRONZE_TANK("bronze_tank", 0, 32000, 3, 15),
    IRON_TANK("iron_tank", 0, 32000, 3, 15),
    STEEL_TANK("steel_tank", 0, 128000, 4, 20),
    IRIDIUM_TANK("iridium_tank", 0, 1024000, 5, 100),
    TANK("tank", 4, 24000, 2, 10),
    PERSONAL_SAFE("personal_chest", 54, 0, -1, 3_600_000);

    public final String id;
    public final int slots, capacity;
    public final float hardness, resistance;
    StorageSpec(String id, int slots, int capacity, float hardness, float resistance) {
        this.id = id; this.slots = slots; this.capacity = capacity;
        this.hardness = hardness; this.resistance = resistance;
    }
    public boolean box() { return capacity == 0; }
    public boolean portable() { return this != TANK && this != PERSONAL_SAFE; }
    public int columns() { return this == IRIDIUM_BOX ? 18 : 9; }
    public int rows() { return box() ? slots / columns() : 0; }
    public int width() { return this == IRIDIUM_BOX ? 338 : 176; }
    public int height() { return this == PERSONAL_SAFE ? 222 : box() ? 112 + rows() * 18 : 166; }
    public int playerY() { return this == PERSONAL_SAFE ? 140 : height() - 82; }
    public static StorageSpec find(String path) {
        for (StorageSpec spec : values()) if (spec.id.equals(path)) return spec;
        return null;
    }
    public int fillAmount(int stored, int request) {
        return Math.min(Math.max(0, capacity - Math.max(0, stored)), Math.max(0, request));
    }
    public int drainAmount(int stored, int request) {
        return Math.min(Math.max(0, Math.min(capacity, stored)), Math.max(0, request));
    }
    public int comparator(int amount) {
        return this != TANK || amount <= 0 ? 0 : 1 + (int)(14L * Math.min(amount, capacity) / capacity);
    }
}
