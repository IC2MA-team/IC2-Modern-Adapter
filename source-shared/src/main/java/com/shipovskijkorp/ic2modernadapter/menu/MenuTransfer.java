package com.shipovskijkorp.ic2modernadapter.menu;

import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Shift-click lifecycle. Menus retain source authorization, destination policy and special slots. */
public final class MenuTransfer {
    public enum Completion {
        // Existing menus differ in when a no-count-change transfer updates the source.
        UPDATE_THEN_CHECK,
        CHECK_THEN_UPDATE,
        // Read-only scanner results are excluded by the menu; its player moves have no take callback.
        UPDATE_ONLY
    }

    public static ItemStack execute(Player player, Slot slot, Completion completion, Predicate<ItemStack> route) {
        ItemStack source = slot.getItem();
        ItemStack original = source.copy();
        if (!route.test(source)) return ItemStack.EMPTY;
        if (completion == Completion.CHECK_THEN_UPDATE && source.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        if (source.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        if (completion == Completion.UPDATE_ONLY) return original;
        if (completion == Completion.UPDATE_THEN_CHECK && source.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, source);
        return original;
    }

    private MenuTransfer() {}
}
