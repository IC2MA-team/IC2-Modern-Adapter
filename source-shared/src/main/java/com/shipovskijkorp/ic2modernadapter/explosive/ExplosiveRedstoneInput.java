package com.shipovskijkorp.ic2modernadapter.explosive;

/** A new positive redstone level is an ignition request; repeated notifications are not. */
final class ExplosiveRedstoneInput {
    private int previous = -1;

    boolean initialized() { return previous >= 0; }

    boolean update(int level) {
        int current = Math.max(0, Math.min(15, level));
        boolean changed = current != previous;
        previous = current;
        return changed && current > 0;
    }
}
