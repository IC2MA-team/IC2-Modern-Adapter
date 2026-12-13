package com.shipovskijkorp.ic2modernadapter.architecture;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.EquipmentArchitectureChecks;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidRoutingChecks;
import com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeArchitectureChecks;
import org.junit.jupiter.api.Test;

final class EquipmentTransferArchitectureTest {
    @Test void equipmentAllocationAndMotion() { EquipmentArchitectureChecks.main(new String[0]); }
    @Test void upgradeAccounting() { UpgradeArchitectureChecks.main(new String[0]); }
    @Test void fluidRoutingAndAmountTransitions() { FluidRoutingChecks.main(new String[0]); }
}
