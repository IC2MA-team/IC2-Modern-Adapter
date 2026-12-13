package com.shipovskijkorp.ic2modernadapter.compat.jei;

import com.shipovskijkorp.ic2modernadapter.content.item.ScrapBoxDrops;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import java.util.List;
import java.util.Locale;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** JEI category for Scrap Box random rewards with displayed drop chances. */
public final class ScrapBoxJeiCategory implements IRecipeCategory<ScrapBoxJeiCategory.Recipe> {
    public record Recipe(ItemStack output, float chance) {
        public ItemStack output() {
            return output.copy();
        }
    }

    public static final RecipeType<Recipe> TYPE = RecipeType.create("ic2ma", "scrap_box", Recipe.class);
    private static final ResourceLocation COMMON = Objects.requireNonNull(
            ResourceLocation.tryParse("ic2ma:textures/gui/common.png"));

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slot;
    private final IDrawable progressBackground;
    private final IDrawableAnimated progress;

    public ScrapBoxJeiCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(126, 26);
        this.icon = helper.createDrawableItemStack(IC2Stacks.create("scrap_box"));
        this.slot = helper.createDrawable(COMMON, 103, 7, 18, 18);
        this.progressBackground = helper.createDrawable(COMMON, 160, 64, 32, 16);
        this.progress = helper.createAnimatedDrawable(helper.createDrawable(COMMON, 165, 80, 22, 15),
                66, IDrawableAnimated.StartDirection.LEFT, false);
    }

    public static List<Recipe> recipes() {
        float total = ScrapBoxDrops.totalWeight();
        return ScrapBoxDrops.entries().stream()
                .map(entry -> new Recipe(ScrapBoxDrops.stack(entry.itemId()), entry.weight() / total))
                .filter(recipe -> !recipe.output().isEmpty())
                .toList();
    }

    @Override
    public RecipeType<Recipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return IC2Stacks.create("scrap_box").getHoverName();
    }

    @Override
    public int getWidth() {
        return 126;
    }

    @Override
    public int getHeight() {
        return 26;
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 5)
                .addItemStack(IC2Stacks.create("scrap_box"));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 61, 5)
                .addItemStack(recipe.output());
    }

    @Override
    public void draw(Recipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        slot.draw(graphics, 0, 4);
        slot.draw(graphics, 60, 4);
        progressBackground.draw(graphics, 22, 5);
        progress.draw(graphics, 27, 6);
        graphics.drawString(Minecraft.getInstance().font, chanceText(recipe.chance()), 86, 10, 0x404040, false);
    }

    private static String chanceText(float chance) {
        float percent = chance * 100.0f;
        return percent < 0.01f ? "< 0.01%" : String.format(Locale.ROOT, "%.2f%%", percent);
    }
}
