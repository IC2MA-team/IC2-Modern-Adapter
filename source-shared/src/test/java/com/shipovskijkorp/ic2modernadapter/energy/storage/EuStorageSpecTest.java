package com.shipovskijkorp.ic2modernadapter.energy.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.shipovskijkorp.ic2modernadapter.energy.util.EuUtil;
import org.junit.jupiter.api.Test;
import com.shipovskijkorp.ic2modernadapter.content.ContentIds;
import com.shipovskijkorp.ic2modernadapter.content.OriginalContentManifest;

class EuStorageSpecTest {
    @Test
    void matchesCanonicalIc2ExperimentalStorageFamily() {
        assertStorage(EuStorageSpec.BATBOX, "batbox", "te/batbox", 74, 72, 1, 32L, 40_000L);
        assertStorage(EuStorageSpec.CESU, "cesu", "te/cesu", 75, 73, 2, 128L, 300_000L);
        assertStorage(EuStorageSpec.MFE, "mfe", "te/mfe", 76, 74, 3, 512L, 4_000_000L);
        assertStorage(EuStorageSpec.MFSU, "mfsu", "te/mfsu", 77, 75, 4, 2_048L, 40_000_000L);
        assertStorage(EuStorageSpec.CHARGEPAD_BATBOX, "chargepad_batbox", "te/chargepad_batbox", 70, 68, 1, 32L, 40_000L);
        assertStorage(EuStorageSpec.CHARGEPAD_CESU, "chargepad_cesu", "te/chargepad_cesu", 71, 69, 2, 128L, 300_000L);
        assertStorage(EuStorageSpec.CHARGEPAD_MFE, "chargepad_mfe", "te/chargepad_mfe", 72, 70, 3, 512L, 4_000_000L);
        assertStorage(EuStorageSpec.CHARGEPAD_MFSU, "chargepad_mfsu", "te/chargepad_mfsu", 73, 71, 4, 2_048L, 40_000_000L);
        assertEquals(8, EuStorageSpec.values().length);
    }

    @Test
    void resolvesOriginalBlockEntityPaths() {
        for (EuStorageSpec spec : EuStorageSpec.values()) {
            assertSame(spec, EuStorageSpec.fromBlockEntityPath(spec.blockEntityPath()));
        }
        assertNull(EuStorageSpec.fromBlockEntityPath("generator"));
        assertNull(EuStorageSpec.fromBlockEntityPath("macerator"));
    }

    private static void assertStorage(
            EuStorageSpec spec,
            String path,
            String variantKey,
            int variantIndex,
            int legacyMeta,
            int tier,
            long output,
            long capacity) {
        assertEquals(path, spec.blockEntityPath());
        assertEquals(variantKey, ContentIds.get(spec.contentPath()).originalKey());
        assertEquals(variantIndex, ContentIds.get(spec.contentPath()).originalIndex());
        assertEquals(legacyMeta, OriginalContentManifest.get().stackVariant(variantKey).legacyMeta());
        assertEquals(tier, spec.tier());
        assertEquals(output, spec.outputEuPerTick());
        assertEquals(capacity, spec.capacityEu());
        assertEquals(output, EuUtil.powerFromTier(tier));
    }
}
