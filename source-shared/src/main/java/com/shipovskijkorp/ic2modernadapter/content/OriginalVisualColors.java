package com.shipovskijkorp.ic2modernadapter.content;


/** Original IC2 tint multipliers required by models used by the visual placeholder milestone. */
public final class OriginalVisualColors {
    public static final int WHITE = 0xFFFFFFFF;
    public static final int WATER_SHEET = 0xFF3F76E4;
    public static final int RUBBER_LEAVES = 0xFF669944;
    public static final int PIPE_BRONZE = 0xFFF05111;
    public static final int PIPE_STEEL = 0xFF808080;
    public static final int PUMP_COVER_LV = 0xFF00FF00;
    public static final int PUMP_COVER_MV = 0xFFFFFF00;

    public static int te(String path) {
        return switch (path) {
            case "wooden_storage_box" -> 0xFF9F844D;
            case "iron_storage_box" -> 0xFFC8C8C8;
            case "bronze_storage_box" -> 0xFFFF8000;
            case "steel_storage_box" -> 0xFF808080;
            default -> WHITE;
        };
    }
    public static int pipe(String path) {
        if (!NativeContent.inGroup(path, NativeContent.Group.TRANSPORT_PIPE)) return WHITE;
        return path.endsWith("_bronze_pipe") ? PIPE_BRONZE : PIPE_STEEL;
    }
    public static int cover(String path, int tintIndex) {
        if (tintIndex != 1) return WHITE;
        return switch (path) {
            case "pump_lv_cover" -> PUMP_COVER_LV;
            case "pump_mv_cover" -> PUMP_COVER_MV;
            default -> WHITE;
        };
    }
    public static int miscResource(String path, int tintIndex) {
        return tintIndex == 0 && "water_sheet".equals(path) ? WATER_SHEET : WHITE;
    }

    private OriginalVisualColors() {
    }
}
