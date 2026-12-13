package com.shipovskijkorp.ic2modernadapter.compat.jei;

import com.shipovskijkorp.ic2modernadapter.recipe.LegacyRecipeDefinition;
import com.shipovskijkorp.ic2modernadapter.recipe.LegacyRecipeRuntime;
import com.shipovskijkorp.ic2modernadapter.reactor.ReactorStacks;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Display-only previews for custom recipes, preserving their grid and real result rules. */
public final class SpecialCraftingJeiCategory implements IRecipeCategory<SpecialCraftingJeiCategory.Recipe> {
    public record Recipe(ResourceLocation id,List<List<ItemStack>> inputs,ItemStack result){}
    public static final RecipeType<Recipe> TYPE=RecipeType.create("ic2ma","special_crafting",Recipe.class);
    private static final ResourceLocation COMMON=Objects.requireNonNull(ResourceLocation.tryParse("ic2ma:textures/gui/common.png"));
    private final IDrawable background,icon,slot,largeSlot,arrow;
    public SpecialCraftingJeiCategory(IGuiHelper h){background=h.createBlankDrawable(146,64);icon=h.createDrawableItemStack(new ItemStack(Items.CRAFTING_TABLE));slot=h.createDrawable(COMMON,103,7,18,18);largeSlot=h.createDrawable(COMMON,99,35,26,26);arrow=h.createDrawable(COMMON,165,16,22,15);}
    public static Recipe preview(ResourceLocation id,LegacyRecipeDefinition d){
        if(d.hidden()||d.kind()==LegacyRecipeDefinition.Kind.SMELTING)return null;
        var ingredients=LegacyRecipeRuntime.representativeCraftingIngredients(d);
        var inputs=new ArrayList<List<ItemStack>>();for(int i=0;i<9;i++)inputs.add(List.of());
        for(int i=0;i<ingredients.size();i++){
            int slot=d.kind()==LegacyRecipeDefinition.Kind.SHAPED?i/d.width()*3+i%d.width():i;
            if(slot>=9)return null;
            var alternatives=Arrays.stream(ingredients.get(i).getItems()).map(ItemStack::copy).toList();
            if(d.kind()==LegacyRecipeDefinition.Kind.FILLER&&i==0){
                for(ItemStack item:alternatives){if(ReactorStacks.spec(item)!=null)ReactorStacks.setDamage(item,Math.max(1,d.fillerAmount()));else if(item.isDamageableItem())item.setDamageValue(Math.min(item.getMaxDamage()-1,Math.max(1,d.fillerAmount())));}
            }
            inputs.set(slot,alternatives);
        }
        var result=LegacyRecipeRuntime.assembleCrafting(d,9,i->inputs.get(i).isEmpty()?ItemStack.EMPTY:inputs.get(i).get(0));
        return result.isEmpty()?null:new Recipe(id,List.copyOf(inputs),result);
    }
    @Override public RecipeType<Recipe> getRecipeType(){return TYPE;}
    @Override public Component getTitle(){return Component.translatable("ic2ma.jei.special_crafting");}
    @Override public int getWidth(){return 146;}
    @Override public int getHeight(){return 64;}
    @Override public IDrawable getBackground(){return background;}
    @Override public IDrawable getIcon(){return icon;}
    @Override public ResourceLocation getRegistryName(Recipe r){return r.id();}
    @Override public void setRecipe(IRecipeLayoutBuilder b,Recipe r,IFocusGroup f){for(int i=0;i<9;i++)if(!r.inputs().get(i).isEmpty())b.addSlot(RecipeIngredientRole.INPUT,5+i%3*18,6+i/3*18).addItemStacks(r.inputs().get(i));b.addSlot(RecipeIngredientRole.OUTPUT,121,25).addItemStack(r.result().copy());}
    @Override public void draw(Recipe r,IRecipeSlotsView s,GuiGraphics g,double mx,double my){for(int i=0;i<9;i++)slot.draw(g,4+i%3*18,5+i/3*18);largeSlot.draw(g,116,20);arrow.draw(g,80,25);}
}
