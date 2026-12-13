package com.shipovskijkorp.ic2modernadapter.menu;

import com.shipovskijkorp.ic2modernadapter.furnace.AbstractIronFurnaceBlockEntity;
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

/** IC2 Iron Furnace menu using the original IC2 slot layout. */
public final class IronFurnaceMenu extends AbstractContainerMenu {
    public static final int SLOT_COUNT = AbstractIronFurnaceBlockEntity.SLOT_COUNT;
    public static final int DATA_COUNT = AbstractIronFurnaceBlockEntity.DATA_COUNT;

    private final Container container;
    private final ContainerData data;

    public IronFurnaceMenu(MenuType<?> type, int containerId, Inventory playerInventory) {
        this(type, containerId, playerInventory, new SimpleContainer(SLOT_COUNT), defaultClientData());
    }

    public IronFurnaceMenu(
            MenuType<?> type,
            int containerId,
            Inventory playerInventory,
            Container container,
            ContainerData data) {
        super(type, containerId);
        checkContainerSize(container, SLOT_COUNT);
        checkContainerDataCount(data, DATA_COUNT);
        this.container = container;
        this.data = data;
        container.startOpen(playerInventory.player);

        addSlot(new Slot(container, AbstractIronFurnaceBlockEntity.SLOT_INPUT, 56, 17) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return container.canPlaceItem(AbstractIronFurnaceBlockEntity.SLOT_INPUT, stack);
            }
        });
        addSlot(new Slot(container, AbstractIronFurnaceBlockEntity.SLOT_FUEL, 56, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return container.canPlaceItem(AbstractIronFurnaceBlockEntity.SLOT_FUEL, stack);
            }
        });
        addSlot(new Slot(container, AbstractIronFurnaceBlockEntity.SLOT_OUTPUT, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        PlayerInventoryLayout.visit(8, 84,
                (slot, x, y) -> addSlot(new Slot(playerInventory, slot, x, y)));
        addDataSlots(new WideContainerData(data));
    }

    private static ContainerData defaultClientData() {
        SimpleContainerData data = new SimpleContainerData(DATA_COUNT);
        data.set(AbstractIronFurnaceBlockEntity.DATA_MAX_PROGRESS, 160);
        return data;
    }


    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0 && container instanceof AbstractIronFurnaceBlockEntity furnace) {
            furnace.collectExperience(player);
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
                    TransferRoutes.into(s -> container.canPlaceItem(AbstractIronFurnaceBlockEntity.SLOT_INPUT, s),
                            AbstractIronFurnaceBlockEntity.SLOT_INPUT, AbstractIronFurnaceBlockEntity.SLOT_INPUT + 1),
                    TransferRoutes.into(s -> container.canPlaceItem(AbstractIronFurnaceBlockEntity.SLOT_FUEL, s),
                            AbstractIronFurnaceBlockEntity.SLOT_FUEL, AbstractIronFurnaceBlockEntity.SLOT_FUEL + 1));
        });
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }

    public int getFuel() {
        return data.get(AbstractIronFurnaceBlockEntity.DATA_FUEL);
    }

    public int getTotalFuel() {
        return Math.max(1, data.get(AbstractIronFurnaceBlockEntity.DATA_TOTAL_FUEL));
    }

    public int getProgress() {
        return data.get(AbstractIronFurnaceBlockEntity.DATA_PROGRESS);
    }

    public int getMaxProgress() {
        return Math.max(1, data.get(AbstractIronFurnaceBlockEntity.DATA_MAX_PROGRESS));
    }
}
