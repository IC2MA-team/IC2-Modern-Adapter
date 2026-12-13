package com.shipovskijkorp.ic2modernadapter.platform.storage;
import com.shipovskijkorp.ic2modernadapter.fluid.PlatformFluidVariantData;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

public final class PlatformStorage {
    private static final long UNITS_PER_MB = FluidConstants.BUCKET / 1000;
    private PlatformStorage() {}
    public static ItemStorage items(Level level, BlockPos pos, Direction side) {
        if (level == null || pos == null) return null;
        Storage<ItemVariant> storage = net.fabricmc.fabric.api.transfer.v1.item.ItemStorage.SIDED.find(level, pos, side);
        return storage == null ? null : new FabricItems(storage);
    }
    public static FluidStorage fluids(Level level, BlockPos pos, Direction side) {
        if (level == null || pos == null) return null;
        Storage<FluidVariant> storage = net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage.SIDED.find(level, pos, side);
        return storage == null ? null : new FabricFluids(storage);
    }
    public static FluidStorage wrapFluids(Storage<FluidVariant> storage) { return storage == null ? null : new FabricFluids(storage); }
    private record FabricItems(Storage<ItemVariant> nativeStorage) implements ItemStorage {
        @Override public java.util.List<ItemStack> resources() {
            var result=new java.util.ArrayList<ItemStack>();
            for(var view:nativeStorage) if(!view.isResourceBlank() && view.getAmount()>0)
                result.add(view.getResource().toStack(1));
            return result;
        }
        @Override public ItemStack insert(ItemStack stack, boolean simulate) {
            if (stack.isEmpty()) return ItemStack.EMPTY;
            try (Transaction tx = Transaction.openOuter()) {
                long accepted = nativeStorage.insert(ItemVariant.of(stack), stack.getCount(), tx);
                if (!simulate && accepted > 0) tx.commit();
                return accepted >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - (int) accepted);
            }
        }
        @Override public ItemStack extract(ItemStack resource, int maxCount, boolean simulate) {
            if (resource.isEmpty() || maxCount <= 0) return ItemStack.EMPTY;
            try (Transaction tx = Transaction.openOuter()) {
                ItemVariant variant = ItemVariant.of(resource);
                long extracted = nativeStorage.extract(variant, Math.min(maxCount, resource.getMaxStackSize()), tx);
                if (!simulate && extracted > 0) tx.commit();
                return extracted <= 0 ? ItemStack.EMPTY : variant.toStack((int) extracted);
            }
        }
    }
    private record FabricFluids(Storage<FluidVariant> nativeStorage) implements FluidStorage {
        @Override public int insert(Fluid fluid,int maxMb,boolean simulate) {
            return insert(fluid, new net.minecraft.nbt.CompoundTag(), maxMb, simulate);
        }
        @Override public int insert(Fluid fluid,net.minecraft.nbt.CompoundTag data,int maxMb,boolean simulate) {
            if(fluid==null||fluid==net.minecraft.world.level.material.Fluids.EMPTY||maxMb<=0)return 0;
            try(Transaction tx=Transaction.openOuter()) {
                long moved=nativeStorage.insert(PlatformFluidVariantData.create(fluid,data),maxMb*UNITS_PER_MB,tx);
                if(moved<=0||moved%UNITS_PER_MB!=0)return 0;
                if(!simulate)tx.commit();
                return (int)(moved/UNITS_PER_MB);
            }
        }
        @Override public int moveTo(FluidStorage destination, Predicate<Fluid> allowed, int maxMb, boolean simulate,
                                    BiConsumer<Fluid, Integer> recoverOutput) {
            if (!(destination instanceof FabricFluids target) || nativeStorage == target.nativeStorage || maxMb <= 0) return 0;
            try (Transaction tx = Transaction.openOuter()) {
                long moved = StorageUtil.move(nativeStorage, target.nativeStorage,
                        variant -> allowed.test(variant.getFluid()), maxMb * UNITS_PER_MB, tx);
                // The shared contract reports mB: a fractional result must not be silently committed.
                if (moved <= 0 || moved % UNITS_PER_MB != 0) return 0;
                if (!simulate) tx.commit();
                return (int) (moved / UNITS_PER_MB);
            }
        }
    }
}
