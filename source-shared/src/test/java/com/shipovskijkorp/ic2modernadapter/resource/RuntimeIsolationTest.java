package com.shipovskijkorp.ic2modernadapter.resource;

import java.nio.file.Path;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

class RuntimeIsolationTest {
    @Test void separatesInputDomains() throws Exception { RuntimeIsolationChecks.separatesInputDomains(); }
    @Test void rejectsCrossDomainOutputs() throws Exception { RuntimeIsolationChecks.rejectsCrossDomainOutputs(); }
    @Test void ownsEveryPublishedByte() throws Exception { RuntimeIsolationChecks.ownsEveryPublishedByte(); }
    @Test void cachesOnlySuccessfulDomainSnapshots() throws Exception { RuntimeIsolationChecks.cachesOnlySuccessfulDomainSnapshots(); }
    @Test void stagesRecipeDiagnosticsBeforePublication() throws Exception { RuntimeIsolationChecks.stagesRecipeDiagnosticsBeforePublication(); }
    @Test void convertsPngWithoutDiskCache() throws Exception { RuntimeIsolationChecks.convertsPngWithoutDiskCache(); }
    @Test void verifiesReferenceScopes() throws Exception {
        String reference = System.getenv("IC2MA_REFERENCE_JAR");
        Assumptions.assumeTrue(reference != null && !reference.isBlank(), "Optional local original JAR not provided");
        RuntimeIsolationChecks.verifiesReferenceScopes(Path.of(reference));
    }
}
