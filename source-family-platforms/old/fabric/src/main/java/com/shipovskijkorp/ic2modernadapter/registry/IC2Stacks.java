package com.shipovskijkorp.ic2modernadapter.registry;

import net.minecraft.world.item.ItemStack;

/** Native stack factory and per-stack state helpers. */
public final class IC2Stacks {
    public static ItemStack create(String path) {
        return new ItemStack(IC2ContentRegistries.item(path).get());
    }
    public static ItemStack copyItemState(ItemStack source, ItemStack target) {
        if (source.hasTag()) target.setTag(source.getTag().copy());
        return target;
    }
    public static String path(ItemStack stack) {
        return com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.itemPath(stack);
    }

    public static long euStored(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) {
            return 0L;
        }
        return Math.max(0L, stack.getTag().getLong("charge"));
    }

    public static void setEuStored(ItemStack stack, long amount) {
        if (stack == null || stack.isEmpty()) return;
        var tag = electricData(stack);
        if (amount <= 0L) tag.remove("charge"); else tag.putDouble("charge", (double) amount);
        setElectricData(stack, tag);
    }
    public static int chargeMode(ItemStack stack) {
        int mode = electricData(stack).getByte("mode");
        return mode >= 0 && mode <= 2 ? mode : 0;
    }
    public static void setChargeMode(ItemStack stack, int mode) {
        var tag = electricData(stack);
        if (mode <= 0 || mode > 2) tag.remove("mode"); else tag.putByte("mode", (byte)mode);
        setElectricData(stack, tag);
    }
    public static net.minecraft.nbt.CompoundTag electricData(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().copy() : new net.minecraft.nbt.CompoundTag();
    }
    public static void setElectricData(ItemStack stack, net.minecraft.nbt.CompoundTag tag) {
        stack.setTag(tag.isEmpty() ? null : tag);
    }

    public static long blockEntityEnergy(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) {
            return 0L;
        }
        return Math.max(0L, stack.getTag().getLong("energy"));
    }

    public static void setBlockEntityEnergy(ItemStack stack, long amount) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        var tag = stack.getOrCreateTag();
        if (amount <= 0L) {
            tag.remove("energy");
        } else {
            tag.putLong("energy", amount);
        }
    }


    private IC2Stacks() {
    }
}
