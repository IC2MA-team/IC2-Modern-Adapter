package com.shipovskijkorp.ic2modernadapter.generator;

import java.util.Random;

public final class CombustionStateChecks {
    private static void require(boolean ok, String label) { if (!ok) throw new AssertionError(label); }

    public static void main(String[] args) {
        Random random = new Random(0x47454E4CL);
        CombustionState state = new CombustionState();
        long energy = 0;
        int fuel = 0, total = 0;
        for (int i = 0; i < 8000; i++) {
            long production = random.nextInt(50) - 5;
            int value = random.nextInt(5000) - 200;
            boolean simulate = random.nextBoolean();
            switch (random.nextInt(7)) {
                case 0 -> { state.restoreEnergy(value); energy = Math.max(0, Math.min(4000, value)); }
                case 1 -> { state.restoreRemaining(value); fuel = Math.max(0, value); }
                case 2 -> { state.restoreInitial(value); total = Math.max(0, value); }
                case 3 -> {
                    boolean needs = fuel <= 0 && production > 0 && 4000 - energy >= production;
                    require(state.needsFuel(production) == needs, "needs fuel " + i);
                    if (needs && value > 0) { state.ignite(value); fuel += value; total = value; }
                }
                case 4 -> {
                    boolean active = fuel > 0 && production > 0;
                    require(state.advance(production) == active, "advance " + i);
                    if (active) { energy = Math.min(4000, energy + production); fuel--; }
                }
                case 5 -> { if (value > 0) { state.debitCharge(value); energy = Math.max(0, energy - Math.min(energy, value)); } }
                default -> {
                    long extracted = value <= 0 || energy <= 0 ? 0 : Math.min(Math.min(value, 32), energy);
                    require(state.extract(value, 32, simulate) == extracted, "extract " + i);
                    if (!simulate) energy -= extracted;
                }
            }
            require(state.stored() == energy && state.remaining() == fuel && state.initial() == total, "state " + i);
            double ratio = fuel <= 0 || total <= 0 ? 0 : (double) fuel / total;
            require(state.fuelRatio() == ratio && state.free() == 4000 - energy, "readouts " + i);
        }
        state.restoreEnergy(4000); state.restoreRemaining(2);
        require(state.advance(10) && state.stored() == 4000 && state.remaining() == 1, "burn at full buffer");
        require(!state.advance(0) && state.remaining() == 1, "disabled production");
        System.out.println("Combustion state checks passed: 8,000 operations and full-buffer/disabled-production checks");
    }
}
