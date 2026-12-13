package com.shipovskijkorp.ic2modernadapter.power;

import java.util.function.BooleanSupplier;
import java.util.function.IntUnaryOperator;

/** Wind evolution and height-dependent generation, independent of Level and the field cache. */
final class WindProfile {
    private WindProfile() {}

    static int evolve(int strength, IntUnaryOperator random) {
        int up = 10 - Math.max(0, strength - 20);
        int down = 10 - Math.max(0, 10 - strength);
        if (random.applyAsInt(100) < up) return strength + 1;
        if (random.applyAsInt(100) < down) return strength - 1;
        return strength;
    }

    static double output(int strength, double y, double worldTop, double seaLevel,
                         BooleanSupplier thunder, BooleanSupplier rain) {
        // Cubic with zero at ground and 1.125 * world top, and a stationary maximum
        // of one halfway between sea level and world top. Solve in normalized coordinates.
        double height = Math.max(1, worldTop);
        double sea = Math.max(0, seaLevel);
        if (sea >= height) sea = height * .5;
        double peak = (height + sea) / 2.0;
        double t = y / peak, end = 1.125 * height / peak;
        // p(t)= (2+c)t +(-1-2c)t^2+c*t^3; p(1)=1 and p'(1)=0.
        double c = (end - 2) / ((end - 1) * (end - 1));
        double factor = Math.max(0, (2 + c) * t + (-1 - 2*c) * t*t + c*t*t*t);
        return 2.4 * strength * factor * (thunder.getAsBoolean() ? 1.5 : rain.getAsBoolean() ? 1.25 : 1);
    }
}
