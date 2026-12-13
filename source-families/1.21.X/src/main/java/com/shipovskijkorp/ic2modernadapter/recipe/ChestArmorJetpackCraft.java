package com.shipovskijkorp.ic2modernadapter.recipe;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

/** Version-specific crafting adapter; the installation rules live in JetpackAttachment. */
public final class ChestArmorJetpackCraft extends CustomRecipe {
    public ChestArmorJetpackCraft(CraftingBookCategory category) { super(category); }
    @Override public boolean matches(CraftingInput input, Level level) { return JetpackAttachment.matches(input.items().size(), input::getItem); }
    @Override public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) { return JetpackAttachment.assemble(input.items().size(), input::getItem); }
    @Override public boolean canCraftInDimensions(int width, int height) { return width * height >= 3; }
    @Override public RecipeSerializer<?> getSerializer() { return IC2ContentRegistries.jetpackAttachmentSerializer(); }
}
