package com.shipovskijkorp.ic2modernadapter.mixin;

import com.shipovskijkorp.ic2modernadapter.boat.IndustrialBoat;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Vanilla liquid checks are present on Fabric, not on the Forge-patched Boat. */
@Mixin(Boat.class)
public abstract class IndustrialBoatFluidMixin {
    @Redirect(method = {"checkInWater", "isUnderwater", "getWaterLevelAbove"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z"), require = 3)
    private boolean ic2ma$liquid(FluidState fluid, TagKey<Fluid> tag) {
        return fluid.is(tag) || tag.equals(FluidTags.WATER) && (Object) this instanceof IndustrialBoat boat
                && boat.kind().lavaSafe() && fluid.is(FluidTags.LAVA);
    }
}
