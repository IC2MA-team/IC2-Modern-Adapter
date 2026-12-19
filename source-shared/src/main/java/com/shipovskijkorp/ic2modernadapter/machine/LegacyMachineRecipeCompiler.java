package com.shipovskijkorp.ic2modernadapter.machine;

import com.shipovskijkorp.ic2modernadapter.resource.RuntimeAssetSource;
import java.io.IOException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Compiles original IC2 standard-machine ini recipes into loader-neutral runtime recipes. */
public final class LegacyMachineRecipeCompiler {
    public static final String MACERATOR_INI = "config/macerator.ini";
    public static final String COMPRESSOR_INI = "config/compressor.ini";
    public static final String EXTRACTOR_INI = "config/extractor.ini";
    public static final String METAL_FORMER_EXTRUDING_INI = "config/metal_former_extruding.ini";
    public static final String METAL_FORMER_ROLLING_INI = "config/metal_former_rolling.ini";
    public static final String METAL_FORMER_CUTTING_INI = "config/metal_former_cutting.ini";
    public static final String ORE_WASHER_INI = "config/ore_washer.ini";
    public static final String THERMAL_CENTRIFUGE_INI = "config/thermal_centrifuge.ini";
    public static final int EXPECTED_MACERATOR = 89;
    public static final int EXPECTED_COMPRESSOR = 51;
    public static final int EXPECTED_EXTRACTOR = 14;
    public static final int EXPECTED_METAL_FORMER_EXTRUDING = 10;
    public static final int EXPECTED_METAL_FORMER_ROLLING = 14;
    public static final int EXPECTED_METAL_FORMER_CUTTING = 5;
    public static final int EXPECTED_ORE_WASHER = 8;
    public static final int EXPECTED_THERMAL_CENTRIFUGE = 26;
    public static final String BLAST_FURNACE_INI = "config/blast_furnace.ini";
    public static final int EXPECTED_BLAST_FURNACE = 5;

    private record Source(MachineSpec machine, String path, int expected, boolean fluid, boolean heat) {
        String fileName() { return path.substring(path.lastIndexOf('/') + 1); }
    }

    private static final List<Source> SOURCES = List.of(
            new Source(MachineSpec.MACERATOR, MACERATOR_INI, EXPECTED_MACERATOR, false, false),
            new Source(MachineSpec.COMPRESSOR, COMPRESSOR_INI, EXPECTED_COMPRESSOR, false, false),
            new Source(MachineSpec.EXTRACTOR, EXTRACTOR_INI, EXPECTED_EXTRACTOR, false, false),
            new Source(MachineSpec.METAL_FORMER, METAL_FORMER_EXTRUDING_INI, EXPECTED_METAL_FORMER_EXTRUDING, false, false),
            new Source(MachineSpec.METAL_FORMER, METAL_FORMER_ROLLING_INI, EXPECTED_METAL_FORMER_ROLLING, false, false),
            new Source(MachineSpec.METAL_FORMER, METAL_FORMER_CUTTING_INI, EXPECTED_METAL_FORMER_CUTTING, false, false),
            new Source(MachineSpec.ORE_WASHING_PLANT, ORE_WASHER_INI, EXPECTED_ORE_WASHER, true, false),
            new Source(MachineSpec.THERMAL_CENTRIFUGE, THERMAL_CENTRIFUGE_INI, EXPECTED_THERMAL_CENTRIFUGE, false, true),
            new Source(MachineSpec.BLAST_FURNACE, BLAST_FURNACE_INI, EXPECTED_BLAST_FURNACE, true, false));

    public static Result compile(RuntimeAssetSource archive) throws IOException {
        Map<MachineSpec, List<LegacyMachineRecipeDefinition>> byMachine = new EnumMap<>(MachineSpec.class);
        List<String> mismatches = new java.util.ArrayList<>();
        int total = 0;
        for (Source source : SOURCES) {
            var rows = com.shipovskijkorp.ic2modernadapter.recipe.RecipeLoadTracker.track(
                    source.path(), source.expected(),
                    () -> LegacyMachineRecipeParser.parse(source.machine(), source.fileName(),
                            archive.readAsset(source.path()), source.fluid(), source.heat()),
                    row -> row.source() + " -> " + row.outputs());
            if (rows.size() != source.expected()) {
                mismatches.add(source.fileName() + ": " + rows.size() + "/" + source.expected());
            }
            byMachine.computeIfAbsent(source.machine(), unused -> new java.util.ArrayList<>()).addAll(rows);
            total += rows.size();
        }
        if (!mismatches.isEmpty()) {
            throw new IOException("Unexpected IC2 2.8.222 machine recipe surface: " + String.join(", ", mismatches));
        }
        byMachine.replaceAll((machine, rows) -> List.copyOf(rows));
        return new Result(Map.copyOf(byMachine), total);
    }

    public record Result(Map<MachineSpec, List<LegacyMachineRecipeDefinition>> byMachine, int total) {
    }

    private LegacyMachineRecipeCompiler() {
    }
}
