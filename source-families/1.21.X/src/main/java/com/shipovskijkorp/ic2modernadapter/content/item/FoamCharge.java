package com.shipovskijkorp.ic2modernadapter.content.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;

/** Version-specific persistence of the sprayer's internal mB amount. */
public final class FoamCharge {
    private static final String KEY = "ic2ma_foam_mb";
    public static int get(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? 0 : clamp(stack, data.copyTag().getInt(KEY));
    }
    public static void set(ItemStack stack, int amount) {
        amount = clamp(stack, amount);
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = data == null ? new CompoundTag() : data.copyTag();
        if (amount == 0) tag.remove(KEY); else tag.putInt(KEY, amount);
        if (tag.isEmpty()) stack.remove(DataComponents.CUSTOM_DATA);
        else CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }
    private static int clamp(ItemStack stack, int amount) { return FoamRules.clamp(amount, capacity(stack)); }
    public static int capacity(ItemStack stack) { return stack.getItem() instanceof com.shipovskijkorp.ic2modernadapter.content.item.armor.FoamPackItem ? FoamRules.PACK_CAPACITY : FoamRules.SPRAYER_CAPACITY; }
    public static boolean isTank(ItemStack stack) { return stack != null && !stack.isEmpty() && (stack.getItem() instanceof FoamSprayerItem || stack.getItem() instanceof com.shipovskijkorp.ic2modernadapter.content.item.armor.FoamPackItem); }
    private FoamCharge() {}
}
