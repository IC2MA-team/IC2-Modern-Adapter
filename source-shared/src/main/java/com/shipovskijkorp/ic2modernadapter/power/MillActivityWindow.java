package com.shipovskijkorp.ic2modernadapter.power;

import java.util.function.Consumer;
import java.util.function.IntSupplier;

/** Transient activity smoothing with the existing staggered 256-tick reporting interval. */
final class MillActivityWindow {
    private int elapsed = -1;
    private int balance;

    void tick(boolean producing, IntSupplier initialOffset, Consumer<Boolean> publish) {
        if (elapsed < 0) elapsed = initialOffset.getAsInt();
        if (elapsed % 256 == 0) {
            publish.accept(balance > 0);
            balance = 0;
        }
        balance = producing ? balance + 1 : balance - 1;
        elapsed++;
    }
}
