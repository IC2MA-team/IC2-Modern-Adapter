package com.shipovskijkorp.ic2modernadapter.menu;

import com.shipovskijkorp.ic2modernadapter.energy.storage.AbstractEuStorageBlockEntity;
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

/** Shared menu for BatBox/CESU/MFE/MFSU. */
public final class EuStorageMenu extends AbstractContainerMenu {
    public static final int BUTTON_CYCLE_REDSTONE = 0;

    private final Container container;
    private final ContainerData data;

    public EuStorageMenu(MenuType<?> type, int containerId, Inventory playerInventory) {
        this(type, containerId, playerInventory,
                new SimpleContainer(AbstractEuStorageBlockEntity.SLOT_COUNT),
                new SimpleContainerData(AbstractEuStorageBlockEntity.DATA_COUNT));
    }

    public EuStorageMenu(
            MenuType<?> type,
            int containerId,
            Inventory playerInventory,
            Container container,
            ContainerData data) {
        super(type, containerId);
        checkContainerSize(container, AbstractEuStorageBlockEntity.SLOT_COUNT);
        checkContainerDataCount(data, AbstractEuStorageBlockEntity.DATA_COUNT);
        this.container = container;
        this.data = data;
        container.startOpen(playerInventory.player);

        // ContainerElectricBlock: charge at 56/17, discharge at 56/53.
        addSlot(new Slot(container, AbstractEuStorageBlockEntity.SLOT_CHARGE, 56, 17) {
            @Override public int getMaxStackSize() { return 1; }
            @Override
            public boolean mayPlace(ItemStack stack) {
                return container.canPlaceItem(AbstractEuStorageBlockEntity.SLOT_CHARGE, stack);
            }
        });
        addSlot(new Slot(container, AbstractEuStorageBlockEntity.SLOT_DISCHARGE, 56, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return container.canPlaceItem(AbstractEuStorageBlockEntity.SLOT_DISCHARGE, stack);
            }
        });

        // Original ContainerFullInv layout for a 196-pixel-tall GUI.
        PlayerInventoryLayout.visit(8, 114,
                (slot, x, y) -> addSlot(new Slot(playerInventory, slot, x, y)));

        addDataSlots(new WideContainerData(data));
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != BUTTON_CYCLE_REDSTONE) {
            return false;
        }
        if (container instanceof AbstractEuStorageBlockEntity storage) {
            storage.cycleRedstoneMode(player);
            return true;
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        return MenuTransfer.execute(player, slot, MenuTransfer.Completion.UPDATE_THEN_CHECK, source -> {
            if (index < AbstractEuStorageBlockEntity.SLOT_COUNT) return moveItemStackTo(source, AbstractEuStorageBlockEntity.SLOT_COUNT, slots.size(), true);
            return TransferRoutes.firstMatch(source, this::moveItemStackTo,
                    TransferRoutes.into(s -> container.canPlaceItem(AbstractEuStorageBlockEntity.SLOT_CHARGE, s),
                            AbstractEuStorageBlockEntity.SLOT_CHARGE, AbstractEuStorageBlockEntity.SLOT_CHARGE + 1),
                    TransferRoutes.into(s -> container.canPlaceItem(AbstractEuStorageBlockEntity.SLOT_DISCHARGE, s),
                            AbstractEuStorageBlockEntity.SLOT_DISCHARGE, AbstractEuStorageBlockEntity.SLOT_DISCHARGE + 1));
        });
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }

    public int getEuStored() {
        return data.get(AbstractEuStorageBlockEntity.DATA_ENERGY);
    }

    public int getEuCapacity() {
        return data.get(AbstractEuStorageBlockEntity.DATA_CAPACITY);
    }

    public int getOutputEuPerTick() {
        return data.get(AbstractEuStorageBlockEntity.DATA_OUTPUT);
    }

    public boolean isChargepad() { return data.get(AbstractEuStorageBlockEntity.DATA_CHARGEPAD) != 0; }

    public int getRedstoneMode() {
        return data.get(AbstractEuStorageBlockEntity.DATA_REDSTONE_MODE);
    }

    public int getTier() {
        return data.get(AbstractEuStorageBlockEntity.DATA_TIER);
    }

    public int containerId() {
        return containerId;
    }
}
