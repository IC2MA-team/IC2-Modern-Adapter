package com.shipovskijkorp.ic2modernadapter.scanner;

import com.shipovskijkorp.ic2modernadapter.laser.MiningToolsPlatform;
import com.shipovskijkorp.ic2modernadapter.menu.WideContainerData;
import java.util.List;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The ten scan results are display-only copies. Vanilla slot sync carries their full registry identity. */
public final class OreScannerMenu extends AbstractContainerMenu {
    public static final int RESULTS = 10;
    private final ItemStack source;
    private final SimpleContainer display = new SimpleContainer(RESULTS);
    private final SimpleContainerData counts = new SimpleContainerData(RESULTS);

    public OreScannerMenu(int id, Inventory inventory) { this(id, inventory, ItemStack.EMPTY, List.of()); }
    public OreScannerMenu(int id, Inventory inventory, ItemStack source, List<OreScan.Entry> entries) {
        super(MiningToolsPlatform.scannerMenu(), id);
        this.source = source;
        for (int i = 0; i < RESULTS; i++) {
            if (i < entries.size()) {
                display.setItem(i, entries.get(i).display().copyWithCount(1));
                counts.set(i, entries.get(i).count());
            }
            addSlot(new Slot(display, i, -1000, -1000) {
                @Override public boolean mayPlace(ItemStack stack) { return false; }
                @Override public boolean mayPickup(Player player) { return false; }
                @Override public boolean isActive() { return false; }
            });
        }
        addDataSlots(new WideContainerData(counts));
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, 149 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, 207));
    }
    public ItemStack result(int index) { return display.getItem(index); }
    public int resultCount(int index) { return counts.get(index); }
    @Override public boolean stillValid(Player player) {
        return player.isAlive() && (player.level().isClientSide() || !source.isEmpty()
                && (player.getMainHandItem() == source || player.getOffhandItem() == source));
    }
    @Override public boolean canDragTo(Slot slot) { return slot.index >= RESULTS; }
    @Override public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) { return slot.index >= RESULTS; }
    @Override public void clicked(int index, int button, ClickType type, Player player) {
        if (index >= 0 && index < RESULTS) return;
        super.clicked(index, button, type, player);
    }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < RESULTS || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (index < RESULTS + 27) {
            if (!moveItemStackTo(stack, RESULTS + 27, slots.size(), false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, RESULTS, RESULTS + 27, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        return original;
    }
}
