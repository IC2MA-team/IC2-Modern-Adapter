package com.shipovskijkorp.ic2modernadapter.machine;

import net.minecraft.nbt.CompoundTag;

/** Thermal and processing accounting independent of world, inventory, and loaders. */
final class BlastFurnaceCycle {
    static final int REQUIRED_HEAT = 50_000;
    private static final int HEAT_HEADROOM = 100;
    static final int TANK_CAPACITY = 8_000;

    int heat;
    int air;
    int progress;
    String recipe = "";

    int heatRequest(boolean hasInput, boolean preheat) {
        return (hasInput || preheat || progress > 0) && heat <= REQUIRED_HEAT
                ? REQUIRED_HEAT + HEAT_HEADROOM - heat : 0;
    }

    void updateHeat(int requested, int supplied) {
        int received = Math.min(requested, Math.max(0, supplied));
        heat = received > 0 ? heat + received : Math.max(0, heat - 1);
    }

    boolean hot() { return heat >= REQUIRED_HEAT; }

    boolean advance(String candidate, int duration, int airPerTick) {
        if (candidate == null) {
            recipe = "";
            progress = 0;
            return false;
        }
        if (!candidate.equals(recipe)) {
            recipe = candidate;
            progress = 0;
        }
        if (!hot() || air < airPerTick) return false;
        air -= airPerTick;
        if (progress < duration) progress++;
        if (progress < duration) return false;
        progress = 0;
        return true;
    }

    void save(CompoundTag tag) {
        tag.putInt("heat", heat);
        tag.putInt("airMb", air);
        tag.putInt("progress", progress);
        tag.putString("recipe", recipe);
    }

    void load(CompoundTag tag) {
        restore(tag.getInt("heat"), tag.getInt("airMb"), tag.getInt("progress"), tag.getString("recipe"));
    }

    void restore(int heat, int air, int progress, String recipe) {
        this.heat = Math.min(REQUIRED_HEAT + HEAT_HEADROOM, Math.max(0, heat));
        this.air = Math.min(TANK_CAPACITY, Math.max(0, air));
        this.recipe = recipe;
        this.progress = recipe.isEmpty() ? 0 : Math.max(0, progress);
    }
}
