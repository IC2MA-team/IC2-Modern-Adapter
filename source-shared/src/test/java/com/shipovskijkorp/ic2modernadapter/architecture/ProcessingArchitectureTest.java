package com.shipovskijkorp.ic2modernadapter.architecture;

import com.shipovskijkorp.ic2modernadapter.generator.CombustionStateChecks;
import com.shipovskijkorp.ic2modernadapter.machine.MachineArchitectureChecks;
import com.shipovskijkorp.ic2modernadapter.power.LiquidFuelLedgerChecks;
import com.shipovskijkorp.ic2modernadapter.power.EnvironmentalGenerationChecks;
import com.shipovskijkorp.ic2modernadapter.reactor.ReactorLayoutSnapshotChecks;
import com.shipovskijkorp.ic2modernadapter.reactor.ReactorPulseBudgetChecks;
import org.junit.jupiter.api.Test;

final class ProcessingArchitectureTest {
    @Test void machineStateAndBatching() { MachineArchitectureChecks.main(new String[0]); }
    @Test void solidFuelGeneratorState() { CombustionStateChecks.main(new String[0]); }
    @Test void semifluidFuelAccounting() { LiquidFuelLedgerChecks.main(new String[0]); }
    @Test void environmentalGenerators() { EnvironmentalGenerationChecks.main(new String[0]); }
    @Test void reactorPacketBudget() { ReactorPulseBudgetChecks.main(new String[0]); }
    @Test void reactorLayoutParity() throws Exception { ReactorLayoutSnapshotChecks.main(new String[0]); }
}
