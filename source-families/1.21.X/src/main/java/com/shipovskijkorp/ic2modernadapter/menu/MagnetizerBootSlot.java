package com.shipovskijkorp.ic2modernadapter.menu;

import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;

/** Native player FEET slot; keep binding-curse protection when accessed from a machine GUI. */
public final class MagnetizerBootSlot extends Slot {
    public MagnetizerBootSlot(Inventory inv, int x, int y) {
        super(inv, 36 + EquipmentSlot.FEET.getIndex(), x, y);
    }
    @Override public int getMaxStackSize() { return 1; }
    @Override public boolean mayPlace(ItemStack stack) {
        Equipable equipment = Equipable.get(stack);
        return equipment != null && equipment.getEquipmentSlot() == EquipmentSlot.FEET;
    }
    @Override public boolean mayPickup(Player player) {
        ItemStack stack = getItem();
        return stack.isEmpty() || player.isCreative() || !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
    }
    @Override public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
        return Pair.of(InventoryMenu.BLOCK_ATLAS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS);
    }
}
