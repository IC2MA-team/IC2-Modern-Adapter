package com.shipovskijkorp.ic2modernadapter.platform.storage;

import com.shipovskijkorp.ic2modernadapter.content.item.FoamCharge;
import com.shipovskijkorp.ic2modernadapter.fluid.PortableFluidTank;
import com.shipovskijkorp.ic2modernadapter.fluid.PlatformFluidVariantData;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantItemStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

/** Atomic Fabric transfer view of the fuel tank, using 81 droplets per mB. */
public final class FabricFoamStorage extends SingleVariantItemStorage<FluidVariant> {
    private static final long UNIT = 81L;
    private final ItemStack tank;
    public FabricFoamStorage(ContainerItemContext context, ItemStack tank) { super(context); this.tank = tank.copyWithCount(1); }
    @Override protected FluidVariant getBlankResource() { return FluidVariant.blank(); }
    @Override protected FluidVariant getResource(ItemVariant variant) {
        return getAmount(variant) == 0 || PortableFluidTank.fluid(tank) == net.minecraft.world.level.material.Fluids.EMPTY
                ? FluidVariant.blank() : FluidVariant.of(PortableFluidTank.fluid(tank));
    }
    @Override protected long getAmount(ItemVariant variant) { return FoamCharge.get(variant.toStack()) * UNIT; }
    @Override protected long getCapacity(FluidVariant resource) { return FoamCharge.capacity(tank) * UNIT; }
    private boolean allowed(FluidVariant resource) {
        return !resource.isBlank() && PortableFluidTank.accepts(tank, resource.getFluid())
                && PlatformFluidVariantData.supported(resource) && PlatformFluidVariantData.data(resource).isEmpty();
    }
    @Override public long insert(FluidVariant resource, long maxAmount, TransactionContext tx) {
        return allowed(resource) && maxAmount >= UNIT ? super.insert(resource, maxAmount - maxAmount % UNIT, tx) : 0;
    }
    @Override public long extract(FluidVariant resource, long maxAmount, TransactionContext tx) {
        return allowed(resource) && maxAmount >= UNIT ? super.extract(resource, maxAmount - maxAmount % UNIT, tx) : 0;
    }
    @Override protected ItemVariant getUpdatedVariant(ItemVariant current, FluidVariant resource, long amount) {
        return ItemVariant.of(PortableFluidTank.copyWithFuel(current.toStack(), resource.isBlank() ? 0 : (int)(amount / UNIT)));
    }
}
