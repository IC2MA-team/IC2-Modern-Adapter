package com.shipovskijkorp.ic2modernadapter.machine;

import java.util.Random;
import java.util.function.BooleanSupplier;

/** Deterministic state and callback contracts for the shared processing components. */
public final class MachineArchitectureChecks {
    private static void require(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }

    public static void main(String[] args) {
        Random random = new Random(0x4D414348L);
        MachineEnergyBuffer buffer = new MachineEnergyBuffer();
        long stored = 0;
        for (int i = 0; i < 5000; i++) {
            long amount = random.nextInt(3000) - 100;
            long capacity = random.nextInt(2000);
            boolean simulate = random.nextBoolean();
            switch (random.nextInt(4)) {
                case 0 -> { buffer.restore(amount); stored = Math.max(0, amount); }
                case 1 -> {
                    long accepted = amount <= 0 ? 0 : Math.min(amount, Math.max(0, capacity - stored));
                    require(buffer.accept(amount, capacity, simulate) == accepted, "insert " + i);
                    if (!simulate) stored += accepted;
                }
                case 2 -> {
                    boolean allowed = amount <= 0 || stored >= amount;
                    require(buffer.consume(amount) == allowed, "consume " + i);
                    if (allowed && amount > 0) stored -= amount;
                }
                default -> {
                    long accepted = Math.min(Math.max(0, amount), Math.max(0, capacity - stored));
                    buffer.credit(accepted);
                    stored += accepted;
                }
            }
            require(buffer.stored() == stored, "stored " + i);
            require(buffer.free(capacity) == Math.max(0, capacity - stored), "free " + i);
        }
        buffer.restore(5000);
        require(buffer.accept(100, 2000, false) == 0 && buffer.stored() == 5000, "capacity downgrade preserves stored EU");

        ProcessingClock clock = new ProcessingClock(400);
        int progress = 0, target = 400;
        for (int i = 0; i < 5000; i++) {
            int ticks = random.nextInt(1000) + 1;
            switch (random.nextInt(6)) {
                case 0 -> {
                    boolean changed = target != ticks;
                    if (changed) {
                        progress = ProcessingUpgradeRates.rescaleProgress(progress, target, ticks);
                        target = ticks;
                    }
                    require(clock.retime(ticks) == changed, "retime " + i);
                }
                case 1 -> require(clock.advance() == (++progress >= target), "advance " + i);
                case 2 -> {
                    target = ticks;
                    require(clock.advance(ticks) == (++progress >= target), "advance with duration " + i);
                }
                case 3 -> { clock.clear(); progress = 0; }
                case 4 -> { int value = ticks - 500; clock.restoreElapsed(value); progress = Math.max(0, value); }
                default -> { int value = ticks - 500; clock.restoreTarget(value); target = Math.max(1, value); }
            }
            require(clock.elapsed() == progress && clock.target() == target && clock.complete() == (progress >= target), "clock " + i);
        }

        for (int i = 0; i < 1000; i++) {
            int limit = random.nextInt(20) + 1;
            int remaining = random.nextInt(24);
            int stopAt = random.nextInt(25);
            boolean canPay = random.nextBoolean();
            int[] calls = {0, 0, 0, 0}; // attempts, debit calls, completed steps, progress
            ProcessingBatch batch = new ProcessingBatch();
            BooleanSupplier debit = () -> { calls[1]++; return canPay; };
            boolean actual = batch.run(() -> {
                int attempt = calls[0]++;
                if (attempt >= remaining || !batch.pay(debit)) return false;
                calls[2]++;
                calls[3] = attempt == stopAt ? 1 : 0;
                return true;
            }, () -> calls[3], () -> limit);
            int expected = 0, attempts = 1;
            if (canPay && remaining > 0) {
                expected = 1;
                if (stopAt != 0) for (int n = 1; n < limit; n++) {
                    attempts++;
                    if (n >= remaining) break;
                    expected++;
                    if (n == stopAt) break;
                }
            }
            require(actual == (expected > 0) && calls[2] == expected && calls[0] == attempts
                    && calls[1] == (remaining > 0 ? 1 : 0), "repeat order and payment " + i);
        }
        ProcessingBatch batch = new ProcessingBatch();
        int[] calls = {0};
        require(batch.run(() -> { calls[0]++; return true; }, () -> 0, () -> Integer.MAX_VALUE), "bounded batch");
        require(calls[0] == 8192, "repeat cap");
        try {
            batch.run(() -> { if (++calls[0] == 8194) throw new IllegalStateException("test"); return true; }, () -> 0, () -> 2);
            throw new AssertionError("exception expected");
        } catch (IllegalStateException expected) { require(!batch.pay(() -> false), "repeat flag cleared after failure"); }
        System.out.println("Machine architecture checks passed: 5,000 buffer operations, 5,000 clock operations, 1,000 batch scenarios and cap/failure checks");
    }
}
