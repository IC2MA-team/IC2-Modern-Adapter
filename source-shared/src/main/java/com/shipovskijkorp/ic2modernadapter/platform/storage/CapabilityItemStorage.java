package com.shipovskijkorp.ic2modernadapter.platform.storage;
import java.util.Objects;
import net.minecraft.world.item.ItemStack;

/** Common algorithm for capability-based sided inventories. Slot semantics remain native. */
public final class CapabilityItemStorage implements ItemStorage {
    public interface Access {
        int slots();
        ItemStack inSlot(int slot);
        ItemStack insert(int slot, ItemStack stack, boolean simulate);
        ItemStack extract(int slot, int amount, boolean simulate);
    }
    private final Access access;
    public CapabilityItemStorage(Access access) { this.access = Objects.requireNonNull(access); }
    @Override public java.util.List<ItemStack> resources() {
        var result = new java.util.ArrayList<ItemStack>();
        for (int slot=0; slot<access.slots(); slot++) {
            var stack=access.inSlot(slot);
            if (!stack.isEmpty()) result.add(stack.copyWithCount(1));
        }
        return result;
    }
    @Override public ItemStack insert(ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack remaining = stack.copy();
        for (int slot = 0; slot < access.slots() && !remaining.isEmpty(); slot++)
            remaining = access.insert(slot, remaining, simulate);
        return remaining;
    }
    @Override public ItemStack extract(ItemStack resource, int maxCount, boolean simulate) {
        if (resource.isEmpty() || maxCount <= 0) return ItemStack.EMPTY;
        int limit = Math.min(maxCount, resource.getMaxStackSize());
        ItemStack result = ItemStack.EMPTY;
        for (int slot = 0; slot < access.slots() && (result.isEmpty() || result.getCount() < limit); slot++) {
            ItemStack present = access.inSlot(slot);
            if (present.isEmpty() || !sameResource(resource, present)) continue;
            int requested = limit - result.getCount();
            ItemStack extracted = access.extract(slot, requested, simulate);
            if (extracted.isEmpty()) continue;
            if (result.isEmpty()) result = extracted.copy();
            else result.grow(extracted.getCount());
        }
        return result;
    }
    private static boolean sameResource(ItemStack a, ItemStack b) {
        // matches includes count, so normalize counts without mutating either argument.
        return ItemStack.matches(a.copyWithCount(1), b.copyWithCount(1));
    }
}
