package com.shipovskijkorp.ic2modernadapter.power;

import java.util.WeakHashMap;
import net.minecraft.world.level.Level;

/** One wind field per level, sampled every 128 ticks. */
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
            field.strength = WindProfile.evolve(field.strength, level.random::nextInt);
        }
        return field;
    }
    public static double sample(Level level, double y) {
        var field=field(level);
        return WindProfile.output(field.strength, y, level.getMaxBuildHeight(), level.getSeaLevel(),
                level::isThundering, level::isRaining);
    }
}
