package com.shipovskijkorp.ic2modernadapter.menu;

import com.shipovskijkorp.ic2modernadapter.machine.AbstractBlastFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.MachineSpec;
import com.shipovskijkorp.ic2modernadapter.upgrade.MachineUpgrades;
import java.util.List;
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

public final class BlastFurnaceMenu extends AbstractContainerMenu {
    public static final int HEAT = 0, AIR = 1, PROGRESS = 2, DURATION = 3, DATA_COUNT = 4;
    private static final int FURNACE_SLOTS = AbstractBlastFurnaceBlockEntity.SLOT_COUNT;
    public static final int INVENTORY_X = 8, INVENTORY_Y = 84;
    public static final int ARROW_X = 80, ARROW_Y = 35, ARROW_W = 22, ARROW_H = 15;

    public record Position(int x, int y, boolean input) {}
    public static final List<Position> POSITIONS = List.of(
            new Position(56, 25, true),
            new Position(8, 53, true),
            new Position(26, 53, false),
            new Position(112, 25, false),
            new Position(112, 43, false),
            new Position(152, 8, true),
            new Position(152, 26, true));

    private final Container furnace;
    private final ContainerData data;

    public BlastFurnaceMenu(MenuType<?> type, int id, Inventory inventory) {
        this(type, id, inventory, new SimpleContainer(FURNACE_SLOTS), new SimpleContainerData(DATA_COUNT));
    }

    public BlastFurnaceMenu(MenuType<?> type, int id, Inventory inventory, Container furnace, ContainerData data) {
        super(type, id);
        checkContainerSize(furnace, FURNACE_SLOTS);
        checkContainerDataCount(data, DATA_COUNT);
        this.furnace = furnace;
        this.data = data;
        furnace.startOpen(inventory.player);
        for (int i = 0; i < POSITIONS.size(); i++) {
            int index = i;
            Position pos = POSITIONS.get(i);
            addSlot(new Slot(furnace, index, pos.x(), pos.y()) {
                @Override public boolean mayPlace(ItemStack stack) {
                    if (!pos.input() || stack.isEmpty()) return false;
                    if (index >= AbstractBlastFurnaceBlockEntity.UPGRADE_0
                            && !MachineUpgrades.accepts(AbstractBlastFurnaceBlockEntity.PATH, stack)) return false;
                    if (index == AbstractBlastFurnaceBlockEntity.AIR_INPUT
                            && !AbstractBlastFurnaceBlockEntity.acceptsAirContainer(stack)) return false;
                    return furnace.canPlaceItem(index, stack);
                }
            });
        }
        PlayerInventoryLayout.visit(INVENTORY_X, INVENTORY_Y,
                (slot, x, y) -> addSlot(new Slot(inventory, slot, x, y)));
        addDataSlots(new WideContainerData(data));
    }

    @Override public boolean stillValid(Player player) { return furnace.stillValid(player); }

    @Override public void removed(Player player) {
        super.removed(player);
        furnace.stopOpen(player);
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = getSlot(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        return MenuTransfer.execute(player, slot, MenuTransfer.Completion.CHECK_THEN_UPDATE, source -> {
            if (index < FURNACE_SLOTS) return moveItemStackTo(source, FURNACE_SLOTS, slots.size(), true);
            int ore = AbstractBlastFurnaceBlockEntity.INPUT;
            int air = AbstractBlastFurnaceBlockEntity.AIR_INPUT;
            int upgrade = AbstractBlastFurnaceBlockEntity.UPGRADE_0;
            return TransferRoutes.firstMatch(source, this::moveItemStackTo,
                    TransferRoutes.into(s -> getSlot(upgrade).mayPlace(s), upgrade, FURNACE_SLOTS),
                    TransferRoutes.into(s -> getSlot(air).mayPlace(s), air, air + 1),
                    TransferRoutes.into(s -> getSlot(ore).mayPlace(s), ore, ore + 1));
        });
    }

    public int heat() { return data.get(HEAT); }
    public int air() { return data.get(AIR); }
    public int progress() { return data.get(PROGRESS); }
    public int duration() {
        int duration = data.get(DURATION);
        return duration > 0 ? duration : MachineSpec.BLAST_FURNACE.operationTicks();
    }
}
