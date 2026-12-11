package com.shipovskijkorp.ic2modernadapter.storage;

import com.shipovskijkorp.ic2modernadapter.menu.WideContainerData;
import com.shipovskijkorp.ic2modernadapter.reactor.ReactorPartBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public final class StorageMenu extends AbstractContainerMenu {
    private final StorageSpec spec;
    private final Container storage;
    private final ContainerData data;
    public StorageMenu(MenuType<?> type, int id, Inventory inventory, StorageSpec spec) {
        this(type,id,inventory,spec,new SimpleContainer(spec.slots),new SimpleContainerData(2));
    }
    public StorageMenu(MenuType<?> type, int id, Inventory inventory, StorageSpec spec, Container storage, ContainerData data) {
        super(type,id); this.spec=spec; this.storage=storage; this.data=data;
        checkContainerSize(storage,spec.slots);
        if (spec.box()) {
            for (int i=0; i<spec.slots; i++) addSlot(new Slot(storage,i,8+18*(i%spec.columns()),17+18*(i/spec.columns())));
        } else if (spec == StorageSpec.TANK) {
            for (int i=0; i<4; i++) addSlot(new Slot(storage,i,152,8+18*i) {
                @Override public boolean mayPlace(ItemStack stack) { return ReactorPartBlockEntity.upgradeSpec(stack) != null; }
            });
        }
        int x0=(spec.width()-176)/2+8, y0=spec.playerY();
        for (int y=0;y<3;y++) for (int x=0;x<9;x++) addSlot(new Slot(inventory,9+y*9+x,x0+18*x,y0+18*y));
        for (int x=0;x<9;x++) addSlot(new Slot(inventory,x,x0+18*x,y0+58));
        if (!spec.box()) addDataSlots(new WideContainerData(data));
        storage.startOpen(inventory.player);
    }
    public StorageSpec spec() { return spec; }
    public int amount() { return Math.max(0, Math.min(spec.capacity,data.get(1))); }
    public Fluid fluid() { Fluid f=BuiltInRegistries.FLUID.byId(data.get(0)); return f == null ? Fluids.EMPTY : f; }
    @Override public boolean stillValid(Player player) { return storage.stillValid(player); }
    @Override public void removed(Player player) { super.removed(player); storage.stopOpen(player); }
    @Override public ItemStack quickMoveStack(Player player,int index) {
        if (index<0 || index>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(index); if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(), copy=stack.copy(); int n=spec.slots;
        boolean moved;
        if (index<n) moved=moveItemStackTo(stack,n,slots.size(),true);
        else {
            moved=n>0 && moveItemStackTo(stack,0,n,false);
            if (!moved && index<n+27) moved=moveItemStackTo(stack,n+27,n+36,false);
            else if (!moved) moved=moveItemStackTo(stack,n,n+27,false);
        }
        if (!moved || stack.getCount()==copy.getCount()) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player,stack); return copy;
    }
}
