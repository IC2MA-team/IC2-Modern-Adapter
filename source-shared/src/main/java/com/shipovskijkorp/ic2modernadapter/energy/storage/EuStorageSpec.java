package com.shipovskijkorp.ic2modernadapter.energy.storage;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Canonical IC2 Experimental 2.8.222 electric storage block parameters. */
public enum EuStorageSpec {
    CHARGEPAD_BATBOX("chargepad_batbox", 1, 32L, 40_000L),
    CHARGEPAD_CESU("chargepad_cesu", 2, 128L, 300_000L),
    CHARGEPAD_MFE("chargepad_mfe", 3, 512L, 4_000_000L),
    CHARGEPAD_MFSU("chargepad_mfsu", 4, 2_048L, 40_000_000L),
    BATBOX("batbox", 1, 32L, 40_000L),
    CESU("cesu", 2, 128L, 300_000L),
    MFE("mfe", 3, 512L, 4_000_000L),
    MFSU("mfsu", 4, 2_048L, 40_000_000L);

    private static final Map<String, EuStorageSpec> BY_BLOCK_ENTITY_PATH = new HashMap<>();

    static {
        for (EuStorageSpec spec : values()) {
            if (BY_BLOCK_ENTITY_PATH.put(spec.blockEntityPath, spec) != null) {
                throw new IllegalStateException("Duplicate IC2 EU storage block entity path: " + spec.blockEntityPath);
            }
        }
    }

    private final String blockEntityPath;
    private final int tier;
    private final long outputEuPerTick;
    private final long capacityEu;

    EuStorageSpec(
            String blockEntityPath,
            int tier,
            long outputEuPerTick,
            long capacityEu) {
        this.blockEntityPath = blockEntityPath;
        this.tier = tier;
        this.outputEuPerTick = outputEuPerTick;
        this.capacityEu = capacityEu;
    }

    public boolean isChargepad() { return blockEntityPath.startsWith("chargepad_"); }

    public String blockEntityPath() {
        return blockEntityPath;
    }

    public String contentPath() {
        return blockEntityPath;
    }

    public int tier() {
        return tier;
    }

    public long outputEuPerTick() {
        return outputEuPerTick;
    }

    public long capacityEu() {
        return capacityEu;
    }

    public String translationKey() {
        return "ic2ma.te." + blockEntityPath;
    }


    public static boolean isStorage(BlockState state) {
        return fromBlockState(state) != null;
    }

    public static @Nullable EuStorageSpec fromBlockState(BlockState state) {
        return fromBlockEntityPath(MachineFacingBlock.path(state));
    }

    public static @Nullable EuStorageSpec fromBlockEntityPath(String path) {
        return BY_BLOCK_ENTITY_PATH.get(path);
    }


}
