package com.shipovskijkorp.ic2modernadapter.compat.jei;

import com.shipovskijkorp.ic2modernadapter.machine.MachineSpec;
import com.shipovskijkorp.ic2modernadapter.machine.RecyclerRules;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Recycler's original machine-style JEI layout, with one cycling recipe. */
public final class RecyclerJeiCategory implements IRecipeCategory<RecyclerJeiCategory.Recipe> {
    public record Recipe(List<ItemStack> inputs) { }

    public static final RecipeType<Recipe> TYPE = RecipeType.create("ic2ma", "recycler", Recipe.class);
    private static final ResourceLocation COMMON = Objects.requireNonNull(
            ResourceLocation.tryParse("ic2ma:textures/gui/common.png"));
    private static final int WIDTH = 160;
    private static final int HEIGHT = 60;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slot;
    private final IDrawable largeSlot;
    private final IDrawable energyBackground;
    private final IDrawable progressBackground;
    private final IDrawableAnimated energy;
    private final IDrawableAnimated progress;

    public RecyclerJeiCategory(IGuiHelper helper) {
        background = helper.createBlankDrawable(WIDTH, HEIGHT);
        icon = helper.createDrawableItemStack(IC2Stacks.create("recycler"));
        slot = helper.createDrawable(COMMON, 103, 7, 18, 18);
        largeSlot = helper.createDrawable(COMMON, 99, 35, 26, 26);
        energyBackground = helper.createDrawable(COMMON, 96, 64, 16, 16);
        progressBackground = helper.createDrawable(COMMON, 128, 64, 32, 16);
        energy = helper.createAnimatedDrawable(helper.createDrawable(COMMON, 116, 65, 7, 13),
                300, IDrawableAnimated.StartDirection.TOP, true);
        progress = helper.createAnimatedDrawable(helper.createDrawable(COMMON, 133, 80, 18, 15),
                Math.max(1, MachineSpec.RECYCLER.operationTicks() / 3),
                IDrawableAnimated.StartDirection.LEFT, false);
    }

    public static List<Recipe> recipes() {
        List<ItemStack> inputs = new ArrayList<>();
        for (var item : BuiltInRegistries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (!stack.isEmpty() && RecyclerRules.producesScrap(BuiltInRegistries.ITEM.getKey(item).toString())) {
                inputs.add(stack);
            }
        }
        return List.of(new Recipe(List.copyOf(inputs)));
    }

    @Override public RecipeType<Recipe> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable(MachineSpec.RECYCLER.translationKey()); }
    @Override public int getWidth() { return WIDTH; }
    @Override public int getHeight() { return HEIGHT; }
    @Override public IDrawable getBackground() { return background; }
    @Override public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 56, 1).addItemStacks(recipe.inputs());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 116, 19).addItemStack(IC2Stacks.create("scrap"));
    }

    @Override
    public void draw(Recipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        // Original recycler.xml with the JEI vertical offset of -16 pixels.
        slot.draw(graphics, 55, 0);
        largeSlot.draw(graphics, 111, 14);
        slot.draw(graphics, 55, 36); // Decorative discharge slot, not a recipe ingredient.
        energyBackground.draw(graphics, 55, 20);
        energy.draw(graphics, 59, 21);
        progressBackground.draw(graphics, 75, 19);
        progress.draw(graphics, 80, 19);
    }
}
