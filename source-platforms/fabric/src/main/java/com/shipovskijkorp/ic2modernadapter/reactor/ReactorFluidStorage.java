package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.machine.Ic2FluidKind;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import java.util.Iterator;
import java.util.List;

/** Fabric's fluid units are converted to IC2's millibuckets with transaction rollback. */
public final class ReactorFluidStorage extends SnapshotParticipant<ReactorBlockEntityBase.TankSnapshot> implements Storage<FluidVariant> {
    private static final long UNIT = FluidConstants.BUCKET / 1000;
    private final ReactorBlockEntityBase core;
    private final StorageView<FluidVariant> input = new TankView(false), output = new TankView(true);
    public ReactorFluidStorage(ReactorBlockEntityBase core) { this.core = core; }
    public static void register() {
        for (String path : new String[]{"nuclear_reactor","reactor_chamber","reactor_fluid_port"}) {
            FluidStorage.SIDED.registerForBlockEntity((be,side) -> {
                var r = ReactorFluidAccess.resolve(be);
                return r instanceof ReactorBlockEntity reactor ? reactor.fluidStorage() : null;
            }, IC2ContentRegistries.blockEntityType(path).get());
        }
    }
    private boolean active() { return !core.isRemoved() && core.fluidMode(); }
    private static int mb(long units) { return (int)Math.min(ReactorBlockEntityBase.TANK_CAPACITY, Math.max(0L,units)/UNIT); }
    private static Ic2FluidKind kind(FluidVariant resource) {
        if (resource.isBlank() || !resource.equals(FluidVariant.of(resource.getFluid()))) return Ic2FluidKind.EMPTY;
        return ReactorFluidAccess.kind(resource.getFluid());
    }
    @Override public long insert(FluidVariant resource,long maxAmount,TransactionContext transaction) {
        if (!active()) return 0;
        Ic2FluidKind kind = kind(resource); int accepted = core.fillCold(kind,mb(maxAmount),true);
        if (accepted <= 0) return 0;
        updateSnapshots(transaction); return core.fillCold(kind,accepted,false)*UNIT;
    }
    @Override public long extract(FluidVariant resource,long maxAmount,TransactionContext transaction) {
        if (!active()) return 0;
        Ic2FluidKind kind = kind(resource); int accepted = core.drainHot(kind,mb(maxAmount),true);
        if (accepted <= 0) return 0;
        updateSnapshots(transaction); return core.drainHot(kind,accepted,false)*UNIT;
    }
    @Override public Iterator<StorageView<FluidVariant>> iterator() { return List.of(input,output).iterator(); }
    @Override protected ReactorBlockEntityBase.TankSnapshot createSnapshot() { return core.tankSnapshot(); }
    @Override protected void readSnapshot(ReactorBlockEntityBase.TankSnapshot snapshot) { core.restoreTanks(snapshot); }
    @Override protected void onFinalCommit() { core.setChanged(); }
    private final class TankView implements StorageView<FluidVariant> {
        private final boolean hot;
        private TankView(boolean hot) { this.hot = hot; }
        @Override public boolean isResourceBlank() { return getAmount() == 0; }
        @Override public FluidVariant getResource() {
            Ic2FluidKind kind = hot ? core.hotKind() : core.coldKind();
            return !active() || kind.isEmpty() ? FluidVariant.blank() : FluidVariant.of(ReactorFluidAccess.fluid(kind));
        }
        @Override public long getAmount() { return active() ? (hot ? core.hotAmount() : core.coldAmount())*UNIT : 0; }
        @Override public long getCapacity() { return active() ? ReactorBlockEntityBase.TANK_CAPACITY*UNIT : 0; }
        @Override public long extract(FluidVariant resource,long maxAmount,TransactionContext transaction) {
            return hot ? ReactorFluidStorage.this.extract(resource,maxAmount,transaction) : 0;
        }
    }
}
