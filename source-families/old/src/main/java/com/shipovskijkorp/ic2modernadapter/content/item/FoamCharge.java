package com.shipovskijkorp.ic2modernadapter.content.item;

import net.minecraft.world.item.ItemStack;

/** Version-specific persistence of the sprayer's internal mB amount. */
public final class FoamCharge {
    private static final String KEY = "ic2ma_foam_mb";
    public static int get(ItemStack stack) {
        return stack.hasTag() ? clamp(stack, stack.getTag().getInt(KEY)) : 0;
    }
    public static void set(ItemStack stack, int amount) {
        amount = clamp(stack, amount);
        if (amount == 0) {
            if (stack.hasTag()) {
                stack.getTag().remove(KEY);
                if (stack.getTag().isEmpty()) stack.setTag(null);
            }
        } else stack.getOrCreateTag().putInt(KEY, amount);
    }
    private static int clamp(ItemStack stack, int amount) { return FoamRules.clamp(amount, capacity(stack)); }
    public static int capacity(ItemStack stack) { return stack.getItem() instanceof com.shipovskijkorp.ic2modernadapter.content.item.armor.FoamPackItem ? FoamRules.PACK_CAPACITY : FoamRules.SPRAYER_CAPACITY; }
    public static boolean isTank(ItemStack stack) { return stack != null && !stack.isEmpty() && (stack.getItem() instanceof FoamSprayerItem || stack.getItem() instanceof com.shipovskijkorp.ic2modernadapter.content.item.armor.FoamPackItem); }
    private FoamCharge() {}
}
