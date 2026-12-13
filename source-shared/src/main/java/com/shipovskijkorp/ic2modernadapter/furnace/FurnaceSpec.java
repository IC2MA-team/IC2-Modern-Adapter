package com.shipovskijkorp.ic2modernadapter.furnace;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Implemented IC2 furnace-like te variants. */
public enum FurnaceSpec {
    IRON("iron_furnace", 0L, 160, 0L, 0),
    ELECTRIC("electric_furnace", 3L, 100, 300L, 1),
    INDUCTION("induction_furnace", 15L, 4000, 10_000L, 2);

    public static final int INDUCTION_MAX_HEAT = 10_000;
    public static final int INDUCTION_HEATUP_EU_PER_TICK = 1;
    public static final int INDUCTION_COOLDOWN_PER_TICK = 4;

    private final String blockEntityPath;
    private final long euPerTick;
    private final int operationTicks;
    private final long capacityEu;
    private final int tier;

    FurnaceSpec(String blockEntityPath, long euPerTick, int operationTicks, long capacityEu, int tier) {
        this.blockEntityPath = blockEntityPath;
        this.euPerTick = euPerTick;
        this.operationTicks = operationTicks;
        this.capacityEu = capacityEu;
        this.tier = tier;
    }

    public String blockEntityPath() {
        return blockEntityPath;
    }

    public String contentPath() {
        return blockEntityPath;
    }

    public long euPerTick() {
        return euPerTick;
    }

    public int operationTicks() {
        return operationTicks;
    }

    public long capacityEu() {
        return capacityEu;
    }

    public int tier() {
        return tier;
    }

    public String translationKey() {
        return "ic2ma.te." + blockEntityPath;
    }

    public static FurnaceSpec fromBlockEntityPath(String path) {
        for (FurnaceSpec spec : values()) {
            if (spec.blockEntityPath.equals(path)) {
                return spec;
            }
        }
        return null;
    }

    public static FurnaceSpec fromBlockState(BlockState state) {
        return fromBlockEntityPath(MachineFacingBlock.path(state));
    }

}
