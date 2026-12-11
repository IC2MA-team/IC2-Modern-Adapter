package com.shipovskijkorp.ic2modernadapter.platform.storage;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel;
import com.shipovskijkorp.ic2modernadapter.fluid.PlatformFluidVariantData;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantItemStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

/** Atomic Fabric transfer view of the fuel tank, using 81 droplets per mB. */
public final class FabricJetpackStorage extends SingleVariantItemStorage<FluidVariant> {
    private static final long UNIT = 81L;
    public FabricJetpackStorage(ContainerItemContext context) { super(context); }
    @Override protected FluidVariant getBlankResource() { return FluidVariant.blank(); }
    @Override protected FluidVariant getResource(ItemVariant variant) {
        return getAmount(variant) == 0 || JetpackFuel.fluid() == net.minecraft.world.level.material.Fluids.EMPTY
                ? FluidVariant.blank() : FluidVariant.of(JetpackFuel.fluid());
    }
    @Override protected long getAmount(ItemVariant variant) { return JetpackFuel.stored(variant.toStack()) * UNIT; }
    @Override protected long getCapacity(FluidVariant resource) { return JetpackFuel.CAPACITY * UNIT; }
    private static boolean allowed(FluidVariant resource) {
        return !resource.isBlank() && JetpackFuel.accepts(resource.getFluid())
                && PlatformFluidVariantData.supported(resource) && PlatformFluidVariantData.data(resource).isEmpty();
    }
    @Override public long insert(FluidVariant resource, long maxAmount, TransactionContext tx) {
        return allowed(resource) && maxAmount >= UNIT ? super.insert(resource, maxAmount - maxAmount % UNIT, tx) : 0;
    }
    @Override public long extract(FluidVariant resource, long maxAmount, TransactionContext tx) {
        return allowed(resource) && maxAmount >= UNIT ? super.extract(resource, maxAmount - maxAmount % UNIT, tx) : 0;
    }
    @Override protected ItemVariant getUpdatedVariant(ItemVariant current, FluidVariant resource, long amount) {
        return ItemVariant.of(JetpackFuel.copyWithFuel(current.toStack(), resource.isBlank() ? 0 : (int)(amount / UNIT)));
    }
}
