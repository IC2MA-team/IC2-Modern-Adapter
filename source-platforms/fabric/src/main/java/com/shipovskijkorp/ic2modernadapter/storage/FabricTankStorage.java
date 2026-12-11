package com.shipovskijkorp.ic2modernadapter.storage;

import com.shipovskijkorp.ic2modernadapter.fluid.PlatformFluidVariantData;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;

final class FabricTankStorage extends SnapshotParticipant<com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir.Snapshot> implements Storage<FluidVariant> {
    static final long UNIT=FluidConstants.BUCKET/1000;
    private final com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir tank;
    FabricTankStorage(com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir tank) { this.tank=tank; }
    private int whole(long n) { return (int)Math.min(tank.fluidCapacity(),Math.max(0,n)/UNIT); }
    @Override public long insert(FluidVariant resource,long max,TransactionContext tx) {
        if (resource.isBlank() || !PlatformFluidVariantData.supported(resource)) return 0;
        var data=PlatformFluidVariantData.data(resource);
        int n=tank.fill(resource.getFluid(),data,whole(max),true);
        if (n<=0) return 0;
        updateSnapshots(tx); return tank.fill(resource.getFluid(),data,n,false)*UNIT;
    }
    @Override public long extract(FluidVariant resource,long max,TransactionContext tx) {
        if (resource.isBlank() || !PlatformFluidVariantData.supported(resource)) return 0;
        var data=PlatformFluidVariantData.data(resource);
        int n=tank.drain(resource.getFluid(),data,whole(max),true);
        if (n<=0) return 0;
        updateSnapshots(tx); return tank.drain(resource.getFluid(),data,n,false)*UNIT;
    }
    @Override protected com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir.Snapshot createSnapshot() { return tank.snapshot(); }
    @Override protected void readSnapshot(com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir.Snapshot snapshot) { tank.restore(snapshot); }
    @Override protected void onFinalCommit() { tank.fluidChanged(); }
    @Override public Iterator<StorageView<FluidVariant>> iterator() {
        StorageView<FluidVariant> view=new StorageView<>() {
            @Override public boolean isResourceBlank() { return getAmount()==0; }
            @Override public FluidVariant getResource() { return isResourceBlank()?FluidVariant.blank():PlatformFluidVariantData.create(tank.fluid(),tank.variant()); }
            @Override public long getAmount() { return tank.isRemoved()?0:tank.amount()*UNIT; }
            @Override public long getCapacity() { return tank.isRemoved()?0:tank.fluidCapacity()*UNIT; }
            @Override public long extract(FluidVariant r,long max,TransactionContext tx) { return FabricTankStorage.this.extract(r,max,tx); }
        };
        return List.of(view).iterator();
    }
}
