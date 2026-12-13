package com.shipovskijkorp.ic2modernadapter.client.screen;

import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;

/** Both supported Fabric families expose the same fluid rendering contract. */
final class PowerFluidClient {
    private PowerFluidClient() {}
    static GuiFluidAppearance appearance(Fluid fluid,int amount) {
        var handler=FluidRenderHandlerRegistry.INSTANCE.get(fluid);
        if (handler==null) return GuiFluidAppearance.missing();
        var state=fluid.defaultFluidState();
        var sprites=handler.getFluidSprites(null,null,state);
        if (sprites==null || sprites.length==0 || sprites[0]==null) return GuiFluidAppearance.missing();
        return new GuiFluidAppearance(sprites[0],handler.getFluidColor(null,null,state)|0xff000000);
    }
    static Component name(Fluid fluid,int amount) {
        return FluidVariantAttributes.getName(FluidVariant.of(fluid));
    }
}
