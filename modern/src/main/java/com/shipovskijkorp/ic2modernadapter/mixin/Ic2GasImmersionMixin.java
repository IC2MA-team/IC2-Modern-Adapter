package com.shipovskijkorp.ic2modernadapter.mixin;

import com.shipovskijkorp.ic2modernadapter.fluid.PlatformFluid;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class Ic2GasImmersionMixin {
    // Loader-added method, not a remapped Minecraft method. canSwim(false) only
    // controls the swimming pose; the immersion map also drives travel and jumps.
    @Inject(method = "setFluidTypeHeight", at = @At("HEAD"), cancellable = true, remap = false)
    private void ic2ma$ignoreGasImmersion(FluidType type, double height, CallbackInfo ci) {
        if (PlatformFluid.ignoresEntityImmersion(type)) ci.cancel();
    }
}
