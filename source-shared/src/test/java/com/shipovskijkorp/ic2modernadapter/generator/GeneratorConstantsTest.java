package com.shipovskijkorp.ic2modernadapter.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.shipovskijkorp.ic2modernadapter.content.OriginalContentManifest;
import com.shipovskijkorp.ic2modernadapter.energy.util.EuUtil;
import org.junit.jupiter.api.Test;

class GeneratorConstantsTest {
    @Test
    void matchesIc2ExperimentalBasicGenerator() {
        assertEquals("generator", GeneratorConstants.PATH);
        assertEquals(1, GeneratorConstants.TIER);
        assertEquals(32L, EuUtil.powerFromTier(GeneratorConstants.TIER));
        assertEquals(4_000L, GeneratorConstants.CAPACITY_EU);
        assertEquals(10L, GeneratorConstants.PRODUCTION_EU_PER_TICK);
        assertEquals(4, GeneratorConstants.FUEL_DIVISOR);
    }

    @Test
    void generatorVariantKeepsOriginalTeIdentity() {
        OriginalContentManifest.StackVariant generator =
                OriginalContentManifest.get().stackVariant("te/generator");
        assertEquals("te", generator.item());
        assertEquals(2,
                OriginalContentManifest.get().stackVariantIndex("te/generator"));
        assertEquals(3, generator.legacyMeta());
    }
}
