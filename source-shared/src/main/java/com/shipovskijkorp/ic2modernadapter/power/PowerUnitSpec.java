package com.shipovskijkorp.ic2modernadapter.power;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Native ID catalogue for direct EU generators and voltage converters. */
public enum PowerUnitSpec {
    GEO("geo_generator", 2400, 3, 8000, 0),
    SEMIFLUID("semifluid_generator", 32000, 3, 10000, 0),
    RT("rt_generator", 20000, 7, 0, 0),
    SOLAR("solar_generator", 2, 1, 0, 0),
    WATER("water_generator", 4, 2, 0, 0),
    WIND("wind_generator", 32, 1, 0, 0),
    CREATIVE("creative_generator", 320, 0, 0, 0),
    LV("lv_transformer", 256, 0, 0, 1),
    MV("mv_transformer", 1024, 0, 0, 2),
    HV("hv_transformer", 4096, 0, 0, 3),
    EV("ev_transformer", 16384, 0, 0, 4);

    public final String id;
    public final int capacity, slots, tankCapacity, lowTier;
    PowerUnitSpec(String id, int capacity, int slots, int tankCapacity, int lowTier) {
        this.id = id;
        this.capacity = capacity;
        this.slots = slots;
        this.tankCapacity = tankCapacity;
        this.lowTier = lowTier;
    }
    public boolean transformer() { return lowTier > 0; }
    public boolean hasMenu() { return this != CREATIVE; }
    public boolean fluidFuel() { return tankCapacity > 0; }
    public static PowerUnitSpec find(String path) {
        for (PowerUnitSpec spec : values()) if (spec.id.equals(path)) return spec;
        return null;
    }
    public static PowerUnitSpec from(BlockState state) { return find(MachineFacingBlock.path(state)); }
}
