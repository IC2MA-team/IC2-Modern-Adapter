package com.shipovskijkorp.ic2modernadapter.platform.storage;
import net.minecraft.world.item.ItemStack;

/** Sided inventory access using exact stack identity (including NBT/components).
 * No stable slot numbers are assumed: Fabric also supports unslotted storage.
 * Insertion returns a remainder; extraction returns a matching stack. */
public interface ItemStorage {
    /** Snapshots of resource identities visible through this sided storage. */
    default java.util.List<ItemStack> resources() { return java.util.List.of(); }
    ItemStack insert(ItemStack stack, boolean simulate);
    ItemStack extract(ItemStack resource, int maxCount, boolean simulate);
}
