package com.shipovskijkorp.ic2modernadapter.client.screen;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/** Resolve external as well as native fluid visuals through the loader's client API. */
final class PowerFluidClient {
    private PowerFluidClient() {}
    static GuiFluidAppearance appearance(Fluid fluid,int amount) {
        var stack=new FluidStack(fluid,amount);
        var extensions=IClientFluidTypeExtensions.of(fluid);
        return new GuiFluidAppearance(GuiFluidAppearance.sprite(extensions.getStillTexture(stack)),extensions.getTintColor(stack));
    }
    static Component name(Fluid fluid,int amount) {
        return new FluidStack(fluid,amount).getDisplayName();
    }
}
