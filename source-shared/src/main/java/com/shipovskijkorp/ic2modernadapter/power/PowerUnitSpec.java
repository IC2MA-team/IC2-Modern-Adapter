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
    MANUAL_KU("manual_kinetic_generator", 0, 0, 0, 0),
    ELECTRIC_KU("electric_kinetic_generator", 10000, 11, 0, 0),
    WIND_KU("wind_kinetic_generator", 0, 1, 0, 0),
    WATER_KU("water_kinetic_generator", 0, 1, 0, 0),
    STEAM_KU("steam_kinetic_generator", 0, 2, 21000, 0),
    STIRLING_KU("stirling_kinetic_generator", 0, 7, 2000, 0),
    KINETIC_EU("kinetic_generator", 0, 0, 0, 0),
    ELECTRIC_HEAT("electric_heat_generator", 10000, 11, 0, 0),
    BOILER("steam_generator", 0, 0, 10000, 0),
    CONDENSER("condenser", 100000, 8, 100000, 0),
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
    public boolean hasMenu() { return this != CREATIVE && this != MANUAL_KU; }
    public boolean kineticBranch() { return ordinal() >= MANUAL_KU.ordinal() && ordinal() <= CONDENSER.ordinal(); }
    public boolean rotor() { return this == WIND_KU || this == WATER_KU; }
    public boolean electricSink() { return this == ELECTRIC_KU || this == ELECTRIC_HEAT || this == CONDENSER; }
    public int outputTankCapacity() { return this == STIRLING_KU ? 2000 : this == STEAM_KU || this == CONDENSER ? 1000 : 0; }
    public boolean fluidFuel() { return tankCapacity > 0; }
    /** Whether this generator has a rotor rendered in front of its casing. */
    public boolean rotorVisual() { return rotor() || this == WIND || this == WATER; }
    public static PowerUnitSpec find(String path) {
        for (PowerUnitSpec spec : values()) if (spec.id.equals(path)) return spec;
        return null;
    }
    public static PowerUnitSpec from(BlockState state) { return find(MachineFacingBlock.path(state)); }
}
