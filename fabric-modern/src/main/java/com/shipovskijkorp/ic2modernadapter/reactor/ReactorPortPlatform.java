package com.shipovskijkorp.ic2modernadapter.reactor;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.Direction;

final class ReactorPortPlatform {
    static void transfer(ReactorPartBlockEntity port, ReactorBlockEntityBase core, Direction side, boolean pulling, int rate) {
        var level = port.getLevel(); var target = port.getBlockPos().relative(side);
        var adjacent = FluidStorage.SIDED.find(level, target, side.getOpposite());
        if (adjacent == null || !(core instanceof ReactorBlockEntity reactor)) return;
        var own = reactor.fluidStorage();
        if (adjacent == own) return;
        try (Transaction tx = Transaction.openOuter()) {
            long moved = StorageUtil.move(pulling ? adjacent : own, pulling ? own : adjacent,
                    variant -> pulling ? ReactorBlockEntityBase.coldFluid(ReactorFluidAccess.kind(variant.getFluid())) : variant.equals(FluidVariant.of(ReactorFluidAccess.fluid(core.hotKind()))),
                    rate * (FluidConstants.BUCKET / 1000), tx);
            if (moved > 0) tx.commit();
        }
    }
}
