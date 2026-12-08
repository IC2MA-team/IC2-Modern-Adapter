package com.shipovskijkorp.ic2modernadapter.reactor;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.*;
import net.minecraft.core.Direction;

final class ReactorPortPlatform {
    static void transfer(ReactorPartBlockEntity port, ReactorBlockEntityBase core, Direction side, boolean pulling, int rate) {
        var level = port.getLevel(); var target = port.getBlockPos().relative(side);
        var neighbor = level.getBlockEntity(target);
        if (neighbor != null && ReactorFluidAccess.resolve(neighbor) == core) return;
        IFluidHandler adjacent = level.getBlockEntity(target) == null ? null : level.getBlockEntity(target).getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER, side.getOpposite()).orElse(null);
        if (adjacent == null) return;
        IFluidHandler own = new ReactorFluidHandler(port);
        IFluidHandler source = pulling ? adjacent : own, dest = pulling ? own : adjacent;
        // Select a compatible resource rather than blindly pulling from the first tank.
        for (int i=0;i<source.getTanks();i++) {
            FluidStack available = source.getFluidInTank(i);
            if (available.isEmpty()) continue;
            FluidStack request = available.copy(); request.setAmount(Math.min(rate,available.getAmount()));
            FluidStack preview = source.drain(request,SIMULATE);
            if (preview.isEmpty()) continue;
            int accepted = Math.min(preview.getAmount(),dest.fill(preview,SIMULATE));
            if (accepted <= 0) continue;
            FluidStack wanted = preview.copy(); wanted.setAmount(accepted);
            FluidStack drained = source.drain(wanted,EXECUTE);
            if (drained.isEmpty()) continue;
            int delivered = dest.fill(drained,EXECUTE);
            if (delivered < drained.getAmount()) {
                int leftover = drained.getAmount()-Math.max(0,delivered);
                if (pulling) { FluidStack rest = drained.copy(); rest.setAmount(leftover); source.fill(rest,EXECUTE); }
                else core.restoreHot(ReactorFluidAccess.kind(drained.getFluid()),leftover);
            }
            return;
        }
    }
}
