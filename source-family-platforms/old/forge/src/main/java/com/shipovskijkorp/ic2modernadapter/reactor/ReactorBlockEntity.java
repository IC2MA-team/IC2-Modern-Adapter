package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.state.BlockState;

/** Forge 1.20.1 persistence bridge for the shared reactor behavior. */
public final class ReactorBlockEntity extends ReactorBlockEntityBase {
    public ReactorBlockEntity(BlockPos pos, BlockState state) {
        super(IC2ContentRegistries.blockEntityType("nuclear_reactor").get(), pos, state);
    }

    private net.minecraftforge.common.util.LazyOptional<net.minecraftforge.fluids.capability.IFluidHandler> fluids = net.minecraftforge.common.util.LazyOptional.of(() -> new ReactorFluidHandler(this));
    @Override public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> cap, net.minecraft.core.Direction side) {
        return cap == net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER ? fluids.cast() : super.getCapability(cap,side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); fluids.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); fluids = net.minecraftforge.common.util.LazyOptional.of(() -> new ReactorFluidHandler(this)); }

    public static boolean isPartPath(String path) {
        return java.util.Set.of("reactor_chamber", "reactor_access_hatch", "reactor_redstone_port", "reactor_fluid_port").contains(path);
    }

    @Override
    protected MenuType<?> reactorMenuType() {
        return com.shipovskijkorp.ic2modernadapter.generator.GeneratorPlatform.reactorMenuType();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, mutableItems());
        saveReactorState(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        ContainerHelper.loadAllItems(tag, mutableItems());
        loadReactorState(tag);
    }
}
