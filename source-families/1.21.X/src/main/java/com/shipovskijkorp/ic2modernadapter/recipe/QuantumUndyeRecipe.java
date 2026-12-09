package com.shipovskijkorp.ic2modernadapter.recipe;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public final class QuantumUndyeRecipe extends CustomRecipe {
    public QuantumUndyeRecipe(CraftingBookCategory category) { super(category); }
    @Override public boolean matches(CraftingInput input, Level level) { return !undye(input.items().size(), input::getItem).isEmpty(); }
    @Override public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) { return undye(input.items().size(), input::getItem); }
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
        if (!armor.has(net.minecraft.core.component.DataComponents.DYED_COLOR)) return ItemStack.EMPTY;
        ItemStack result = armor.copy();
        result.setCount(1);
        result.remove(net.minecraft.core.component.DataComponents.DYED_COLOR);
        return result;
    }
}
