package com.shipovskijkorp.ic2modernadapter.machine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;
import com.shipovskijkorp.ic2modernadapter.content.ContentIds;
import com.shipovskijkorp.ic2modernadapter.content.OriginalContentManifest;

class MachineSpecTest {
    @Test
    void matchesCanonicalImplementedMachines() {
        assertMachine(MachineSpec.CANNER, "canner", "te/canner", 41, 42,
                4L, 200, 800L, 1, MachineSpec.ProgressStyle.CANNING, MachineSpec.Kind.CANNER);
        assertMachine(MachineSpec.COMPRESSOR, "compressor", "te/compressor", 42, 43,
                2L, 300, 600L, 1, MachineSpec.ProgressStyle.TRIANGLE, MachineSpec.Kind.STANDARD);
        assertMachine(MachineSpec.EXTRACTOR, "extractor", "te/extractor", 44, 45,
                2L, 300, 600L, 1, MachineSpec.ProgressStyle.DROP, MachineSpec.Kind.STANDARD);
        assertMachine(MachineSpec.MACERATOR, "macerator", "te/macerator", 46, 47,
                2L, 300, 600L, 1, MachineSpec.ProgressStyle.CRUSH, MachineSpec.Kind.STANDARD);
        assertMachine(MachineSpec.METAL_FORMER, "metal_former", "te/metal_former", 54, 55,
                10L, 200, 2_000L, 1, MachineSpec.ProgressStyle.METAL_FORMER, MachineSpec.Kind.METAL_FORMER);
        assertMachine(MachineSpec.ORE_WASHING_PLANT, "ore_washing_plant", "te/ore_washing_plant", 55, 56,
                16L, 500, 8_000L, 1, MachineSpec.ProgressStyle.ORE_WASHING, MachineSpec.Kind.ORE_WASHING);
        assertMachine(MachineSpec.SOLID_CANNER, "solid_canner", "te/solid_canner", 48, 49,
                2L, 200, 400L, 1, MachineSpec.ProgressStyle.CANNING, MachineSpec.Kind.SOLID_CANNER);
        assertMachine(MachineSpec.THERMAL_CENTRIFUGE, "centrifuge", "te/centrifuge", 51, 52,
                48L, 500, 10_000L, 2, MachineSpec.ProgressStyle.CENTRIFUGE, MachineSpec.Kind.THERMAL_CENTRIFUGE);
        assertMachine(MachineSpec.RECYCLER, "recycler", "te/recycler", 47, 48,
                1L, 45, 45L, 1, MachineSpec.ProgressStyle.RECYCLER, MachineSpec.Kind.RECYCLER);
        assertMachine(MachineSpec.FLUID_BOTTLER, "fluid_bottler", "te/fluid_bottler", 27, 28,
                2L, 100, 200L, 1, MachineSpec.ProgressStyle.CANNING, MachineSpec.Kind.FLUID_BOTTLER);
        assertMachine(MachineSpec.BLAST_FURNACE, "blast_furnace", "te/blast_furnace", 49, 50,
                0L, 6_000, 0L, 0, MachineSpec.ProgressStyle.CANNING, MachineSpec.Kind.BLAST_FURNACE);
        assertEquals(11, MachineSpec.values().length);
    }

    @Test
    void resolvesOriginalBlockEntityPaths() {
        for (MachineSpec spec : MachineSpec.values()) {
            assertSame(spec, MachineSpec.fromBlockEntityPath(spec.blockEntityPath()));
        }
        assertNull(MachineSpec.fromBlockEntityPath("generator"));
        assertNull(MachineSpec.fromBlockEntityPath("batbox"));
    }

    private static void assertMachine(
            MachineSpec spec,
            String path,
            String variantKey,
            int variantIndex,
            int legacyMeta,
            long euPerTick,
            int operationTicks,
            long capacityEu,
            int tier,
            MachineSpec.ProgressStyle progressStyle,
            MachineSpec.Kind kind) {
        assertEquals(path, spec.blockEntityPath());
        assertEquals(variantKey, ContentIds.get(spec.contentPath()).originalKey());
        assertEquals(variantIndex, ContentIds.get(spec.contentPath()).originalIndex());
        assertEquals(legacyMeta, OriginalContentManifest.get().stackVariant(variantKey).legacyMeta());
        assertEquals(tier, spec.tier());
        assertEquals(euPerTick, spec.euPerTick());
        assertEquals(capacityEu, spec.capacityEu());
        assertEquals(operationTicks, spec.operationTicks());
        assertEquals(progressStyle, spec.progressStyle());
        assertEquals(kind, spec.kind());
    }
}
