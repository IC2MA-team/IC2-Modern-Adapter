package com.shipovskijkorp.ic2modernadapter.menu;

import com.shipovskijkorp.ic2modernadapter.content.ContentIdentity;
import com.shipovskijkorp.ic2modernadapter.content.block.IronFenceBlock;
import com.shipovskijkorp.ic2modernadapter.magnetizer.AbstractMagnetizerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.magnetizer.MagnetizerRules;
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

/** Original Magnetizer layout. The boot slot belongs to the player, not the block entity. */
public final class MagnetizerMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOTS = AbstractMagnetizerBlockEntity.SLOT_COUNT;
    private static final int BOOTS_SLOT = MACHINE_SLOTS;
    private static final int PLAYER_START = BOOTS_SLOT + 1;
    private final Container machine;
    private final ContainerData data;
    private final Player player;

    public MagnetizerMenu(MenuType<?> type, int id, Inventory inv) {
        this(type, id, inv, new SimpleContainer(MACHINE_SLOTS), new SimpleContainerData(AbstractMagnetizerBlockEntity.DATA_COUNT));
    }
    public MagnetizerMenu(MenuType<?> type, int id, Inventory inv, Container machine, ContainerData data) {
        super(type, id);
        checkContainerSize(machine, MACHINE_SLOTS);
        checkContainerDataCount(data, AbstractMagnetizerBlockEntity.DATA_COUNT);
        this.machine = machine;
        this.data = data;
        this.player = inv.player;
        machine.startOpen(player);
        addSlot(machineSlot(AbstractMagnetizerBlockEntity.DISCHARGE, 8, 44));
        for (int i = 0; i < 4; i++) addSlot(machineSlot(AbstractMagnetizerBlockEntity.UPGRADE_START + i, 152, 8 + 18 * i));
        addSlot(new MagnetizerBootSlot(inv, 45, 26));
        PlayerInventoryLayout.visit(8, 84,
                (slot, sx, sy) -> addSlot(new Slot(inv, slot, sx, sy)));
        addDataSlots(new WideContainerData(data));
    }
    private Slot machineSlot(int index, int x, int y) {
        return new Slot(machine, index, x, y) {
            @Override public boolean mayPlace(ItemStack stack) {
                // Client container is a mirror, so derive the permitted voltage from its synced slots.
                int tier = 1;
                for (int i = AbstractMagnetizerBlockEntity.UPGRADE_START; i < MACHINE_SLOTS; i++) {
                    ItemStack upgrade = machine.getItem(i);
                    if ("transformer_upgrade".equals(ContentIdentity.itemPath(upgrade))) tier += Math.min(64, upgrade.getCount());
                }
                return AbstractMagnetizerBlockEntity.accepts(index, stack, tier);
            }
        };
    }
    public double energy() { return data.get(0) + data.get(1) / (double) MagnetizerRules.UNITS_PER_EU; }
    public int capacity() { return Math.max(MagnetizerRules.BASE_CAPACITY, data.get(2)); }
    public boolean hasMetalBoots() { return IronFenceBlock.metalBoots(player); }
    @Override public boolean stillValid(Player player) { return machine.stillValid(player); }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        return MenuTransfer.execute(player, slot, MenuTransfer.Completion.CHECK_THEN_UPDATE, source -> {
            boolean moved = false;
            if (index < PLAYER_START) {
                moved = moveItemStackTo(source, PLAYER_START, slots.size(), true);
            } else {
                if (slots.get(AbstractMagnetizerBlockEntity.DISCHARGE).mayPlace(source))
                    moved = moveItemStackTo(source, AbstractMagnetizerBlockEntity.DISCHARGE, AbstractMagnetizerBlockEntity.DISCHARGE + 1, false);
                else if (MagnetizerRules.acceptsUpgrade(ContentIdentity.itemPath(source)))
                    moved = moveItemStackTo(source, AbstractMagnetizerBlockEntity.UPGRADE_START, MACHINE_SLOTS, false);
                else if (!slots.get(BOOTS_SLOT).hasItem() && slots.get(BOOTS_SLOT).mayPlace(source))
                    moved = moveItemStackTo(source, BOOTS_SLOT, BOOTS_SLOT + 1, false);
                if (!moved) moved = TransferRoutes.otherPlayerSection(source, this::moveItemStackTo, index, PLAYER_START, slots.size());
            }
            return moved;
        });
    }
    @Override public void removed(Player player) { super.removed(player); machine.stopOpen(player); }
}
