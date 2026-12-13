package com.shipovskijkorp.ic2modernadapter.upgrade;

import com.shipovskijkorp.ic2modernadapter.machine.ProcessingUpgradeRates;
import java.util.Random;

/** Before/after checks for the IC2MA upgrade scan and per-face allowance. */
public final class UpgradeArchitectureChecks {
    private static void check(boolean value, String label) { if (!value) throw new AssertionError(label); }
    public static void main(String[] args) {
        var random = new Random(0x2839BE4L);
        String[] machines = {"macerator", "replicator", "centrifuge", "induction_furnace", "tank", "trading_terminal", "unknown"};
        var kinds = UpgradeKind.values();
        for (int scenario = 0; scenario < 10_000; scenario++) {
            int speed = 0, transformer = 0, storage = 0;
            var actual = new UpgradeModifiers();
            String machine = machines[random.nextInt(machines.length)];
            int slots = random.nextInt(8);
            for (int i = 0; i < slots; i++) {
                UpgradeKind kind = kinds[random.nextInt(kinds.length)];
                int count = random.nextInt(65);
                if (!UpgradeProfiles.accepts(machine, kind)) continue;
                switch (kind) {
                    case OVERCLOCKER -> speed += count;
                    case TRANSFORMER -> transformer += count;
                    case ENERGY_STORAGE -> storage += count;
                    default -> { }
                }
                if (UpgradeModifiers.affectsRates(kind)) actual.add(kind, count);
            }
            int ticks = 1 + random.nextInt(2000), tier = 1 + random.nextInt(5);
            long demand = random.nextInt(100), capacity = random.nextInt(100_000);
            check(actual.rates(ticks, demand, capacity, tier).equals(ProcessingUpgradeRates.calculate(ticks,
                    (int) demand, (int) capacity, tier, speed, transformer, storage)), "modifier scan " + scenario);
        }
        int steps = 0;
        for (int scenario = 0; scenario < 10_000; scenario++) {
            int remaining = UpgradeKind.itemRate(random.nextInt(16));
            var budget = new ItemTransferBudget(remaining);
            for (int step = 0; step < 16; step++) {
                check(budget.exhausted() == (remaining <= 0), "exhaustion");
                int limit = random.nextInt(128), max = random.nextInt(65), current = random.nextInt(100);
                int request = Math.min(Math.min(limit, max) - current, remaining);
                check(budget.request(limit, max, current) == request, "request");
                int offered = Math.min(current, remaining);
                check(budget.offer(current) == offered, "offer");
                int rest = random.nextInt(100) - 2;
                int accepted = Math.max(0, Math.min(offered, offered - rest));
                check(budget.accepted(offered, rest) == accepted, "insert result");
                int moved = random.nextBoolean() ? accepted : Math.max(0, request) / 2;
                remaining -= moved;
                budget.consume(moved);
                steps++;
            }
        }
        System.out.println("Upgrade modifiers: 10000 scans. Transfer allowance: " + steps + " steps.");
    }
}
