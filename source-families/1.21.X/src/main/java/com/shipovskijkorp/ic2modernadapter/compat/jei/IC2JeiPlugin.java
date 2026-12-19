package com.shipovskijkorp.ic2modernadapter.compat.jei;

import com.shipovskijkorp.ic2modernadapter.client.screen.CompressorScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.CannerScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.ExtractorScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.ElectricFurnaceScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.InductionFurnaceScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.IronFurnaceScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.MaceratorScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.MetalFormerScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.BlastFurnaceScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.OreWashingPlantScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.ThermalCentrifugeScreen;
import com.shipovskijkorp.ic2modernadapter.client.screen.SolidCannerScreen;
import com.shipovskijkorp.ic2modernadapter.machine.LegacyMachineRecipeRegistry;
import com.shipovskijkorp.ic2modernadapter.machine.CannerRecipeRegistry;
import com.shipovskijkorp.ic2modernadapter.menu.BlastFurnaceMenu;
import com.shipovskijkorp.ic2modernadapter.machine.MachineSpec;
import com.shipovskijkorp.ic2modernadapter.machine.MetalFormerMode;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import com.shipovskijkorp.ic2modernadapter.resource.IC2RuntimeResources;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;

/** JEI integration for legacy IC2 metadata/custom-data subtype identity on 1.21.1. */
@JeiPlugin
public final class IC2JeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(
            "ic2ma", "recipes");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }



    @Override
    public void registerItemSubtypes(mezz.jei.api.registration.ISubtypeRegistration registration){
        // Explicit legacy interpreter type also works with JEI 19's overloaded API.
        mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter<net.minecraft.world.item.ItemStack> cell=(stack,context)->{
            var contents=com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData.read(stack);
            return contents.isEmpty()?"":String.valueOf(com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData.fluidId(contents.fluid()));
        };
        for(var entry:com.shipovskijkorp.ic2modernadapter.content.NativeContent.group(com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.FLUID_CELL))registration.registerSubtypeInterpreter(IC2Stacks.create(entry.id()).getItem(),cell);
        mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter<net.minecraft.world.item.ItemStack> ignoreCharge=(stack,context)->com.shipovskijkorp.ic2modernadapter.energy.item.AttachedJetpackEnergy.attached(stack)?"attached_jetpack":"";
        for(var spec:com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec.values())registration.registerSubtypeInterpreter(IC2Stacks.create(spec.itemPath()).getItem(),ignoreCharge);
        for(var spec:com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageSpec.values())registration.registerSubtypeInterpreter(IC2Stacks.create(spec.contentPath()).getItem(),ignoreCharge);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new RecyclerJeiCategory(guiHelper),
                new ScrapBoxJeiCategory(guiHelper),
                new MachineJeiCategory(MachineSpec.MACERATOR, guiHelper),
                new MachineJeiCategory(MachineSpec.COMPRESSOR, guiHelper),
                new MachineJeiCategory(MachineSpec.EXTRACTOR, guiHelper),
                new CannerJeiCategory(guiHelper),
                new CannerEnrichJeiCategory(guiHelper),
                new CannerFluidJeiCategory(guiHelper,false),
                new CannerFluidJeiCategory(guiHelper,true),
                new SpecialCraftingJeiCategory(guiHelper),
                new SolidCannerJeiCategory(guiHelper),
                new MachineJeiCategory(MetalFormerMode.EXTRUDING, guiHelper),
                new MachineJeiCategory(MetalFormerMode.ROLLING, guiHelper),
                new MachineJeiCategory(MetalFormerMode.CUTTING, guiHelper),
                new MachineJeiCategory(MachineSpec.ORE_WASHING_PLANT, guiHelper),
                new MachineJeiCategory(MachineSpec.THERMAL_CENTRIFUGE, guiHelper),
                new MachineJeiCategory(MachineSpec.BLAST_FURNACE, guiHelper));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(com.shipovskijkorp.ic2modernadapter.client.screen.RecyclerScreen.class, 80, 35, 18, 15, RecyclerJeiCategory.TYPE);
        registration.addRecipeClickArea(MaceratorScreen.class, 80, 38, 21, 11, MachineJeiCategory.MACERATOR);
        registration.addRecipeClickArea(CompressorScreen.class, 80, 35, 22, 15, MachineJeiCategory.COMPRESSOR);
        registration.addRecipeClickArea(ExtractorScreen.class, 80, 35, 22, 15, MachineJeiCategory.EXTRACTOR);
        registration.addRecipeClickArea(CannerScreen.class, 74, 22, 23, 14,
                CannerJeiCategory.CANNING,
                CannerEnrichJeiCategory.ENRICHING, CannerFluidJeiCategory.EMPTY_LIQUID, CannerFluidJeiCategory.BOTTLE_LIQUID);
        registration.addRecipeClickArea(SolidCannerScreen.class, 88, 35, 22, 15,
                SolidCannerJeiCategory.SOLID_CANNING);
        registration.addRecipeClickArea(MetalFormerScreen.class, 52, 39, 46, 9,
                MachineJeiCategory.METAL_FORMER_EXTRUDING,
                MachineJeiCategory.METAL_FORMER_ROLLING,
                MachineJeiCategory.METAL_FORMER_CUTTING);
        registration.addRecipeClickArea(OreWashingPlantScreen.class, 103, 39, 18, 18,
                MachineJeiCategory.ORE_WASHING_PLANT);
        registration.addRecipeClickArea(ThermalCentrifugeScreen.class, 84, 25, 3, 28,
                MachineJeiCategory.THERMAL_CENTRIFUGE);
        registration.addRecipeClickArea(BlastFurnaceScreen.class, BlastFurnaceMenu.ARROW_X, BlastFurnaceMenu.ARROW_Y,
                BlastFurnaceMenu.ARROW_W, BlastFurnaceMenu.ARROW_H, MachineJeiCategory.BLAST_FURNACE);
        registration.addRecipeClickArea(IronFurnaceScreen.class, 80, 35, 22, 15, RecipeTypes.SMELTING);
        registration.addRecipeClickArea(ElectricFurnaceScreen.class, 80, 35, 22, 15, RecipeTypes.SMELTING);
        registration.addRecipeClickArea(InductionFurnaceScreen.class, 81, 35, 22, 15, RecipeTypes.SMELTING);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        IC2RuntimeResources.ensureCompiled();
        registration.addRecipes(RecyclerJeiCategory.TYPE,RecyclerJeiCategory.recipes());
        registration.addRecipes(ScrapBoxJeiCategory.TYPE, ScrapBoxJeiCategory.recipes());
        JetpackAttachmentJei.register(registration);
        var liquidRecipes=CannerFluidJeiCategory.recipes();
        registration.addRecipes(CannerFluidJeiCategory.EMPTY_LIQUID,liquidRecipes);
        registration.addRecipes(CannerFluidJeiCategory.BOTTLE_LIQUID,liquidRecipes);
        var level=net.minecraft.client.Minecraft.getInstance().level;
        if(level!=null){
            var special=new java.util.ArrayList<SpecialCraftingJeiCategory.Recipe>();
            for(var entry:level.getRecipeManager().getRecipes()){
                if(entry.value() instanceof com.shipovskijkorp.ic2modernadapter.recipe.LegacyCraftingRecipe recipe){
                    try {
                    var preview=SpecialCraftingJeiCategory.preview(entry.id(),recipe.definition());
                    if(preview!=null)special.add(preview);
                    } catch(RuntimeException e) {java.util.logging.Logger.getLogger("ic2ma.jei").warning("Cannot preview "+recipe.definition().source()+": "+e.getMessage());}
                }
            }
            registration.addRecipes(SpecialCraftingJeiCategory.TYPE,special);
        }
        registration.addRecipes(
                MachineJeiCategory.MACERATOR,
                LegacyMachineRecipeRegistry.recipes(MachineSpec.MACERATOR));
        registration.addRecipes(
                MachineJeiCategory.COMPRESSOR,
                LegacyMachineRecipeRegistry.recipes(MachineSpec.COMPRESSOR));
        registration.addRecipes(
                MachineJeiCategory.EXTRACTOR,
                LegacyMachineRecipeRegistry.recipes(MachineSpec.EXTRACTOR));
        registration.addRecipes(
                CannerJeiCategory.CANNING,
                CannerRecipeRegistry.bottleRecipes());
        registration.addRecipes(
                CannerEnrichJeiCategory.ENRICHING,
                CannerRecipeRegistry.enrichRecipes());
        registration.addRecipes(
                SolidCannerJeiCategory.SOLID_CANNING,
                CannerRecipeRegistry.bottleRecipes());
        registration.addRecipes(
                MachineJeiCategory.METAL_FORMER_EXTRUDING,
                MachineJeiCategory.recipesForMetalFormerMode(MetalFormerMode.EXTRUDING));
        registration.addRecipes(
                MachineJeiCategory.METAL_FORMER_ROLLING,
                MachineJeiCategory.recipesForMetalFormerMode(MetalFormerMode.ROLLING));
        registration.addRecipes(
                MachineJeiCategory.METAL_FORMER_CUTTING,
                MachineJeiCategory.recipesForMetalFormerMode(MetalFormerMode.CUTTING));
        registration.addRecipes(
                MachineJeiCategory.ORE_WASHING_PLANT,
                LegacyMachineRecipeRegistry.recipes(MachineSpec.ORE_WASHING_PLANT));
        registration.addRecipes(
                MachineJeiCategory.THERMAL_CENTRIFUGE,
                LegacyMachineRecipeRegistry.recipes(MachineSpec.THERMAL_CENTRIFUGE));
        registration.addRecipes(MachineJeiCategory.BLAST_FURNACE,
                LegacyMachineRecipeRegistry.recipes(MachineSpec.BLAST_FURNACE));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CRAFTING_TABLE),SpecialCraftingJeiCategory.TYPE);
        registration.addRecipeCatalyst(IC2Stacks.create("iron_furnace"),RecipeTypes.SMELTING,RecipeTypes.FUELING);
        registration.addRecipeCatalyst(IC2Stacks.create("electric_furnace"),RecipeTypes.SMELTING);
        registration.addRecipeCatalyst(IC2Stacks.create("induction_furnace"),RecipeTypes.SMELTING);
        registration.addRecipeCatalyst(IC2Stacks.create("generator"),RecipeTypes.FUELING);
        registration.addRecipeCatalyst(IC2Stacks.create("canner"),CannerFluidJeiCategory.EMPTY_LIQUID,CannerFluidJeiCategory.BOTTLE_LIQUID);
        registration.addRecipeCatalyst(IC2Stacks.create("recycler"),RecyclerJeiCategory.TYPE);
        registration.addRecipeCatalyst(IC2Stacks.create("scrap_box"), ScrapBoxJeiCategory.TYPE);
        registration.addRecipeCatalyst(IC2Stacks.create(MachineSpec.MACERATOR.contentPath()), MachineJeiCategory.MACERATOR);
        registration.addRecipeCatalyst(IC2Stacks.create(MachineSpec.COMPRESSOR.contentPath()), MachineJeiCategory.COMPRESSOR);
        registration.addRecipeCatalyst(IC2Stacks.create(MachineSpec.EXTRACTOR.contentPath()), MachineJeiCategory.EXTRACTOR);
        registration.addRecipeCatalyst(IC2Stacks.create(MachineSpec.CANNER.contentPath()), CannerJeiCategory.CANNING);
        registration.addRecipeCatalyst(IC2Stacks.create(MachineSpec.CANNER.contentPath()), CannerEnrichJeiCategory.ENRICHING);
        registration.addRecipeCatalyst(IC2Stacks.create(MachineSpec.SOLID_CANNER.contentPath()), SolidCannerJeiCategory.SOLID_CANNING);
        registration.addRecipeCatalyst(IC2Stacks.create(MachineSpec.METAL_FORMER.contentPath()), MachineJeiCategory.METAL_FORMER_EXTRUDING);
        registration.addRecipeCatalyst(IC2Stacks.create(MachineSpec.METAL_FORMER.contentPath()), MachineJeiCategory.METAL_FORMER_ROLLING);
        registration.addRecipeCatalyst(IC2Stacks.create(MachineSpec.METAL_FORMER.contentPath()), MachineJeiCategory.METAL_FORMER_CUTTING);
        registration.addRecipeCatalyst(IC2Stacks.create(MachineSpec.ORE_WASHING_PLANT.contentPath()), MachineJeiCategory.ORE_WASHING_PLANT);
        registration.addRecipeCatalyst(IC2Stacks.create(MachineSpec.THERMAL_CENTRIFUGE.contentPath()), MachineJeiCategory.THERMAL_CENTRIFUGE);
        registration.addRecipeCatalyst(IC2Stacks.create(MachineSpec.BLAST_FURNACE.contentPath()), MachineJeiCategory.BLAST_FURNACE);
    }
}
