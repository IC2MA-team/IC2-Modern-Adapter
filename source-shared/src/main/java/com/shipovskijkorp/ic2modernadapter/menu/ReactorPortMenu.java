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
        for (int y=0;y<3;y++) for (int x=0;x<9;x++) addSlot(new Slot(inventory,9+y*9+x,8+18*x,84+18*y));
        for (int x=0;x<9;x++) addSlot(new Slot(inventory,x,8+18*x,142));
        upgrades.startOpen(inventory.player);
    }
    @Override public boolean stillValid(Player player) { return upgrades.stillValid(player); }
    @Override public void removed(Player player) { super.removed(player); upgrades.stopOpen(player); }
    @Override public ItemStack quickMoveStack(Player player,int index) {
        if (index<0 || index>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(index); if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(), copy=stack.copy();
        if (!(index==0 ? moveItemStackTo(stack,1,slots.size(),true) : moveItemStackTo(stack,0,1,false))) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        if (stack.getCount()==copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player,stack); return copy;
    }
}
