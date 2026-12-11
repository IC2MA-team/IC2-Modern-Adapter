package com.shipovskijkorp.ic2modernadapter.fluid;

import com.shipovskijkorp.ic2modernadapter.content.NativeContent;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Registers fluid handling on every legacy and dynamically filled fluid-cell item. */
public final class NeoFluidCellCapabilities {
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.FluidHandler.ITEM,
                (stack, context) -> stack.getCount() == 1 ? new NeoFluidCellItemHandler(stack) : null,
                IC2ContentRegistries.itemGroup(NativeContent.Group.FLUID_CELL));
        event.registerItem(Capabilities.FluidHandler.ITEM,
                (stack, context) -> stack.getCount() == 1 ? new NeoFluidCellItemHandler(stack) : null,
                IC2ContentRegistries.item("jetpack").get(), IC2ContentRegistries.item("cf_pack").get(), IC2ContentRegistries.item("foam_sprayer").get());
    }

    private NeoFluidCellCapabilities() {}
}
