package com.shipovskijkorp.ic2modernadapter.explosive;

import com.shipovskijkorp.ic2modernadapter.menu.TransferRoutes;
import com.shipovskijkorp.ic2modernadapter.menu.MenuTransfer;
import com.shipovskijkorp.ic2modernadapter.menu.PlayerInventoryLayout;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The eight outside cells mirror one original inventory slot, not eight separate stacks. */
public final class NukeMenu extends AbstractContainerMenu {
    public static final int[][] OUTSIDE={{52,8},{106,8},{26,35},{133,35},{26,89},{133,89},{52,116},{106,116}};
    private static final int MACHINE_SLOTS=9;
    private final Container contents;
    public NukeMenu(int id,Inventory player) { this(id,player,new SimpleContainer(2)); }
    public NukeMenu(int id,Inventory player,Container contents) {
        super(ExplosivePlatform.menuType(),id);this.contents=contents;
        checkContainerSize(contents,2);
        addSlot(chargeSlot(contents,NukeBlockEntityBase.CORE,79,62));
        for(int[] at:OUTSIDE) addSlot(chargeSlot(contents,NukeBlockEntityBase.SHELL,at[0],at[1]));
        PlayerInventoryLayout.visit(8, 137,
                (slot, sx, sy) -> addSlot(new Slot(player, slot, sx, sy)));
    }
    private static Slot chargeSlot(Container c,int id,int x,int y) {
        return new Slot(c,id,x,y) { @Override public boolean mayPlace(ItemStack stack) { return NukeBlockEntityBase.accepts(id,stack); } };
    }
    @Override public boolean stillValid(Player player) { return contents.stillValid(player); }
    // Aliases of the shell slot must never participate in a multi-slot drag or double-click collection.
    @Override public boolean canDragTo(Slot slot) { return slot.container!=contents; }
    @Override public boolean canTakeItemForPickAll(ItemStack stack,Slot slot) { return slot.container!=contents; }
    @Override public ItemStack quickMoveStack(Player player,int index) {
        if(index<0||index>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(index);if(!slot.hasItem())return ItemStack.EMPTY;
        return MenuTransfer.execute(player, slot, MenuTransfer.Completion.CHECK_THEN_UPDATE, source -> {
            boolean moved;
            if(index<MACHINE_SLOTS) moved=moveItemStackTo(source,MACHINE_SLOTS,slots.size(),true);
            else {
                // Exactly one destination per physical slot, even though eight copies are visible.
                if(NukeBlockEntityBase.accepts(NukeBlockEntityBase.CORE,source)) moved=moveItemStackTo(source,0,1,false);
                else if(NukeBlockEntityBase.accepts(NukeBlockEntityBase.SHELL,source)) moved=moveItemStackTo(source,1,2,false);
                else moved=false;
                if (!moved) moved = TransferRoutes.otherPlayerSection(source, this::moveItemStackTo, index, MACHINE_SLOTS, slots.size());
            }
            return moved;
        });
    }
}
