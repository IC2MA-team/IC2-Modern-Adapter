package com.shipovskijkorp.ic2modernadapter.upgrade;

/** Suitability is a machine property, not merely the presence of an upgrade slot.
 * Names also cover future ports; no behavior is implied for unfinished machines. */
public final class UpgradeProfiles {
    private static final int SPEED=1, TIER=2, CAPACITY=4, REDSTONE=8, OUT=16, IN=32, FLUID_OUT=64, FLUID_IN=128, REMOTE=256;
    private static final int STANDARD=SPEED|TIER|CAPACITY|IN|OUT;
    private UpgradeProfiles() {}
    public static int properties(String machine) {
        return switch (machine) {
            case "macerator", "compressor", "extractor", "metal_former", "solid_canner", "electric_furnace", "recycler", "block_cutter" -> STANDARD;
            case "centrifuge" -> STANDARD|REDSTONE;
            case "ore_washing_plant", "replicator" -> STANDARD|FLUID_IN|(machine.equals("replicator")?REDSTONE:0);
            case "canner", "fluid_bottler" -> STANDARD|FLUID_IN|FLUID_OUT;
            case "induction_furnace" -> IN|OUT|REDSTONE;
            case "magnetizer" -> SPEED|REDSTONE|TIER|CAPACITY;
            case "steam_kinetic_generator" -> IN|FLUID_IN|FLUID_OUT;
            case "stirling_kinetic_generator", "fermenter", "liquid_heat_exchanger" -> IN|OUT|FLUID_IN|FLUID_OUT;
            case "condenser" -> IN|OUT|FLUID_IN|FLUID_OUT|TIER;
            case "tank" -> FLUID_IN|FLUID_OUT;
            case "pump" -> STANDARD|FLUID_OUT;
            case "crop_harvester" -> TIER|CAPACITY|OUT;
            case "mass_fabricator" -> REDSTONE|TIER|IN|OUT;
            case "matter_generator" -> REDSTONE|TIER|IN|OUT|FLUID_OUT;
            case "advanced_miner" -> SPEED|REDSTONE|TIER;
            case "cropmatron" -> TIER|CAPACITY|IN|FLUID_IN;
            case "solar_distiller" -> IN|OUT|FLUID_OUT;
            case "item_buffer" -> OUT;
            case "miner", "item_buffer_2" -> IN|OUT;
            case "uu_assembly_bench" -> TIER|IN|OUT;
            case "blast_furnace" -> REDSTONE|IN|OUT|FLUID_IN;
            case "electrolyzer" -> FLUID_IN;
            case "chunk_loader" -> CAPACITY|IN|OUT|TIER;
            case "sorting_machine" -> TIER;
            case "energy_o_mat" -> CAPACITY|TIER;
            case "trading_terminal" -> REMOTE;
            case "rci_lzh", "rci_rsh" -> IN;
            default -> 0;
        };
    }
    public static boolean accepts(String machine, UpgradeKind kind) {
        return kind != null && (properties(machine) & kind.property) != 0;
    }
    public static boolean accepts(String machine, String item) { return accepts(machine, UpgradeKind.of(item)); }
}
