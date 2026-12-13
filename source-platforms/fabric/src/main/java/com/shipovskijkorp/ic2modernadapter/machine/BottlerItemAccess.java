package com.shipovskijkorp.ic2modernadapter.machine;

import com.shipovskijkorp.ic2modernadapter.fluid.PlatformFluidVariantData;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

/** Item transfer transactions target a private inventory; no overflow can escape it. */
public final class BottlerItemAccess {
    private static final long UNIT = FluidConstants.BUCKET / 1000;
    private record Copy(SimpleContainer inventory, ContainerItemContext context) {
        Storage<FluidVariant> storage() { return context.find(FluidStorage.ITEM); }
        ItemStack result() { return inventory.getItem(0).copy(); }
    }
    private static Copy copy(ItemStack stack) {
        SimpleContainer inventory = new SimpleContainer(1);
        inventory.setItem(0, stack.copyWithCount(1));
        return new Copy(inventory, ContainerItemContext.ofSingleSlot(InventoryStorage.of(inventory,null).getSlot(0)));
    }
    public static BottlerTransfer drain(ItemStack stack, Fluid fluid, CompoundTag variant) {
        if (stack.isEmpty()) return null;
        Copy copy = copy(stack);
        var storage = copy.storage();
        if (storage == null) return null;
        FluidVariant selected = null;
        long moved = 0;
        try (Transaction tx = Transaction.openOuter()) {
            for (var view : storage) {
                FluidVariant offered = view.getResource();
                if (view.isResourceBlank() || !PlatformFluidVariantData.supported(offered)
                        || fluid != null && (!offered.equals(PlatformFluidVariantData.create(fluid, variant)))) continue;
                long amount = storage.extract(offered, Integer.MAX_VALUE * UNIT, tx);
                if (amount <= 0) continue;
                if (amount % UNIT != 0) return null;
                selected = offered; moved = amount; break;
            }
            if (selected == null) return null;
            tx.commit();
        }
        var updated = copy.storage();
        boolean empty = true;
        if (updated != null) try (Transaction tx = Transaction.openOuter()) {
            for (var view : updated) {
                if (!view.isResourceBlank() && view.extract(view.getResource(),Long.MAX_VALUE,tx) > 0) { empty = false; break; }
            }
        }
        return new BottlerTransfer(selected.getFluid(), PlatformFluidVariantData.data(selected), (int)(moved / UNIT), copy.result(), empty);
    }
    public static BottlerTransfer fill(ItemStack stack, Fluid fluid, CompoundTag variant, int available) {
        if (stack.isEmpty() || fluid == null || available <= 0) return null;
        Copy copy = copy(stack);
        var storage = copy.storage();
        if (storage == null) return null;
        FluidVariant resource = PlatformFluidVariantData.create(fluid, variant);
        long moved;
        try (Transaction tx = Transaction.openOuter()) {
            moved = storage.insert(resource, available * UNIT, tx);
            if (moved <= 0 || moved > available * UNIT || moved % UNIT != 0) return null;
            tx.commit();
        }
        var updated = copy.storage();
        boolean full = true;
        if (updated != null) try (Transaction tx = Transaction.openOuter()) {
            full = updated.insert(resource, Long.MAX_VALUE, tx) <= 0;
        }
        return new BottlerTransfer(fluid, variant.copy(), (int)(moved / UNIT), copy.result(), full);
    }
    public static boolean canFill(ItemStack stack) {
        if (stack.isEmpty()) return false;
        var storage = copy(stack).storage();
        if (storage == null) return false;
        for (var view : storage) if (view.getAmount() < view.getCapacity()) return true;
        return false;
    }
    private BottlerItemAccess() { }
}
