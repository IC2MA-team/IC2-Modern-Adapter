package com.shipovskijkorp.ic2modernadapter.registry;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;


/** Native stack factory and per-stack state helpers. */
public final class IC2Stacks {
    public static ItemStack create(String path) {
        return new ItemStack(IC2ContentRegistries.item(path).get());
    }
    public static ItemStack copyItemState(ItemStack source, ItemStack target) {
        target.applyComponents(source.getComponentsPatch());
        return target;
    }
    public static String path(ItemStack stack) {
        return com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.itemPath(stack);
    }

    public static long euStored(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0L;
        }
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return 0L;
        }
        return Math.max(0L, customData.copyTag().getLong("charge"));
    }

    public static void setEuStored(ItemStack stack, long amount) {
        if (stack == null || stack.isEmpty()) return;
        var tag = customDataCopy(stack);
        if (amount <= 0L) tag.remove("charge"); else tag.putDouble("charge", (double) amount);
        writeElectricData(stack, tag);
    }

    private static void writeElectricData(ItemStack stack, net.minecraft.nbt.CompoundTag tag) {
        if (tag.isEmpty()) stack.remove(DataComponents.CUSTOM_DATA);
        else CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }
    public static int chargeMode(ItemStack stack) {
        int mode = customDataCopy(stack).getByte("mode");
        return mode >= 0 && mode <= 2 ? mode : 0;
    }
    public static void setChargeMode(ItemStack stack, int mode) {
        var tag = customDataCopy(stack);
        if (mode <= 0 || mode > 2) tag.remove("mode"); else tag.putByte("mode", (byte)mode);
        writeElectricData(stack, tag);
    }
    public static net.minecraft.nbt.CompoundTag electricData(ItemStack stack) { return customDataCopy(stack); }
    public static void setElectricData(ItemStack stack, net.minecraft.nbt.CompoundTag tag) { writeElectricData(stack, tag); }

    public static long blockEntityEnergy(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0L;
        }
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return 0L;
        }
        return Math.max(0L, customData.copyTag().getLong("energy"));
    }

    public static void setBlockEntityEnergy(ItemStack stack, long amount) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        var tag = customDataCopy(stack);
        if (amount <= 0L) {
            tag.remove("energy");
        } else {
            tag.putLong("energy", amount);
        }
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }

    private static net.minecraft.nbt.CompoundTag customDataCopy(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        return customData == null ? new net.minecraft.nbt.CompoundTag() : customData.copyTag();
    }


    private IC2Stacks() {
    }
}
