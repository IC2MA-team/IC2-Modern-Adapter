package com.shipovskijkorp.ic2modernadapter.compat.jei;

import com.shipovskijkorp.ic2modernadapter.recipe.JetpackAttachment;
import com.shipovskijkorp.ic2modernadapter.recipe.JetpackAttachmentRecipe;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

/** JEI-only examples for a recipe whose real result depends on the input armor's state. */
final class JetpackAttachmentJei {
    private JetpackAttachmentJei() {}

    static void register(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var actual = level.getRecipeManager().byKey(ResourceLocation.tryParse("ic2ma:jetpack_attachment"));
        if (actual.isEmpty() || !(actual.get().value() instanceof JetpackAttachmentRecipe)) return;
        List<RecipeHolder<CraftingRecipe>> previews = new ArrayList<>();
        ItemStack jetpack = IC2Stacks.create("jetpack_electric");
        ItemStack plate = IC2Stacks.create("jetpack_attachment_plate");
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack armor = new ItemStack(item);
            if (!JetpackAttachment.canAttach(armor)) continue;
            List<ItemStack> inputs = List.of(jetpack, plate, armor);
            ItemStack result = JetpackAttachment.assemble(inputs.size(), inputs::get);
            if (result.isEmpty()) continue;
            NonNullList<Ingredient> ingredients = NonNullList.create();
            for (ItemStack input : inputs) ingredients.add(Ingredient.of(input));
            var itemId = BuiltInRegistries.ITEM.getKey(item);
            var id = ResourceLocation.tryParse("ic2ma:jei/jetpack_attachment/" + itemId.getNamespace() + "/" + itemId.getPath());
            previews.add(new RecipeHolder<>(id, new ShapelessRecipe("", CraftingBookCategory.MISC, result, ingredients)));
        }
        registration.addRecipes(RecipeTypes.CRAFTING, previews);
    }
}
