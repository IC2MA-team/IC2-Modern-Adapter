package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public final class NeoReactorCapabilities {
    public static void register(RegisterCapabilitiesEvent event) {
        for (String id : new String[]{"nuclear_reactor","reactor_chamber","reactor_fluid_port"}) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, IC2ContentRegistries.blockEntityType(id).get(), (be, side) -> new ReactorFluidHandler(be));
        }
    }
    private NeoReactorCapabilities() {}
}
