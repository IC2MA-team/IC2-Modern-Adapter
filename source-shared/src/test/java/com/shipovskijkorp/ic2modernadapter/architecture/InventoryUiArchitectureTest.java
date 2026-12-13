package com.shipovskijkorp.ic2modernadapter.architecture;

import org.junit.jupiter.api.Test;

final class InventoryUiArchitectureTest {
    @Test void playerLayouts() { InventoryUiArchitectureChecks.layouts(); }
    @Test void transferRules() { InventoryUiArchitectureChecks.routes(); }
    @Test void atlasPanels() { InventoryUiArchitectureChecks.panels(); }
    @Test void atlasGauges() { InventoryUiArchitectureChecks.gauges(); }
}
