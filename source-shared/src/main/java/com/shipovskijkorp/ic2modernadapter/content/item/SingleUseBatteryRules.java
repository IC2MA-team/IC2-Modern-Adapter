package com.shipovskijkorp.ic2modernadapter.content.item;

import java.util.function.LongBinaryOperator;

/** A single indivisible LV battery charges hotbar slots in order. */
public final class SingleUseBatteryRules {
    private SingleUseBatteryRules() {}
    public static long distribute(long capacity, LongBinaryOperator chargeSlot) {
        long remaining = Math.max(0, capacity);
        for (int slot = 0; slot < 9 && remaining > 0; slot++) {
            long accepted = chargeSlot.applyAsLong(slot, remaining);
            remaining -= Math.max(0, Math.min(remaining, accepted));
        }
        return Math.max(0, capacity) - remaining;
    }
}
