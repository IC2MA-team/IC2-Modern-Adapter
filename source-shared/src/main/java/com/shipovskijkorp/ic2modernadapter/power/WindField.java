package com.shipovskijkorp.ic2modernadapter.power;

import java.util.WeakHashMap;
import net.minecraft.world.level.Level;

/** One wind field per level, sampled on the original 128-tick cadence. */
public final class WindField {
    private static final WeakHashMap<Level, WindField> FIELDS = new WeakHashMap<>();
    private int strength;
    private long period;
    private WindField(Level level, long period) {
        strength = 5 + level.random.nextInt(20);
        // WindSim updates on its first world tick, then once per 128 ticks.
        this.period = period - 1;
    }
    public static void tick(Level level) {
        if(level.isClientSide()) return;
        field(level);
    }
    private static WindField field(Level level) {
        long period = Math.floorDiv(level.getGameTime() + 127, 128);
        var field = FIELDS.computeIfAbsent(level, key -> new WindField(key, period));
        if (field.period != period) {
            field.period = period;
            int up = 10 - Math.max(0, field.strength - 20);
            int down = 10 - Math.max(0, 10 - field.strength);
            if (level.random.nextInt(100) < up) field.strength++;
            else if (level.random.nextInt(100) < down) field.strength--;
        }
        return field;
    }
    public static double sample(Level level, double y) {
        var field=field(level);
        // Cubic with zero at ground and 1.125 * world top, and a stationary maximum
        // of one halfway between sea level and world top. Solve in normalized coordinates.
        double height = Math.max(1, level.getMaxBuildHeight());
        double sea = Math.max(0, level.getSeaLevel());
        if(sea>=height) sea=height*.5;
        double peak = (height + sea) / 2.0;
        double t = y / peak, end = 1.125 * height / peak;
        // p(t)= (2+c)t +(-1-2c)t^2+c*t^3; p(1)=1 and p'(1)=0.
        double c = (end - 2) / ((end - 1) * (end - 1));
        double factor = Math.max(0, (2 + c) * t + (-1 - 2*c) * t*t + c*t*t*t);
        return 2.4 * field.strength * factor * (level.isThundering() ? 1.5 : level.isRaining() ? 1.25 : 1);
    }
}
