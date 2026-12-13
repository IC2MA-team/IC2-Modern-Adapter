package com.shipovskijkorp.ic2modernadapter.menu;

import com.shipovskijkorp.ic2modernadapter.machine.AbstractElectricMachineBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.AbstractMetalFormerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.MachineSpec;
import com.shipovskijkorp.ic2modernadapter.machine.MetalFormerMode;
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

/** Original IC2 Metal Former menu layout. */
public final class MetalFormerMenu extends AbstractContainerMenu {
    public static final int SLOT_COUNT = AbstractElectricMachineBlockEntity.SLOT_COUNT;
    public static final int DATA_COUNT = AbstractElectricMachineBlockEntity.DATA_COUNT + 1;
    private static final int BUTTON_CYCLE_MODE = 0;

    private final Container container;
    private final ContainerData data;
    private final AbstractMetalFormerBlockEntity blockEntity;

    public MetalFormerMenu(MenuType<?> type, int containerId, Inventory playerInventory) {
        this(type, containerId, playerInventory, new SimpleContainer(SLOT_COUNT), defaultClientData(), null);
    }

    public MetalFormerMenu(
            MenuType<?> type,
            int containerId,
            Inventory playerInventory,
            Container container,
            ContainerData data) {
        this(type, containerId, playerInventory, container, data,
                container instanceof AbstractMetalFormerBlockEntity machine ? machine : null);
    }

    private MetalFormerMenu(
            MenuType<?> type,
            int containerId,
            Inventory playerInventory,
            Container container,
            ContainerData data,
            AbstractMetalFormerBlockEntity blockEntity) {
        super(type, containerId);
        checkContainerSize(container, SLOT_COUNT);
        checkContainerDataCount(data, DATA_COUNT);
        this.container = container;
        this.data = data;
        this.blockEntity = blockEntity;
        container.startOpen(playerInventory.player);

        addSlot(new Slot(container, AbstractElectricMachineBlockEntity.SLOT_INPUT, 17, 17) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return container.canPlaceItem(AbstractElectricMachineBlockEntity.SLOT_INPUT, stack);
            }
        });
        addSlot(new Slot(container, AbstractElectricMachineBlockEntity.SLOT_OUTPUT, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addSlot(new Slot(container, AbstractElectricMachineBlockEntity.SLOT_DISCHARGE, 17, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return container.canPlaceItem(AbstractElectricMachineBlockEntity.SLOT_DISCHARGE, stack);
            }
        });
        for (int slot = 0; slot < AbstractElectricMachineBlockEntity.UPGRADE_SLOTS; slot++) {
            int index = AbstractElectricMachineBlockEntity.SLOT_UPGRADE_0 + slot;
            addSlot(new Slot(container, index, 152, 8 + slot * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return com.shipovskijkorp.ic2modernadapter.upgrade.MachineUpgrades.accepts("metal_former",stack) && container.canPlaceItem(index, stack);
                }
            });
        }

        PlayerInventoryLayout.visit(8, 84,
                (slot, x, y) -> addSlot(new Slot(playerInventory, slot, x, y)));
        addDataSlots(new WideContainerData(data));
    }

    private static ContainerData defaultClientData() {
        SimpleContainerData data = new SimpleContainerData(DATA_COUNT);
        data.set(AbstractElectricMachineBlockEntity.DATA_CAPACITY, com.shipovskijkorp.ic2modernadapter.machine.ProcessingUpgradeRates.calculate(MachineSpec.METAL_FORMER.operationTicks(), (int) MachineSpec.METAL_FORMER.euPerTick(), (int) MachineSpec.METAL_FORMER.capacityEu(), MachineSpec.METAL_FORMER.tier(), 0,0,0).capacity());
        data.set(AbstractElectricMachineBlockEntity.DATA_MAX_PROGRESS, MachineSpec.METAL_FORMER.operationTicks());
        data.set(AbstractElectricMachineBlockEntity.DATA_MACHINE, MachineSpec.METAL_FORMER.ordinal());
        data.set(AbstractElectricMachineBlockEntity.DATA_COUNT, MetalFormerMode.EXTRUDING.id());
        return data;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == BUTTON_CYCLE_MODE && blockEntity != null) {
            blockEntity.cycleMode();
            return true;
        }
        return super.clickMenuButton(player, id);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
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
            if (index < SLOT_COUNT) return moveItemStackTo(source, SLOT_COUNT, slots.size(), true);
            return TransferRoutes.firstMatch(source, this::moveItemStackTo,
                    TransferRoutes.into(s -> slots.get(3).mayPlace(s), 3, 3 + AbstractElectricMachineBlockEntity.UPGRADE_SLOTS),
                    TransferRoutes.into(s -> container.canPlaceItem(AbstractElectricMachineBlockEntity.SLOT_INPUT, s), 0, 1),
                    TransferRoutes.into(s -> container.canPlaceItem(AbstractElectricMachineBlockEntity.SLOT_DISCHARGE, s), 2, 3));
        });
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }

    public int getEuStored() {
        return data.get(AbstractElectricMachineBlockEntity.DATA_ENERGY);
    }

    public int getEuCapacity() {
        return data.get(AbstractElectricMachineBlockEntity.DATA_CAPACITY);
    }

    public int getProgress() {
        return data.get(AbstractElectricMachineBlockEntity.DATA_PROGRESS);
    }

    public int getMaxProgress() {
        return Math.max(1, data.get(AbstractElectricMachineBlockEntity.DATA_MAX_PROGRESS));
    }

    public MetalFormerMode getMode() {
        return MetalFormerMode.byId(data.get(AbstractElectricMachineBlockEntity.DATA_COUNT));
    }
}
