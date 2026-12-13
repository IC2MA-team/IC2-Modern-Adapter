package com.shipovskijkorp.ic2modernadapter.furnace;

import net.minecraft.world.item.ItemStack;

final class FurnaceInventoryUtil {
    static boolean canStacksMerge(ItemStack left, ItemStack right) {
        if (left.isEmpty() || right.isEmpty() || left.getItem() != right.getItem()) {
            return false;
        }
        return com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport.same(left, right);
    }

    static boolean canOutput(ItemStack current, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (current.isEmpty()) {
            return stack.getCount() <= stack.getMaxStackSize();
        }
        return canStacksMerge(current, stack) && current.getCount() + stack.getCount() <= current.getMaxStackSize();
    }

    static void insertOutput(net.minecraft.core.NonNullList<ItemStack> items, int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemStack current = items.get(slot);
        if (current.isEmpty()) {
            items.set(slot, stack.copy());
        } else if (canStacksMerge(current, stack)) {
            current.grow(stack.getCount());
        }
    }

    private FurnaceInventoryUtil() {
    }
}
