package com.shipovskijkorp.ic2modernadapter.menu;

import com.shipovskijkorp.ic2modernadapter.machine.AbstractElectricMachineBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.AbstractFluidBottlerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.MachineSpec;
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

import static com.shipovskijkorp.ic2modernadapter.machine.AbstractFluidBottlerBlockEntity.*;

public final class BottlerMenu extends AbstractContainerMenu {
    private static final int COUNT = BOTTLER_SLOT_COUNT, DATA_SIZE = AbstractElectricMachineBlockEntity.DATA_COUNT + 2;
    private final Container container;
    private final ContainerData data;
    public BottlerMenu(MenuType<?> type, int id, Inventory inventory) {
        this(type,id,inventory,new SimpleContainer(COUNT) {
            @Override public boolean canPlaceItem(int slot, ItemStack stack) {
                if (stack.isEmpty()) return false;
                if (slot >= SLOT_UPGRADE_0 && slot < SLOT_UPGRADE_0+UPGRADE_SLOTS)
                    return com.shipovskijkorp.ic2modernadapter.machine.AbstractContainerProcessingMachine.acceptsUpgrade(stack,true);
                if (slot == SLOT_DISCHARGE) return com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageItemHooks.canDischarge(stack, Integer.MAX_VALUE);
                if (slot == SLOT_DRAIN) return com.shipovskijkorp.ic2modernadapter.machine.BottlerItemAccess.drain(stack,null,new net.minecraft.nbt.CompoundTag()) != null;
                if (slot == SLOT_FILL) return com.shipovskijkorp.ic2modernadapter.machine.BottlerItemAccess.canFill(stack);
                return false;
            }
        },clientData());
    }
    public BottlerMenu(MenuType<?> type, int id, Inventory inventory, Container container, ContainerData data) {
        super(type,id);
        checkContainerSize(container,COUNT); checkContainerDataCount(data,DATA_SIZE);
        this.container = container; this.data = data;
        container.startOpen(inventory.player);
        // Menu slot order matches inventory indices, so quick-move destinations are exact.
        machineSlot(SLOT_DRAIN,44,35); machineSlot(SLOT_OUTPUT,117,53); machineSlot(SLOT_DISCHARGE,8,53);
        for (int i=0;i<UPGRADE_SLOTS;i++) machineSlot(SLOT_UPGRADE_0+i,152,26+i*18);
        machineSlot(SLOT_FILL,44,72);
        for (int row=0;row<3;row++) for (int col=0;col<9;col++)
            addSlot(new Slot(inventory,9+row*9+col,8+col*18,102+row*18));
        for (int col=0;col<9;col++) addSlot(new Slot(inventory,col,8+col*18,160));
        addDataSlots(new WideContainerData(data));
    }
    private void machineSlot(int index,int x,int y) {
        addSlot(new Slot(container,index,x,y) {
            @Override public boolean mayPlace(ItemStack stack) { return index != SLOT_OUTPUT && container.canPlaceItem(index,stack); }
        });
    }
    private static ContainerData clientData() {
        var data = new SimpleContainerData(DATA_SIZE);
        data.set(DATA_CAPACITY,400); data.set(DATA_MAX_PROGRESS,MachineSpec.FLUID_BOTTLER.operationTicks());
        data.set(DATA_MACHINE,MachineSpec.FLUID_BOTTLER.ordinal()); return data;
    }
    @Override public boolean stillValid(Player player) { return container.stillValid(player); }
    @Override public void removed(Player player) { super.removed(player); container.stopOpen(player); }
    @Override public ItemStack quickMoveStack(Player player,int index) {
        if (index < 0 || index >= slots.size() || !slots.get(index).hasItem()) return ItemStack.EMPTY;
        Slot slot = slots.get(index); ItemStack stack = slot.getItem(), original = stack.copy();
        boolean moved = false;
        if (index < COUNT) moved = moveItemStackTo(stack,COUNT,slots.size(),true);
        else {
            if (container.canPlaceItem(SLOT_UPGRADE_0,stack)) moved = moveItemStackTo(stack,SLOT_UPGRADE_0,SLOT_UPGRADE_0+UPGRADE_SLOTS,false);
            if (!moved && container.canPlaceItem(SLOT_DRAIN,stack)) moved = moveItemStackTo(stack,SLOT_DRAIN,SLOT_DRAIN+1,false);
            if (!moved && container.canPlaceItem(SLOT_FILL,stack)) moved = moveItemStackTo(stack,SLOT_FILL,SLOT_FILL+1,false);
            if (!moved && container.canPlaceItem(SLOT_DISCHARGE,stack)) moved = moveItemStackTo(stack,SLOT_DISCHARGE,SLOT_DISCHARGE+1,false);
        }
        if (!moved || original.getCount()==stack.getCount()) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player,stack); return original;
    }
    public int energy() { return data.get(DATA_ENERGY); }
    public int capacity() { return data.get(DATA_CAPACITY); }
    public int progress() { return data.get(DATA_PROGRESS); }
    public int maxProgress() { return Math.max(1,data.get(DATA_MAX_PROGRESS)); }
    public int amount() { return Math.max(0,Math.min(CAPACITY_MB,data.get(DATA_COUNT))); }
    public Fluid fluid() { Fluid f = BuiltInRegistries.FLUID.byId(data.get(DATA_COUNT+1)); return f == null ? Fluids.EMPTY : f; }
}
