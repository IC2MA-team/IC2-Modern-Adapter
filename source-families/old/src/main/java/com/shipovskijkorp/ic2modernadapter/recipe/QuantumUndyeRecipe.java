package com.shipovskijkorp.ic2modernadapter.recipe;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public final class QuantumUndyeRecipe extends CustomRecipe {
    public QuantumUndyeRecipe(ResourceLocation id, CraftingBookCategory category) { super(id, category); }
    @Override public boolean matches(CraftingContainer input, Level level) { return !undye(input.getContainerSize(), input::getItem).isEmpty(); }
    @Override public ItemStack assemble(CraftingContainer input, RegistryAccess registries) { return undye(input.getContainerSize(), input::getItem); }
    @Override public boolean canCraftInDimensions(int width, int height) { return width * height >= 1; }
    @Override public RecipeSerializer<?> getSerializer() { return IC2ContentRegistries.quantumUndyeSerializer(); }
    private static ItemStack undye(int size, java.util.function.IntFunction<ItemStack> get) {
        ItemStack armor = ItemStack.EMPTY;
        for (int i = 0; i < size; i++) {
            ItemStack stack = get.apply(i);
            if (stack.isEmpty()) continue;
            if (!armor.isEmpty() || !com.shipovskijkorp.ic2modernadapter.content.item.armor.SuitArmor.quantum(stack)) return ItemStack.EMPTY;
            armor = stack;
        }
        if (armor.isEmpty()) return ItemStack.EMPTY;
        if (!(armor.getItem() instanceof net.minecraft.world.item.DyeableLeatherItem dyeable) || !dyeable.hasCustomColor(armor)) return ItemStack.EMPTY;
        ItemStack result = armor.copy();
        result.setCount(1);
        dyeable.clearColor(result);
        return result;
    }
}
