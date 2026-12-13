package com.shipovskijkorp.ic2modernadapter.energy.storage;

/** A kit only upgrades the two MFE variants; all other storage is untouched. */
public final class MfsuUpgradeRules {
    private MfsuUpgradeRules() {}
    public static EuStorageSpec target(EuStorageSpec source) {
        return source == null ? null : EuStorageSpec.fromBlockEntityPath(targetPath(source.contentPath()));
    }

    public static String targetPath(String source) {
        if ("mfe".equals(source)) return "mfsu";
        if ("chargepad_mfe".equals(source)) return "chargepad_mfsu";
        return null;
    }
}
