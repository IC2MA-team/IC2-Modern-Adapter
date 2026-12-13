package com.shipovskijkorp.ic2modernadapter.content.item.armor;

/** Transient input and prediction state; never serialized into equipment or network payloads. */
final class WearableControlSession {
    int input;
    long lastInput = Long.MIN_VALUE / 2, nextHover, nextHud;
    float jumpCharge;
    boolean flightActive;

    void recordInput(int held, long tick) {
        input = held;
        lastInput = tick;
    }

    boolean current(long tick) {
        return tick >= lastInput && tick - lastInput <= 8;
    }

    boolean forwardHeld(long tick, int mask) {
        long age = tick - lastInput;
        return age >= 0 && age <= 8 && (input & mask) != 0;
    }

    boolean claimHoverToggle() {
        if (lastInput < nextHover) return false;
        nextHover = lastInput + 10;
        return true;
    }

    boolean claimHudToggle() {
        if (lastInput < nextHud) return false;
        nextHud = lastInput + 10;
        return true;
    }
}
