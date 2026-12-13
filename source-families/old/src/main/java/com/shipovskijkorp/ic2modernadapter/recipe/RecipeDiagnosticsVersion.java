package com.shipovskijkorp.ic2modernadapter.recipe;

import net.minecraft.world.item.crafting.RecipeManager;

final class RecipeDiagnosticsVersion {
    static int activeRecipes(RecipeManager manager){int count=0;for(var recipe:manager.getRecipes()){var id=recipe.getId();if("ic2ma".equals(id.getNamespace())&&id.getPath().startsWith("ic2ma_original/"))count++;}return count;}
    private RecipeDiagnosticsVersion(){}
}
