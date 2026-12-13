package com.shipovskijkorp.ic2modernadapter.power;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;

/** Fabric fuel input, with full rollback and whole-millibucket accounting. */
public final class PowerFluidStorage extends SnapshotParticipant<PowerUnitBlockEntityBase.TankSnapshot> implements Storage<FluidVariant> {
    private static final long UNIT=FluidConstants.BUCKET/1000;
    private final PowerUnitBlockEntityBase unit;
    public PowerFluidStorage(PowerUnitBlockEntityBase unit) { this.unit=unit; }
    public static void register() {
        for(var spec:PowerUnitSpec.values()) if(spec.fluidFuel())
            FluidStorage.SIDED.registerForBlockEntity((be,side) -> be instanceof PowerUnitBlockEntity power ? power.fluidStorage():null,
                    IC2ContentRegistries.blockEntityType(spec.id).get());
    }
    @Override public long insert(FluidVariant resource,long maxAmount,TransactionContext tx) {
        if(resource.isBlank() || !resource.equals(FluidVariant.of(resource.getFluid())) || maxAmount<=0) return 0;
        int requested=(int)Math.min(unit.spec().tankCapacity,maxAmount/UNIT);
        int amount=unit.fill(resource.getFluid(),requested,true);
        if(amount<=0) return 0;
        updateSnapshots(tx);
        return unit.fill(resource.getFluid(),amount,false)*UNIT;
    }
    @Override public long extract(FluidVariant resource,long maxAmount,TransactionContext tx) {
        if(resource.isBlank() || !resource.equals(FluidVariant.of(resource.getFluid())) || maxAmount<=0) return 0;
        int n=unit.drainOutput(resource.getFluid(),(int)Math.min(unit.spec().outputTankCapacity(),maxAmount/UNIT),true);
        if(n<=0)return 0; updateSnapshots(tx); return unit.drainOutput(resource.getFluid(),n,false)*UNIT;
    }
    @Override public boolean supportsExtraction() { return unit.spec().outputTankCapacity()>0; }
    @Override protected PowerUnitBlockEntityBase.TankSnapshot createSnapshot() { return unit.tankSnapshot(); }
    @Override protected void readSnapshot(PowerUnitBlockEntityBase.TankSnapshot snapshot) { unit.restoreTank(snapshot); }
    @Override protected void onFinalCommit() { unit.setChanged(); }
    @Override public Iterator<StorageView<FluidVariant>> iterator() {
        StorageView<FluidVariant> view=new StorageView<>() {
            @Override public boolean isResourceBlank() { return getAmount()==0; }
            @Override public FluidVariant getResource() { return isResourceBlank()?FluidVariant.blank():FluidVariant.of(unit.tankFluid()); }
            @Override public long getAmount() { return unit.isRemoved()?0:unit.tankAmount()*UNIT; }
            @Override public long getCapacity() { return unit.isRemoved()?0:unit.spec().tankCapacity*UNIT; }
            @Override public long extract(FluidVariant resource,long maxAmount,TransactionContext tx) { return 0; }
        };
        if(unit.spec().outputTankCapacity()==0)return List.of(view).iterator();
        StorageView<FluidVariant> output=new StorageView<>() {
            @Override public boolean isResourceBlank() {return getAmount()==0;}
            @Override public FluidVariant getResource() {return isResourceBlank()?FluidVariant.blank():FluidVariant.of(unit.outputFluid());}
            @Override public long getAmount() {return unit.isRemoved()?0:unit.outputAmount()*UNIT;}
            @Override public long getCapacity() {return unit.isRemoved()?0:unit.spec().outputTankCapacity()*UNIT;}
            @Override public long extract(FluidVariant resource,long maxAmount,TransactionContext tx) {return PowerFluidStorage.this.extract(resource,maxAmount,tx);}
        };
        return List.of(view,output).iterator();
    }
}
