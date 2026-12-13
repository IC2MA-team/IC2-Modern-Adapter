package com.shipovskijkorp.ic2modernadapter.machine;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;

/** Coordinates the first paid processing step and the bounded repeat budget within a tick. */
final class ProcessingBatch {
    private static final int MAX_OPERATIONS = 8192;
    private boolean repeating;

    boolean run(BooleanSupplier step, IntSupplier progress, IntSupplier operations) {
        boolean active = step.getAsBoolean();
        if (!active || progress.getAsInt() != 0) return active;
        int limit = Math.min(MAX_OPERATIONS, operations.getAsInt());
        try {
            repeating = true;
            for (int n = 1; n < limit; n++) {
                if (!step.getAsBoolean() || progress.getAsInt() != 0) break;
            }
        } finally {
            repeating = false;
        }
        return true;
    }

    boolean pay(BooleanSupplier debit) { return repeating || debit.getAsBoolean(); }
}
