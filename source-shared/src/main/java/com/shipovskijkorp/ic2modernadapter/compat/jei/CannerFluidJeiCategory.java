package com.shipovskijkorp.ic2modernadapter.compat.jei;

import com.shipovskijkorp.ic2modernadapter.machine.CannerFluidContainers;
import com.shipovskijkorp.ic2modernadapter.machine.CannerMode;
import com.shipovskijkorp.ic2modernadapter.machine.Ic2FluidKind;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import java.util.ArrayList;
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
import net.minecraft.world.level.material.Fluids;

/** Previews the actual container transformations performed by the two liquid modes. */
public final class CannerFluidJeiCategory implements IRecipeCategory<CannerFluidJeiCategory.Recipe> {
    public record Recipe(ItemStack empty, ItemStack filled, Ic2FluidKind fluid, int amount) {}
    public static final RecipeType<Recipe> EMPTY_LIQUID=RecipeType.create("ic2ma","canner_empty_liquid",Recipe.class);
    public static final RecipeType<Recipe> BOTTLE_LIQUID=RecipeType.create("ic2ma","canner_bottle_liquid",Recipe.class);
    private static final ResourceLocation GUI=Objects.requireNonNull(ResourceLocation.tryParse("ic2ma:textures/gui/guicanner.png"));
    private static final ResourceLocation COMMON=Objects.requireNonNull(ResourceLocation.tryParse("ic2ma:textures/gui/common.png"));
    private final boolean filling;
    private final IDrawable background, icon;
    public CannerFluidJeiCategory(IGuiHelper helper,boolean filling){
        this.filling=filling; background=helper.createBlankDrawable(96,81);icon=helper.createDrawableItemStack(IC2Stacks.create("canner"));
    }
    public static List<Recipe> recipes(){
        var recipes=new ArrayList<Recipe>();
        for(var fluid:Ic2FluidKind.values()){
            if(fluid.isEmpty()||fluid.nativeFluid()==Fluids.EMPTY)continue;
            for(var empty:List.of(new ItemStack(Items.BUCKET),IC2Stacks.create("empty_fluid_cell"),IC2Stacks.create("jetpack"),IC2Stacks.create("foam_sprayer"),IC2Stacks.create("cf_pack"))){
                var filled=CannerFluidContainers.fill(empty,fluid,8000);
                if(filled==null||filled.amountMb()<=0||filled.filledContainer().isEmpty())continue;
                var drained=CannerFluidContainers.drain(filled.filledContainer());
                if(drained!=null&&drained.amountMb()==filled.amountMb()&&drained.fluid()==fluid)
                    recipes.add(new Recipe(drained.emptyContainer(),filled.filledContainer(),fluid,filled.amountMb()));
            }
        }
        return List.copyOf(recipes);
    }
    @Override public RecipeType<Recipe> getRecipeType(){return filling?BOTTLE_LIQUID:EMPTY_LIQUID;}
    @Override public Component getTitle(){return Component.translatable((filling?CannerMode.BOTTLE_LIQUID:CannerMode.EMPTY_LIQUID).tooltipKey());}
    @Override public int getWidth(){return 96;}
    @Override public int getHeight(){return 81;}
    @Override public IDrawable getBackground(){return background;}
    @Override public IDrawable getIcon(){return icon;}
    @Override public void setRecipe(IRecipeLayoutBuilder b,Recipe r,IFocusGroup focus){
        b.addSlot(RecipeIngredientRole.INPUT,1,1).addItemStack((filling?r.empty():r.filled()).copy());
        b.addSlot(RecipeIngredientRole.OUTPUT,79,1).addItemStack((filling?r.filled():r.empty()).copy());
        b.addSlot(filling?RecipeIngredientRole.INPUT:RecipeIngredientRole.OUTPUT,filling?3:81,30)
                .setFluidRenderer(8000,false,12,47).addFluidStack(r.fluid().nativeFluid(),r.amount());
    }
    @Override public void draw(Recipe r,IRecipeSlotsView slots,GuiGraphics g,double mx,double my){
        g.blit(GUI,0,0,40,16,96,81);
        g.blit(GUI,23,65,176,filling?46:32,50,14);
        g.blit(GUI,31,27,196,0,26,18);
        if(filling)g.blit(GUI,59,37,3,4,18,23);else g.blit(GUI,19,37,3,4,9,18);
        g.blit(COMMON,-1,26,filling?6:70,100,20,55);
        g.blit(COMMON,77,26,filling?70:6,100,20,55);
        g.blit(COMMON,filling?-1:77,26,38,100,20,55);
        int progress=(int)(System.currentTimeMillis()/50%66)*23/66;
        if(progress>0)g.blit(GUI,34,6,233,0,progress,14);
    }
}
