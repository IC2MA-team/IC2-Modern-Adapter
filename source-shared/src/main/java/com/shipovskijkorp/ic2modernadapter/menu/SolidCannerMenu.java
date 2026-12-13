package com.shipovskijkorp.ic2modernadapter.menu;

import com.shipovskijkorp.ic2modernadapter.machine.AbstractElectricMachineBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.AbstractSolidCannerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.MachineSpec;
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

/** Original IC2 Solid Canning Machine menu layout. */
public final class SolidCannerMenu extends AbstractContainerMenu {
    public static final int SLOT_COUNT = AbstractSolidCannerBlockEntity.SOLID_CANNER_SLOT_COUNT;
    public static final int DATA_COUNT = AbstractElectricMachineBlockEntity.DATA_COUNT;

    private final Container container;
    private final ContainerData data;

    public SolidCannerMenu(MenuType<?> type, int containerId, Inventory playerInventory) {
        this(type, containerId, playerInventory, new SimpleContainer(SLOT_COUNT), defaultClientData());
    }

    public SolidCannerMenu(MenuType<?> type, int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(type, containerId);
        checkContainerSize(container, SLOT_COUNT);
        checkContainerDataCount(data, DATA_COUNT);
        this.container = container;
        this.data = data;
        container.startOpen(playerInventory.player);

        addSlot(new Slot(container, AbstractElectricMachineBlockEntity.SLOT_INPUT, 37, 36) {
            @Override public boolean mayPlace(ItemStack stack) { return container.canPlaceItem(AbstractElectricMachineBlockEntity.SLOT_INPUT, stack); }
        });
        addSlot(new Slot(container, AbstractSolidCannerBlockEntity.SLOT_CAN_INPUT, 67, 36) {
            @Override public boolean mayPlace(ItemStack stack) { return container.canPlaceItem(AbstractSolidCannerBlockEntity.SLOT_CAN_INPUT, stack); }
        });
        addSlot(new Slot(container, AbstractElectricMachineBlockEntity.SLOT_OUTPUT, 116, 36) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        addSlot(new Slot(container, AbstractElectricMachineBlockEntity.SLOT_DISCHARGE, 8, 62) {
            @Override public boolean mayPlace(ItemStack stack) { return container.canPlaceItem(AbstractElectricMachineBlockEntity.SLOT_DISCHARGE, stack); }
        });
        for (int slot = 0; slot < AbstractElectricMachineBlockEntity.UPGRADE_SLOTS; slot++) {
            int index = AbstractElectricMachineBlockEntity.SLOT_UPGRADE_0 + slot;
            addSlot(new Slot(container, index, 152, 8 + slot * 18) {
                @Override public boolean mayPlace(ItemStack stack) { return com.shipovskijkorp.ic2modernadapter.upgrade.MachineUpgrades.accepts("solid_canner",stack) && container.canPlaceItem(index, stack); }
            });
        }

        PlayerInventoryLayout.visit(8, 84,
                (slot, x, y) -> addSlot(new Slot(playerInventory, slot, x, y)));
        addDataSlots(new WideContainerData(data));
    }

    private static ContainerData defaultClientData() {
        SimpleContainerData data = new SimpleContainerData(DATA_COUNT);
        data.set(AbstractElectricMachineBlockEntity.DATA_CAPACITY, com.shipovskijkorp.ic2modernadapter.machine.ProcessingUpgradeRates.calculate(MachineSpec.SOLID_CANNER.operationTicks(), (int) MachineSpec.SOLID_CANNER.euPerTick(), (int) MachineSpec.SOLID_CANNER.capacityEu(), MachineSpec.SOLID_CANNER.tier(), 0,0,0).capacity());
        data.set(AbstractElectricMachineBlockEntity.DATA_MAX_PROGRESS, MachineSpec.SOLID_CANNER.operationTicks());
        data.set(AbstractElectricMachineBlockEntity.DATA_MACHINE, MachineSpec.SOLID_CANNER.ordinal());
        return data;
    }

    @Override public boolean stillValid(Player player) { return container.stillValid(player); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        return MenuTransfer.execute(player, slot, MenuTransfer.Completion.UPDATE_THEN_CHECK, source -> {
            if (index < SLOT_COUNT) return moveItemStackTo(source, SLOT_COUNT, slots.size(), true);
            return TransferRoutes.firstMatch(source, this::moveItemStackTo,
                    TransferRoutes.into(s -> slots.get(4).mayPlace(s), 4, 4 + AbstractElectricMachineBlockEntity.UPGRADE_SLOTS),
                    TransferRoutes.into(s -> container.canPlaceItem(AbstractSolidCannerBlockEntity.SLOT_CAN_INPUT, s), 1, 2),
                    TransferRoutes.into(s -> container.canPlaceItem(AbstractElectricMachineBlockEntity.SLOT_INPUT, s), 0, 1),
                    TransferRoutes.into(s -> container.canPlaceItem(AbstractElectricMachineBlockEntity.SLOT_DISCHARGE, s), 3, 4));
        });
    }

    @Override public void removed(Player player) { super.removed(player); container.stopOpen(player); }

    public int getEuStored() { return data.get(AbstractElectricMachineBlockEntity.DATA_ENERGY); }
    public int getEuCapacity() { return data.get(AbstractElectricMachineBlockEntity.DATA_CAPACITY); }
    public int getProgress() { return data.get(AbstractElectricMachineBlockEntity.DATA_PROGRESS); }
    public int getMaxProgress() { return Math.max(1, data.get(AbstractElectricMachineBlockEntity.DATA_MAX_PROGRESS)); }
}
