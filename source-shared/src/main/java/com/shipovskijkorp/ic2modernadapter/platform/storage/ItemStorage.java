package com.shipovskijkorp.ic2modernadapter.platform.storage;
import net.minecraft.world.item.ItemStack;

/** Sided inventory access using exact stack identity (including NBT/components).
 * No stable slot numbers are assumed: Fabric also supports unslotted storage.
 * Insertion returns a remainder; extraction returns a matching stack. */
public interface ItemStorage {
    ItemStack insert(ItemStack stack, boolean simulate);
    ItemStack extract(ItemStack resource, int maxCount, boolean simulate);
}
