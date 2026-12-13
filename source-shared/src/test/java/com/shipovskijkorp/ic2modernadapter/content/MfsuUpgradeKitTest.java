package com.shipovskijkorp.ic2modernadapter.content;
import com.shipovskijkorp.ic2modernadapter.energy.storage.MfsuUpgradeRules;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageSpec;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class MfsuUpgradeKitTest {
    @Test void onlyMfeAndMfeChargepadCanBeUpgraded() {
        for (EuStorageSpec spec:EuStorageSpec.values()) {
            var target=MfsuUpgradeRules.target(spec);
            if (spec==EuStorageSpec.MFE) assertEquals(EuStorageSpec.MFSU,target);
            else if (spec==EuStorageSpec.CHARGEPAD_MFE) assertEquals(EuStorageSpec.CHARGEPAD_MFSU,target);
            else assertNull(target);
            if (target!=null) assertTrue(target.capacityEu()>=spec.capacityEu());
        }
        assertNull(MfsuUpgradeRules.target(null));
    }
}
