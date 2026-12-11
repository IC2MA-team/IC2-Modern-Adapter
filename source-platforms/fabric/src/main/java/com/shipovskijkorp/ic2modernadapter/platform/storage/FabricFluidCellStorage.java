package com.shipovskijkorp.ic2modernadapter.platform.storage;

import com.shipovskijkorp.ic2modernadapter.content.NativeContent;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellMath;
import com.shipovskijkorp.ic2modernadapter.fluid.PlatformFluidVariantData;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantItemStorage;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

/** Fabric Transfer API view of the same 1000 mB cell used by Forge and NeoForge. */
public final class FabricFluidCellStorage extends SingleVariantItemStorage<FluidVariant> {
    public FabricFluidCellStorage(ContainerItemContext context) {
        super(context);
    }

    public static void register() {
        FluidStorage.ITEM.registerForItems((stack, context) -> new FabricFluidCellStorage(context),
                IC2ContentRegistries.itemGroup(NativeContent.Group.FLUID_CELL));
        FluidStorage.ITEM.registerForItems((stack, context) -> new FabricJetpackStorage(context),
                IC2ContentRegistries.item("jetpack").get());
        FluidStorage.ITEM.registerForItems((stack, context) -> new FabricFoamStorage(context, stack),
                IC2ContentRegistries.item("cf_pack").get(), IC2ContentRegistries.item("foam_sprayer").get());
    }

    @Override
    protected FluidVariant getBlankResource() {
        return FluidVariant.blank();
    }

    @Override
    protected FluidVariant getResource(ItemVariant currentVariant) {
        FluidCellData.Contents contents = FluidCellData.read(currentVariant.toStack());
        return contents.isEmpty() ? FluidVariant.blank()
                : PlatformFluidVariantData.create(contents.fluid(), contents.fluidData());
    }

    @Override
    protected long getAmount(ItemVariant currentVariant) {
        return FluidCellMath.quantizeDroplets(FluidCellData.read(currentVariant.toStack()).amountDroplets());
    }

    @Override
    protected long getCapacity(FluidVariant resource) {
        return FluidCellMath.CAPACITY_DROPLETS;
    }

    @Override
    public long insert(FluidVariant resource, long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
        if (!PlatformFluidVariantData.supported(resource)) return 0L;
        long wholeMillibuckets = FluidCellMath.quantizeDroplets(maxAmount);
        if (wholeMillibuckets <= 0L) return 0L;
        return super.insert(resource, wholeMillibuckets, transaction);
    }

    @Override
    public long extract(FluidVariant resource, long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
        if (!PlatformFluidVariantData.supported(resource)) return 0L;
        long wholeMillibuckets = FluidCellMath.quantizeDroplets(maxAmount);
        if (wholeMillibuckets <= 0L) return 0L;
        return super.extract(resource, wholeMillibuckets, transaction);
    }

    @Override
    protected ItemVariant getUpdatedVariant(ItemVariant currentVariant, FluidVariant newResource, long newAmount) {
        ItemStack current = currentVariant.toStack();
        long amount = FluidCellMath.quantizeDroplets(newAmount);
        ItemStack updated = amount <= 0L || newResource.isBlank()
                ? FluidCellData.withContents(current, Fluids.EMPTY, 0L)
                : FluidCellData.withContents(current, newResource.getFluid(), amount,
                        PlatformFluidVariantData.data(newResource));
        return ItemVariant.of(updated);
    }
}
