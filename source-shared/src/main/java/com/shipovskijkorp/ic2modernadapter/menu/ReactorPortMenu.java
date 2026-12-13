package com.shipovskijkorp.ic2modernadapter.menu;

import com.shipovskijkorp.ic2modernadapter.reactor.ReactorPartBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class ReactorPortMenu extends AbstractContainerMenu {
    private final Container upgrades;
    public ReactorPortMenu(MenuType<?> type, int id, Inventory inventory) {
        this(type,id,inventory,new SimpleContainer(1));
    }
    public ReactorPortMenu(MenuType<?> type, int id, Inventory inventory, Container upgrades) {
        super(type,id); checkContainerSize(upgrades,1); this.upgrades=upgrades;
        addSlot(new Slot(upgrades,0,80,43) {
            @Override public boolean mayPlace(ItemStack stack) { return ReactorPartBlockEntity.upgradeSpec(stack) != null; }
        });
        PlayerInventoryLayout.visit(8, 84,
                (slot, sx, sy) -> addSlot(new Slot(inventory, slot, sx, sy)));
        upgrades.startOpen(inventory.player);
    }
    @Override public boolean stillValid(Player player) { return upgrades.stillValid(player); }
    @Override public void removed(Player player) { super.removed(player); upgrades.stopOpen(player); }
    @Override public ItemStack quickMoveStack(Player player,int index) {
        if (index<0 || index>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(index); if (!slot.hasItem()) return ItemStack.EMPTY;
        return MenuTransfer.execute(player, slot, MenuTransfer.Completion.UPDATE_THEN_CHECK, source -> {
            return index == 0 ? moveItemStackTo(source, 1, slots.size(), true) : moveItemStackTo(source, 0, 1, false);
        });
    }
}
