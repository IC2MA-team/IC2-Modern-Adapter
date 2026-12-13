package com.shipovskijkorp.ic2modernadapter.fluid;

import java.util.Arrays;
import java.util.List;

/** Gameplay parameters of the fluids actually registered by IC2 2.8.222. No resource data. */
public enum Ic2FluidSpec {
    UU_MATTER(3867955,3000,3000,0,300,false,true),
    CONSTRUCTION_FOAM(0x202020,10000,50000,0,300,false,true),
    COOLANT(1333866,1000,3000,0,300,false,true),
    CREOSOTE(4012298,10000,50000,0,300,false,true),
    HOT_COOLANT(11872308,1000,3000,0,1200,false,true),
    PAHOEHOE_LAVA(8090732,50000,250000,10,1200,false,false),
    BIOMASS(3632933,1000,3000,0,300,false,true),
    BIOGAS(10983500,1000,3000,0,300,true,false),
    DISTILLED_WATER(4413173,1000,1000,0,300,false,true),
    SUPERHEATED_STEAM(13291985,-3000,100,0,600,true,false),
    STEAM(0xBCBCBC,-800,300,0,420,true,false),
    HOT_WATER(4644607,1000,1000,0,350,false,true),
    WEED_EX(478996,1000,1000,0,300,false,false),
    AIR(0xDCDCDC,0,500,0,300,true,false),
    HYDROGEN(0xDCDCDC,0,500,0,300,true,false),
    OXYGEN(0xDCDCDC,0,500,0,300,true,false),
    HEAVY_WATER(4413173,1000,1000,0,300,false,true),
    MILK(0xFCFCFC,1050,1000,0,300,false,true);

    private final String path = name().toLowerCase(java.util.Locale.ROOT);
    public final int mapColor, density, viscosity, luminosity, temperature;
    public final boolean gaseous, separateFlowTexture;
    Ic2FluidSpec(int mapColor, int density, int viscosity, int luminosity, int temperature,
                 boolean gaseous, boolean separateFlowTexture) {
        this.mapColor = mapColor; this.density = density; this.viscosity = viscosity;
        this.luminosity = luminosity; this.temperature = temperature;
        this.gaseous = gaseous; this.separateFlowTexture = separateFlowTexture;
    }
    public String path() { return path; }
    public boolean rises() { return density <= 0; }
    /** Original water-material fluids, including the liquid-like biogas exception. */
    public boolean waterLike() {
        return switch (this) {
            case STEAM, SUPERHEATED_STEAM, AIR, HYDROGEN, OXYGEN -> false;
            default -> true;
        };
    }
    public int tickDelay() { return Math.max(1, viscosity / 200); }
    public String stillTexture() { return "ic2ma:block/fluid/" + path + "_still"; }
    public String flowTexture() { return separateFlowTexture ? "ic2ma:block/fluid/" + path + "_flow" : stillTexture(); }
    public String translationKey() { return "ic2ma." + path; }
    public String bucketPath() { return path + "_bucket"; }
    public boolean dispersesWhenBlockPlaced() { return this == AIR || this == BIOGAS; }
    public static Ic2FluidSpec find(String path) {
        for (Ic2FluidSpec spec : values()) if (spec.path.equals(path)) return spec;
        return null;
    }
    public static Ic2FluidSpec require(String path) {
        Ic2FluidSpec spec = find(path);
        if (spec == null) throw new IllegalArgumentException("Unknown IC2 fluid " + path);
        return spec;
    }
    public static List<String> paths() { return Arrays.stream(values()).map(Ic2FluidSpec::path).toList(); }
}
