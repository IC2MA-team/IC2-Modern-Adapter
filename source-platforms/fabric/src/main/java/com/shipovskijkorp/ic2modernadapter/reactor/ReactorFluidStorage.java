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
import net.minecraft.world.level.block.entity.BlockEntity;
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
                if (be instanceof ReactorBlockEntity reactor) return reactor.fluidStorage();
                return new PortStorage(be);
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
    /** A cached lookup must represent its port, not keep a detached route to the old core. */
    private static final class PortStorage implements Storage<FluidVariant> {
        private final BlockEntity port;
        private final StorageView<FluidVariant> input = new PortTankView(false), output = new PortTankView(true);

        private PortStorage(BlockEntity port) { this.port = port; }

        private ReactorFluidStorage connected() {
            if (port.isRemoved() || port.getLevel() == null || !port.getLevel().hasChunkAt(port.getBlockPos())
                    || port.getLevel().getBlockEntity(port.getBlockPos()) != port) return null;
            var target = ReactorFluidAccess.resolve(port);
            return target instanceof ReactorBlockEntity reactor ? reactor.fluidStorage() : null;
        }

        @Override public long insert(FluidVariant resource, long amount, TransactionContext tx) {
            var storage = connected();
            return storage == null ? 0 : storage.insert(resource, amount, tx);
        }

        @Override public long extract(FluidVariant resource, long amount, TransactionContext tx) {
            var storage = connected();
            return storage == null ? 0 : storage.extract(resource, amount, tx);
        }

        @Override public Iterator<StorageView<FluidVariant>> iterator() { return List.of(input, output).iterator(); }

        private final class PortTankView implements StorageView<FluidVariant> {
            private final boolean hot;

            private PortTankView(boolean hot) { this.hot = hot; }

            private StorageView<FluidVariant> target() {
                var storage = connected();
                return storage == null ? null : hot ? storage.output : storage.input;
            }

            @Override public boolean isResourceBlank() { return getAmount() == 0; }

            @Override public FluidVariant getResource() {
                var view = target();
                return view == null ? FluidVariant.blank() : view.getResource();
            }

            @Override public long getAmount() {
                var view = target();
                return view == null ? 0 : view.getAmount();
            }

            @Override public long getCapacity() {
                var view = target();
                return view == null ? 0 : view.getCapacity();
            }

            @Override public long extract(FluidVariant resource, long amount, TransactionContext tx) {
                return hot ? PortStorage.this.extract(resource, amount, tx) : 0;
            }
        }
    }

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
