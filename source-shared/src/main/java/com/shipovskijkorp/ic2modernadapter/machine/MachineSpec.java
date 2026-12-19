package com.shipovskijkorp.ic2modernadapter.machine;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import java.util.Locale;
import net.minecraft.world.level.block.state.BlockState;

/** Supported standard-machine definitions. */
public enum MachineSpec {
    CANNER("canner", 4L, 200, 800L, 1, ProgressStyle.CANNING, Kind.CANNER),
    COMPRESSOR("compressor", 2L, 300, 600L, 1, ProgressStyle.TRIANGLE, Kind.STANDARD),
    EXTRACTOR("extractor", 2L, 300, 600L, 1, ProgressStyle.DROP, Kind.STANDARD),
    MACERATOR("macerator", 2L, 300, 600L, 1, ProgressStyle.CRUSH, Kind.STANDARD),
    METAL_FORMER("metal_former", 10L, 200, 2_000L, 1, ProgressStyle.METAL_FORMER, Kind.METAL_FORMER),
    ORE_WASHING_PLANT("ore_washing_plant", 16L, 500, 8_000L, 1, ProgressStyle.ORE_WASHING, Kind.ORE_WASHING),
    SOLID_CANNER("solid_canner", 2L, 200, 400L, 1, ProgressStyle.CANNING, Kind.SOLID_CANNER),
    THERMAL_CENTRIFUGE("centrifuge", 48L, 500, 10_000L, 2, ProgressStyle.CENTRIFUGE, Kind.THERMAL_CENTRIFUGE),
    RECYCLER("recycler", 1L, 45, 45L, 1, ProgressStyle.RECYCLER, Kind.RECYCLER),
    FLUID_BOTTLER("fluid_bottler", 2L, 100, 200L, 1, ProgressStyle.CANNING, Kind.FLUID_BOTTLER),
    BLAST_FURNACE("blast_furnace", 0L, 6_000, 0L, 0, ProgressStyle.CANNING, Kind.BLAST_FURNACE);

    private final String blockEntityPath;
    private final long euPerTick;
    private final int operationTicks;
    private final long capacityEu;
    private final int tier;
    private final ProgressStyle progressStyle;
    private final Kind kind;

    MachineSpec(
            String blockEntityPath,
            long euPerTick,
            int operationTicks,
            long capacityEu,
            int tier,
            ProgressStyle progressStyle,
            Kind kind) {
        this.blockEntityPath = blockEntityPath;
        this.euPerTick = euPerTick;
        this.operationTicks = operationTicks;
        this.capacityEu = capacityEu;
        this.tier = tier;
        this.progressStyle = progressStyle;
        this.kind = kind;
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

    public ProgressStyle progressStyle() {
        return progressStyle;
    }

    public Kind kind() {
        return kind;
    }

    public boolean isStandard() {
        return kind == Kind.STANDARD;
    }

    public String translationKey() {
        return "ic2ma.te." + blockEntityPath;
    }

    public static MachineSpec fromBlockEntityPath(String path) {
        for (MachineSpec spec : values()) {
            if (spec.blockEntityPath.equals(path)) {
                return spec;
            }
        }
        return null;
    }

    public static MachineSpec fromBlockState(BlockState state) {
        return fromBlockEntityPath(MachineFacingBlock.path(state));
    }


    public String recipeIdPrefix() {
        return name().toLowerCase(Locale.ROOT);
    }

    public enum ProgressStyle {
        CRUSH,
        TRIANGLE,
        DROP,
        METAL_FORMER,
        ORE_WASHING,
        CENTRIFUGE,
        CANNING,
        RECYCLER
    }

    public enum Kind {
        STANDARD,
        METAL_FORMER,
        ORE_WASHING,
        THERMAL_CENTRIFUGE,
        CANNER,
        SOLID_CANNER,
        RECYCLER,
        FLUID_BOTTLER,
        BLAST_FURNACE
    }
}
