package com.shipovskijkorp.ic2modernadapter.reactor;

/** One tick's nonpersistent EU offer plus the fractional generation carried between ticks. */
final class ReactorPulseBudget {
    private double fraction;
    private long offered;

    long offered() { return offered; }

    void begin(float output, long limit) {
        double generated = output + fraction;
        long integer = (long) Math.floor(generated);
        fraction = generated - integer;
        offered = Math.min(integer, limit);
    }

    long draw(long amount, boolean simulate) {
        long drawn = Math.min(Math.max(0, amount), offered);
        if (!simulate) offered -= drawn;
        return drawn;
    }

    void finish() { offered = 0; }

    void reset() {
        offered = 0;
        fraction = 0;
    }
}
