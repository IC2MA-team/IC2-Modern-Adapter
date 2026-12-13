package com.shipovskijkorp.ic2modernadapter.resource;

import java.nio.file.Path;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/** Standard Gradle/JUnit entry points for the archive-security regression checks. */
class ArchiveSecurityTest {
    @Test void verifiesExactSizeAndHash() throws Exception { ArchiveSecurityChecks.verifiesExactSizeAndHash(); }
    @Test void preservesDataOnlyBoundary() throws Exception { ArchiveSecurityChecks.preservesDataOnlyBoundary(); }
    @Test void rejectsUnsafePathsAndDuplicateEntries() throws Exception { ArchiveSecurityChecks.rejectsUnsafePathsAndDuplicateEntries(); }
    @Test void boundsEveryEntryIncludingUnexposedEntries() throws Exception { ArchiveSecurityChecks.boundsEveryEntryIncludingUnexposedEntries(); }
    @Test void boundsTotalExpansionAndRetainedAssets() throws Exception { ArchiveSecurityChecks.boundsTotalExpansionAndRetainedAssets(); }
    @Test void boundsEntryCount() throws Exception { ArchiveSecurityChecks.boundsEntryCount(); }
    @Test void validatesResourceFormats() throws Exception { ArchiveSecurityChecks.validatesResourceFormats(); }
    @Test void rejectsCorruptZipAndMissingMandatoryResources() throws Exception { ArchiveSecurityChecks.rejectsCorruptZipAndMissingMandatoryResources(); }
    @Test void rejectsWrongLocationsAndLimitsDiscovery() throws Exception { ArchiveSecurityChecks.rejectsWrongLocationsAndLimitsDiscovery(); }
    @Test void rejectsSymbolicLinks() throws Exception {
        Assumptions.assumeTrue(ArchiveSecurityChecks.rejectsSymbolicLinks(), "Symlink creation unavailable on this system");
    }
    @Test void verifiesSuppliedReference() throws Exception {
        String reference = System.getenv("IC2MA_REFERENCE_JAR");
        Assumptions.assumeTrue(reference != null && !reference.isBlank(), "Optional local original JAR not provided");
        ArchiveSecurityChecks.verifiesSuppliedReference(Path.of(reference));
    }
}
