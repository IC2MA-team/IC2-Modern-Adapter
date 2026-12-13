package com.shipovskijkorp.ic2modernadapter.energy.cable;

import com.shipovskijkorp.ic2modernadapter.energy.util.EuUtil;
import java.util.Locale;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Electrical properties of the fourteen finite {@code ic2:cable} variants from IC2 2.8.222.
 */
public enum EuCableVariant {
    COPPER_0("copper", 0, 1, 0.2, 128, 1),
    COPPER_1("copper", 1, 1, 0.2, 128, 1),
    GLASS_0("glass", 0, 0, 0.025, 8192, 5),
    GOLD_0("gold", 0, 2, 0.4, 512, 2),
    GOLD_1("gold", 1, 2, 0.4, 512, 2),
    GOLD_2("gold", 2, 2, 0.4, 512, 2),
    IRON_0("iron", 0, 3, 0.8, 2048, 3),
    IRON_1("iron", 1, 3, 0.8, 2048, 3),
    IRON_2("iron", 2, 3, 0.8, 2048, 3),
    IRON_3("iron", 3, 3, 0.8, 2048, 3),
    TIN_0("tin", 0, 1, 0.2, 32, 0),
    TIN_1("tin", 1, 1, 0.2, 32, 0),
    DETECTOR_0("detector", 0, 0, 0.5, 8192, 5),
    SPLITTER_0("splitter", 0, 0, 0.5, 8192, 5);



    private final String family;
    private final int insulation;
    private final int maxInsulation;
    private final double loss;
    private final int capacity;
    private final int tier;

    EuCableVariant(String family, int insulation, int maxInsulation, double loss, int capacity, int tier) {
        this.family = family;
        this.insulation = insulation;
        this.maxInsulation = maxInsulation;
        this.loss = loss;
        this.capacity = capacity;
        this.tier = tier;
    }

    public String family() {
        return family;
    }

    public int insulation() {
        return insulation;
    }

    public int maxInsulation() {
        return maxInsulation;
    }

    public double loss() {
        return loss;
    }

    public int capacity() {
        return capacity;
    }

    public int tier() {
        return tier;
    }

    /** Stable native block/item path. */
    public String contentPath() {
        return switch (insulation) {
            case 0 -> family + "_cable";
            case 1 -> "insulated_" + family + "_cable";
            case 2 -> "double_insulated_" + family + "_cable";
            case 3 -> "triple_insulated_" + family + "_cable";
            default -> throw new IllegalStateException("Invalid insulation: " + insulation);
        };
    }

    public String blockEntityPath() {
        if (isDetector()) {
            return "detector_cable";
        }
        if (isSplitter()) {
            return "splitter_cable";
        }
        return "cable";
    }

    /** IC2 rendered thickness: conductor width plus two insulation layers of 1/16 each. */
    public float visualWidth() {
        float base = switch (family) {
            case "gold" -> 0.1875F;
            case "iron" -> 0.375F;
            case "detector", "splitter" -> 0.5F;
            default -> 0.25F;
        };
        return Math.max(0.125F, Math.min(1.0F, base + insulation * 0.125F));
    }

    /** Original IC2 block texture/model stem for the default (black/uncoloured) cable state. */
    public String blockModelStem(boolean active) {
        String stem;
        if (isDetector()) {
            stem = "detector_cable";
        } else if (isSplitter()) {
            stem = "splitter_cable";
        } else if (family.equals("glass")) {
            stem = "glass_cable_black";
        } else {
            stem = family + "_cable_" + insulation;
            if (insulation > 0) {
                stem += "_black";
            }
        }
        if (active && (isDetector() || isSplitter())) {
            stem += "_active";
        }
        return stem;
    }

    public boolean isDetector() {
        return this == DETECTOR_0;
    }

    public boolean isSplitter() {
        return this == SPLITTER_0;
    }

    /** IC2 conductor breakdown threshold is capacity + 1 EU. */
    public double conductorBreakdownEnergy() {
        return capacity + 1.0;
    }

    public double insulationBreakdownEnergy() {
        return 9001.0;
    }

    public double insulationEnergyAbsorption() {
        if (maxInsulation == 0) {
            return Integer.MAX_VALUE;
        }
        if (family.equals("tin")) {
            return EuUtil.powerFromTier(insulation);
        }
        return EuUtil.powerFromTier(insulation + 1);
    }

    public EuCableVariant withoutOneInsulationLayer() {
        if (insulation <= 0) {
            return this;
        }
        String target = family.toUpperCase(Locale.ROOT) + "_" + (insulation - 1);
        return valueOf(target);
    }

    public EuCableVariant withOneInsulationLayer() {
        if (insulation >= maxInsulation) {
            return this;
        }
        String target = family.toUpperCase(Locale.ROOT) + "_" + (insulation + 1);
        return valueOf(target);
    }


    /** Resolve a placed IC2 cable without depending on Forge/NeoForge/Fabric APIs. */
    public static EuCableVariant fromBlockState(BlockState state) {
        return CableBlock.variant(state);
    }

    public static EuCableVariant fromContentPath(String path) {
        if (path == null) {
            return null;
        }
        for (EuCableVariant value : values()) {
            if (value.contentPath().equals(path)) {
                return value;
            }
        }
        return null;
    }

}
