package com.shipovskijkorp.ic2modernadapter.recipe;

import net.minecraft.world.item.crafting.SmeltingRecipe;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

final class LegacySmeltingRecipeTypeTest {
    @Test
    void vanillaSmeltingRecipesMeetTheClassContractUsedByRecipeConsumers() {
        // RecipeType.SMELTING is typed to SmeltingRecipe, not AbstractCookingRecipe.
        // Consumers such as JEI and Mekanism may cast or validate that concrete type.
        assertTrue(SmeltingRecipe.class.isAssignableFrom(LegacySmeltingRecipe.class));
    }
}
