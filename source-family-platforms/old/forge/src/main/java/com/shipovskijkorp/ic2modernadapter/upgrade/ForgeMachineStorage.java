package com.shipovskijkorp.ic2modernadapter.upgrade;

import com.shipovskijkorp.ic2modernadapter.machine.AbstractBlastFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.AbstractElectricMachineBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.AbstractContainerProcessingMachine;
import com.shipovskijkorp.ic2modernadapter.furnace.AbstractElectricFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.furnace.AbstractInductionFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.storage.StorageFluidHandler;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

/** Bind the old-family processing inventories and canner/washer tanks without changing their saved types. */
public final class ForgeMachineStorage {
    private ForgeMachineStorage() {}
    public static void attach(AttachCapabilitiesEvent<BlockEntity> event){
        BlockEntity be=event.getObject();
        // Recycler and bottler already own their native capabilities.
        if(be instanceof AbstractContainerProcessingMachine) return;
        if (!(be instanceof AbstractElectricMachineBlockEntity || be instanceof AbstractBlastFurnaceBlockEntity
                || be instanceof AbstractElectricFurnaceBlockEntity || be instanceof AbstractInductionFurnaceBlockEntity || be instanceof com.shipovskijkorp.ic2modernadapter.crop.CropMachineEntityBase)) return;
        WorldlyContainer inv=(WorldlyContainer)be;
        // BlockEntity's constructor gathers caps before the subclass initializes its fields.
        java.util.List<LazyOptional<IItemHandler>> items=java.util.Arrays.stream(Direction.values())
                .map(side->LazyOptional.<IItemHandler>of(()->new SidedInvWrapper(inv,side))).toList();
        LazyOptional<IFluidHandler> fluids=be instanceof MachineFluidPorts ports
                ? LazyOptional.of(()->new StorageFluidHandler(ports.fluidPorts())):LazyOptional.empty();
        event.addCapability(new ResourceLocation("ic2ma","processing_storage"),new ICapabilityProvider(){
            @Override public <T> LazyOptional<T> getCapability(Capability<T> cap,Direction side){
                if(cap==ForgeCapabilities.ITEM_HANDLER)return items.get((side==null?Direction.DOWN:side).get3DDataValue()).cast();
                if(cap==ForgeCapabilities.FLUID_HANDLER)return fluids.cast();
                return LazyOptional.empty();
            }
        });
        event.addListener(()->{items.forEach(LazyOptional::invalidate);fluids.invalidate();});
    }
}
