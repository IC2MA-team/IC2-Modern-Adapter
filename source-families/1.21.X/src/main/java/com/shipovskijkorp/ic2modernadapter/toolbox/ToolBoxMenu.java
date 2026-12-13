package com.shipovskijkorp.ic2modernadapter.toolbox;

import com.shipovskijkorp.ic2modernadapter.menu.TransferRoutes;
import com.shipovskijkorp.ic2modernadapter.menu.MenuTransfer;
import com.shipovskijkorp.ic2modernadapter.menu.PlayerInventoryLayout;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Inventory menu: nine tool slots and the player inventory. */
public final class ToolBoxMenu extends AbstractContainerMenu {
    public static final int TOOLBOX_SLOTS = 9;
    private static final String ROOT_TAG = "ic2ma_toolbox";

    private final SimpleContainer toolbox;
    private final ItemStack toolboxStack;
    private final HolderLookup.Provider registries;

    public ToolBoxMenu(int containerId, Inventory playerInventory) {
        this(ToolBoxPlatform.menuType(), containerId, playerInventory, ItemStack.EMPTY);
    }

    public ToolBoxMenu(MenuType<?> type, int containerId, Inventory playerInventory, ItemStack toolboxStack) {
        super(type, containerId);
        this.toolboxStack = toolboxStack;
        this.registries = playerInventory.player.level().registryAccess();
        this.toolbox = new SimpleContainer(TOOLBOX_SLOTS);
        load(toolboxStack);

        for (int column = 0; column < TOOLBOX_SLOTS; column++) {
            addSlot(new Slot(toolbox, column, 8 + column * 18, 41) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return ToolBoxItem.isAllowed(stack);
                }
            });
        }

        PlayerInventoryLayout.visit(8, 84,
                (slot, x, y) -> addSlot(new Slot(playerInventory, slot, x, y)));
    }

    @Override
    public boolean stillValid(Player player) {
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
            if (index < TOOLBOX_SLOTS) return moveItemStackTo(source, TOOLBOX_SLOTS, slots.size(), true);
            return TransferRoutes.firstMatch(source, this::moveItemStackTo,
                    TransferRoutes.into(s -> ToolBoxItem.isAllowed(s), 0, TOOLBOX_SLOTS));
        });
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        save();
    }

    private void load(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return;
        }
        CompoundTag root = customData.copyTag().getCompound(ROOT_TAG);
        NonNullList<ItemStack> items = NonNullList.withSize(TOOLBOX_SLOTS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(root, items, registries);
        for (int i = 0; i < TOOLBOX_SLOTS; i++) {
            toolbox.setItem(i, items.get(i));
        }
    }

    private void save() {
        if (toolboxStack.isEmpty()) {
            return;
        }
        NonNullList<ItemStack> items = NonNullList.withSize(TOOLBOX_SLOTS, ItemStack.EMPTY);
        for (int i = 0; i < TOOLBOX_SLOTS; i++) {
            items.set(i, toolbox.getItem(i));
        }
        CompoundTag root = new CompoundTag();
        ContainerHelper.saveAllItems(root, items, registries);
        CustomData customData = toolboxStack.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = customData == null ? new CompoundTag() : customData.copyTag();
        tag.put(ROOT_TAG, root);
        CustomData.set(DataComponents.CUSTOM_DATA, toolboxStack, tag);
    }
}
