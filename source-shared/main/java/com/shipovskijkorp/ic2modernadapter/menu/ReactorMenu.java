package com.shipovskijkorp.ic2modernadapter.menu;

import com.shipovskijkorp.ic2modernadapter.machine.CannerFluidContainers;
import com.shipovskijkorp.ic2modernadapter.machine.Ic2FluidKind;
import com.shipovskijkorp.ic2modernadapter.reactor.ReactorBlockEntityBase;
import com.shipovskijkorp.ic2modernadapter.reactor.ReactorStacks;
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

/** Fixed network slot IDs, with a dynamically enabled chamber grid. */
public final class ReactorMenu extends AbstractContainerMenu {
    private static final int SIZE = ReactorBlockEntityBase.SIZE;
    private final Container container;
    private final ContainerData data;
    public ReactorMenu(MenuType<?> type, int id, Inventory inv) {
        this(type,id,inv,new SimpleContainer(SIZE),new SimpleContainerData(ReactorBlockEntityBase.DATA_COUNT));
    }
    public ReactorMenu(MenuType<?> type, int id, Inventory inv, Container container, ContainerData data) {
        super(type,id); checkContainerSize(container,SIZE); checkContainerDataCount(data,ReactorBlockEntityBase.DATA_COUNT);
        this.container=container; this.data=data;
        for (int i=0;i<54;i++) addReactorSlot(i,26+18*(i%9),25+18*(i/9));
        addReactorSlot(54,8,25); addReactorSlot(55,188,25); addReactorSlot(56,8,115); addReactorSlot(57,188,115);
        for (int y=0;y<3;y++) for (int x=0;x<9;x++) addSlot(new Slot(inv,9+y*9+x,26+18*x,161+18*y));
        for (int x=0;x<9;x++) addSlot(new Slot(inv,x,26+18*x,219));
        addDataSlots(new WideContainerData(data));
        container.startOpen(inv.player);
    }
    private void addReactorSlot(int i,int x,int y) {
        addSlot(new Slot(container,i,x,y) {
            @Override public boolean isActive() { return i < 54 ? i%9 < columns() : fluidMode(); }
            @Override public int getMaxStackSize() { return ReactorBlockEntityBase.slotLimit(i); }
            @Override public boolean mayPlace(ItemStack stack) {
                if (!isActive() || stack.isEmpty()) return false;
                if (container instanceof ReactorBlockEntityBase) return container.canPlaceItem(i,stack);
                if (i<54) return ReactorStacks.valid(stack,fluidMode());
                if (i==54) { var drain=CannerFluidContainers.drain(stack); return drain!=null && ReactorBlockEntityBase.coldFluid(drain.fluid()); }
                return i==55 && ReactorBlockEntityBase.canFillHotContainer(stack);
            }
            @Override public boolean mayPickup(Player player) { return isActive(); }
        });
    }
    public int columns() { return Math.max(3,Math.min(9,data.get(0))); }
    public int heat() { return data.get(1); }
    public int maxHeat() { return Math.max(10000,data.get(2)); }
    public int output() { return data.get(3); }
    public boolean fluidMode() { return data.get(4)!=0; }
    public int coldAmount() { return data.get(5); }
    public int hotAmount() { return data.get(6); }
    public int emittedHu() { return data.get(7); }
    public Ic2FluidKind coldKind() { return Ic2FluidKind.byId(data.get(8)); }
    public Ic2FluidKind hotKind() { return Ic2FluidKind.byId(data.get(9)); }
    @Override public boolean stillValid(Player player) { return container.stillValid(player); }
    @Override public void removed(Player player) { super.removed(player); container.stopOpen(player); }
    @Override public ItemStack quickMoveStack(Player player,int index) {
        if (index<0 || index>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(index); if (!slot.hasItem() || !slot.isActive() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(), copy=stack.copy();
        if (index<SIZE) { if (!moveItemStackTo(stack,SIZE,slots.size(),true)) return ItemStack.EMPTY; }
        else if (!moveItemStackTo(stack,0,SIZE,false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        if (stack.getCount()==copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player,stack); return copy;
    }
}
