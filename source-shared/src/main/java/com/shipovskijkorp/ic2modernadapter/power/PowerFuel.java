package com.shipovskijkorp.ic2modernadapter.power;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Energy budget in EU per millibucket and maximum EU generated per tick. */
public record PowerFuel(int energyPerMb, int rate) {
    public static PowerFuel forFluid(PowerUnitSpec spec, Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY) return null;
        if (spec == PowerUnitSpec.GEO) return fluid == Fluids.LAVA ? new PowerFuel(10, 20) : null;
        if (spec==PowerUnitSpec.STEAM_KU||spec==PowerUnitSpec.CONDENSER) return KineticUnit.steam(fluid)?new PowerFuel(0,0):null;
        if (spec==PowerUnitSpec.STIRLING_KU) return KineticUnit.huPerMb(fluid)>0?new PowerFuel(0,0):null;
        if (spec==PowerUnitSpec.BOILER) return fluid==Fluids.WATER||fluid==KineticUnit.fluid("distilled_water")?new PowerFuel(0,0):null;
        if (spec == PowerUnitSpec.SOLAR_DISTILLER) return fluid == Fluids.WATER ? new PowerFuel(0,0) : null;
        if (spec == PowerUnitSpec.LIQUID_EXCHANGER) {
            var id = BuiltInRegistries.FLUID.getKey(fluid);
            return id != null && LiquidHeatExchange.recipe(id.toString()) != null ? new PowerFuel(0, 0) : null;
        }
        if (spec == PowerUnitSpec.FLUID_HEAT) return UtilityRules.fluidHeat(BuiltInRegistries.FLUID.getKey(fluid).toString()) != null ? new PowerFuel(0,0) : null;
        if (spec != PowerUnitSpec.SEMIFLUID) return null;
        var id = BuiltInRegistries.FLUID.getKey(fluid);
        if (id == null) return null;
        if (id.getNamespace().equals("ic2ma")) {
            return switch (id.getPath()) {
                case "biogas" -> new PowerFuel(32, 16);
                case "creosote" -> new PowerFuel(3, 8);
                case "biomass" -> new PowerFuel(8, 8);
                default -> null;
            };
        }
        // These are the external fuel names accepted by Experimental. Never register fake fluids.
        return switch (id.getPath()) {
            case "oil" -> new PowerFuel(16, 8);
            case "fuel", "bio.ethanol", "bioethanol" -> new PowerFuel(128, 32);
            case "biomass" -> new PowerFuel(8, 8);
            default -> null;
        };
    }
}
