package com.shipovskijkorp.ic2modernadapter.resource;

import java.nio.file.Path;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

class LegacyChestLootTest {
    @Test void syntheticTables() throws Exception { LegacyChestLootChecks.synthetic(); }
    @Test void referenceTables() throws Exception {
        String reference = System.getenv("IC2MA_REFERENCE_JAR");
        Assumptions.assumeTrue(reference != null && !reference.isBlank(), "Optional local original JAR not provided");
        LegacyChestLootChecks.reference(Path.of(reference));
    }
}
