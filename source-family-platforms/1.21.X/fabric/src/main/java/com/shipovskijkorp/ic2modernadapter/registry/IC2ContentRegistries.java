package com.shipovskijkorp.ic2modernadapter.registry;

import com.shipovskijkorp.ic2modernadapter.content.OriginalContentManifest;
import com.shipovskijkorp.ic2modernadapter.content.block.LegacyVariantBlock;
import com.shipovskijkorp.ic2modernadapter.content.block.PickableLegacyVariantBlock;
import com.shipovskijkorp.ic2modernadapter.worldgen.SilverOreVariant;
import com.shipovskijkorp.ic2modernadapter.content.block.LegacyTeBlock;
import com.shipovskijkorp.ic2modernadapter.content.block.ReinforcedGlassBlock;
import com.shipovskijkorp.ic2modernadapter.luminator.AbstractLuminatorBlockEntity;
import com.shipovskijkorp.ic2modernadapter.luminator.LuminatorBlockEntity;
import com.shipovskijkorp.ic2modernadapter.generator.GeneratorBlockEntity;
import com.shipovskijkorp.ic2modernadapter.reactor.*;
import com.shipovskijkorp.ic2modernadapter.furnace.FurnaceSpec;
import com.shipovskijkorp.ic2modernadapter.furnace.IronFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.furnace.ElectricFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.furnace.InductionFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.MachineBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.CannerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.SolidCannerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.MetalFormerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.OreWashingPlantBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.ThermalCentrifugeBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.MachineSpec;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageBlockEntity;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageSpec;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec;
import com.shipovskijkorp.ic2modernadapter.energy.cable.CableBlock;
import com.shipovskijkorp.ic2modernadapter.energy.cable.CableBlockEntity;
import com.shipovskijkorp.ic2modernadapter.energy.cable.CableCarrierBlock;
import com.shipovskijkorp.ic2modernadapter.energy.cable.CableItem;
import com.shipovskijkorp.ic2modernadapter.energy.cable.EuCableVariant;
import com.shipovskijkorp.ic2modernadapter.content.block.PlaceholderDynamiteBlock;
import com.shipovskijkorp.ic2modernadapter.content.block.PlaceholderDoorBlock;
import com.shipovskijkorp.ic2modernadapter.content.item.LegacyTranslatedBlockItem;
import com.shipovskijkorp.ic2modernadapter.content.item.LegacyTranslatedDoubleHighBlockItem;
import com.shipovskijkorp.ic2modernadapter.content.item.LegacyTranslatedItem;
import com.shipovskijkorp.ic2modernadapter.content.item.LegacyCraftingToolItem;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.ModernArmorMaterials;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.HazmatArmorItem;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.TranslatedArmorItem;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.BronzeToolMaterial;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.TranslatedAxeItem;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.TranslatedHoeItem;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.TranslatedPickaxeItem;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.TranslatedShovelItem;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.TranslatedSwordItem;
import com.shipovskijkorp.ic2modernadapter.content.item.IodineTabletItem;
import com.shipovskijkorp.ic2modernadapter.content.item.EuElectricItem;
import com.shipovskijkorp.ic2modernadapter.content.item.RadioactiveItem;
import com.shipovskijkorp.ic2modernadapter.content.item.WireCutterItem;
import com.shipovskijkorp.ic2modernadapter.content.item.TreetapItem;
import com.shipovskijkorp.ic2modernadapter.content.item.ElectricTreetapItem;
import com.shipovskijkorp.ic2modernadapter.content.block.RubberWoodBlock;
import com.shipovskijkorp.ic2modernadapter.content.block.RubberSaplingBlock;
import com.shipovskijkorp.ic2modernadapter.content.block.RubberLeavesBlock;
import com.shipovskijkorp.ic2modernadapter.toolbox.ToolBoxItem;
import com.shipovskijkorp.ic2modernadapter.radiation.RadioactivitySpec;
import com.shipovskijkorp.ic2modernadapter.radiation.RadiationEffect;
import com.shipovskijkorp.ic2modernadapter.recipe.LegacyCraftingRecipe;
import com.shipovskijkorp.ic2modernadapter.recipe.LegacySmeltingRecipe;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import com.shipovskijkorp.ic2modernadapter.platform.registry.RegistryBinder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import com.shipovskijkorp.ic2modernadapter.fluid.Ic2FluidSpec;
import com.shipovskijkorp.ic2modernadapter.fluid.Ic2FluidBlock;
import com.shipovskijkorp.ic2modernadapter.fluid.Ic2WorldFluid;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;

/** Fabric registration of the static IC2 2.8.222 content surface. */
public final class IC2ContentRegistries {
    private static final OriginalContentManifest MANIFEST = OriginalContentManifest.get();
    private static final String NAMESPACE = MANIFEST.namespace();

    private static final Map<String, Supplier<? extends Block>> BLOCKS_BY_PATH = new LinkedHashMap<>();
    private static final Map<String, Supplier<? extends Item>> ITEMS_BY_PATH = new LinkedHashMap<>();
    private static final Map<String, Supplier<? extends Fluid>> FLUIDS_BY_PATH = new LinkedHashMap<>();
    private static final Map<String, Supplier<? extends Fluid>> FLOWING_FLUIDS = new LinkedHashMap<>();
    private static final Map<String, Supplier<? extends Item>> FLUID_BUCKETS = new LinkedHashMap<>();
    private static final Map<String, Supplier<? extends MobEffect>> EFFECTS_BY_PATH = new LinkedHashMap<>();
    private static final Map<String, Supplier<? extends EntityType<?>>> ENTITIES_BY_PATH = new LinkedHashMap<>();
    private static final Map<String, Supplier<? extends BlockEntityType<?>>> BLOCK_ENTITIES_BY_PATH =
            new LinkedHashMap<>();
    private static final Set<String> BLOCK_ITEM_PATHS = Set.copyOf(MANIFEST.registries().runtimeBlockItems());
    private static boolean registered;

    public static synchronized void register(RegistryBinder binder) {
        if (registered) {
            return;
        }

        var recipes = binder.create(Registries.RECIPE_SERIALIZER, "ic2_modern_adapter");
        var fluids = binder.create(Registries.FLUID, NAMESPACE);
        var blocks = binder.create(Registries.BLOCK, NAMESPACE);
        var items = binder.create(Registries.ITEM, NAMESPACE);
        var effects = binder.create(Registries.MOB_EFFECT, NAMESPACE);
        var entities = binder.create(Registries.ENTITY_TYPE, NAMESPACE);
        var blockEntities = binder.create(Registries.BLOCK_ENTITY_TYPE, NAMESPACE);
        recipes.register("jetpack_attachment", () -> new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(com.shipovskijkorp.ic2modernadapter.recipe.JetpackAttachmentRecipe::new)).get();
        recipes.register("quantum_undye", () -> new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(com.shipovskijkorp.ic2modernadapter.recipe.QuantumUndyeRecipe::new)).get();
        recipes.register("legacy_crafting", () -> new LegacyCraftingRecipe.Serializer()).get();
        recipes.register("legacy_smelting", () -> new LegacySmeltingRecipe.Serializer()).get();

        for (Ic2FluidSpec spec : Ic2FluidSpec.values()) {
            Fluid source = fluids.register(spec.path(), () -> new Ic2WorldFluid(spec, true)).get();
            Fluid flowing = fluids.register("flowing_" + spec.path(), () -> new Ic2WorldFluid(spec, false)).get();
            FLUIDS_BY_PATH.put(spec.path(), () -> source);
            FLOWING_FLUIDS.put(spec.path(), () -> flowing);
            Item bucket = items.register(spec.bucketPath(), () -> new BucketItem(source,
                    new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET))).get();
            FLUID_BUCKETS.put(spec.path(), () -> bucket);
        }

        for (String path : MANIFEST.registries().blocks()) {
            Block block = blocks.register(path, () -> createPlaceholderBlock(path)).get();
            BLOCKS_BY_PATH.put(path, () -> block);
        }

        CableBlock cableBlock = blocks.register("cable", () -> new CableCarrierBlock(
                        BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.WOOL).noOcclusion(),
                        IC2VariantStacks::variantKey,
                        IC2VariantStacks::create,
                        CableBlockEntity::new)).get();

        for (String path : MANIFEST.registries().runtimeItems()) {
            Item item;
            if ("cable".equals(path)) {
                item = new CableItem(new Item.Properties(), cableBlock, IC2VariantStacks::variantKey);
            } else if (BLOCK_ITEM_PATHS.contains(path) || "dynamite".equals(path)) {
                item = createBlockItem(path, requireBlock(path).get());
            } else {
                item = createStandaloneItem(path);
            }
            Item registeredItem = items.register(path, () -> item).get();
            ITEMS_BY_PATH.put(path, () -> registeredItem);
        }


        for (String path : MANIFEST.registries().mobEffects()) {
            MobEffect value = effects.register(path, () -> new RadiationEffect()).get();
            EFFECTS_BY_PATH.put(path, () -> value);
        }

        for (String path : MANIFEST.registries().entities()) {
            EntityType<?> value = entities.register(path, () -> EntityType.Builder.<Entity>of((type, level) -> null, MobCategory.MISC)
                            .sized(0.25F, 0.25F)
                            .build(NAMESPACE + ":" + path)).get();
            ENTITIES_BY_PATH.put(path, () -> value);
        }

        Block teBlock = requireBlock("te").get();
        for (String path : MANIFEST.registries().blockEntities()) {
            EuStorageSpec storage = EuStorageSpec.fromBlockEntityPath(path);
            MachineSpec machine = MachineSpec.fromBlockEntityPath(path);
            FurnaceSpec furnace = FurnaceSpec.fromBlockEntityPath(path);
            BlockEntityType<?> type;
            if (AbstractLuminatorBlockEntity.PATH.equals(path)) {
                type = BlockEntityType.Builder.of(LuminatorBlockEntity::new, teBlock).build(null);
            } else if ("nuclear_reactor".equals(path)) {
                type = BlockEntityType.Builder.of(ReactorBlockEntity::new, teBlock).build(null);
            } else if (ReactorBlockEntity.isPartPath(path)) {
                type = BlockEntityType.Builder.of((pos, state) -> new PlatformReactorPart(blockEntityType(path).get(), pos, state), teBlock).build(null);
            } else if ("generator".equals(path)) {
                type = BlockEntityType.Builder.of(GeneratorBlockEntity::new, teBlock).build(null);
            } else if (storage != null) {
                type = BlockEntityType.Builder.of(
                        (pos, state) -> new EuStorageBlockEntity(storage, pos, state), teBlock).build(null);
            } else if (machine != null) {
                type = BlockEntityType.Builder.of(
                        (pos, state) -> createMachineBlockEntity(machine, pos, state), teBlock).build(null);
            } else if (furnace != null) {
                type = BlockEntityType.Builder.of(
                        (pos, state) -> createFurnaceBlockEntity(furnace, pos, state), teBlock).build(null);
            } else if ("cable".equals(path) || "detector_cable".equals(path) || "splitter_cable".equals(path)) {
                type = BlockEntityType.Builder.of(
                        (pos, state) -> new CableBlockEntity(
                                java.util.Objects.requireNonNull(EuCableVariant.fromBlockState(state)), pos, state),
                        cableBlock).build(null);
            } else {
                type = BlockEntityType.Builder.<BlockEntity>of((pos, state) -> null, teBlock).build(null);
            }
            BlockEntityType<?> value = blockEntities.register(path, () -> type).get();
            BLOCK_ENTITIES_BY_PATH.put(path, () -> value);
        }

        recipes.finish(); fluids.finish(); blocks.finish(); items.finish(); effects.finish(); entities.finish(); blockEntities.finish();
        validateCoverage();
        registered = true;
    }

    public static Supplier<? extends Block> block(String path) {
        return require(BLOCKS_BY_PATH, "block", path);
    }

    public static Supplier<? extends Item> item(String path) {
        return require(ITEMS_BY_PATH, "item", path);
    }

    public static Supplier<? extends Fluid> flowingFluid(String path) {
        return require(FLOWING_FLUIDS, "flowing fluid", path);
    }

    public static Supplier<? extends Item> fluidBucket(String path) {
        return require(FLUID_BUCKETS, "fluid bucket", path);
    }

    public static Supplier<? extends Fluid> fluid(String path) {
        return require(FLUIDS_BY_PATH, "fluid", path);
    }

    public static Supplier<? extends MobEffect> mobEffect(String path) {
        return require(EFFECTS_BY_PATH, "mob effect", path);
    }

    public static Supplier<? extends EntityType<?>> entityType(String path) {
        return require(ENTITIES_BY_PATH, "entity type", path);
    }

    public static Supplier<? extends BlockEntityType<?>> blockEntityType(String path) {
        return require(BLOCK_ENTITIES_BY_PATH, "block entity type", path);
    }

    private static Block createPlaceholderBlock(String path) {
        Ic2FluidSpec fluid = Ic2FluidSpec.find(path);
        if (fluid != null) return new Ic2FluidBlock(fluid);
        BlockBehaviour.Properties properties = placeholderProperties(path);
        int variantCount = SilverOreVariant.variantCount(path, MANIFEST.stackVariants(path).size());
        if ("te".equals(path)) {
            return new LegacyTeBlock(
                    properties,
                    variantCount,
                    IC2VariantStacks::placementVariantIndex,
                    GeneratorBlockEntity::new,
                    ReactorBlockEntity::new,
                    (pos, state) -> new PlatformReactorPart(blockEntityType(ReactorStructure.path(ReactorStructure.variant(state))).get(), pos, state),
                    EuStorageBlockEntity::new,
                    IC2ContentRegistries::createMachineBlockEntity,
                    IC2ContentRegistries::createFurnaceBlockEntity,
                    IC2VariantStacks::create);
        }
        if ("scaffold".equals(path)) {
            return new com.shipovskijkorp.ic2modernadapter.content.block.PlatformScaffoldBlock(
                    properties, IC2VariantStacks::placementVariantIndex);
        }
        if ("foam".equals(path)) {
            return new com.shipovskijkorp.ic2modernadapter.content.block.PlatformFoamBlock(
                    properties.strength(0.01F, 10.0F).sound(SoundType.WOOL).noOcclusion().noCollission().randomTicks(),
                    IC2VariantStacks::placementVariantIndex);
        }
        if (variantCount > 1) {
            return new PickableLegacyVariantBlock(properties, path, variantCount, IC2VariantStacks::placementVariantIndex);
        }
        return switch (path) {
            case "rubber_wood" -> new RubberWoodBlock(properties.strength(1.0F).sound(SoundType.WOOD).randomTicks());
            case "leaves" -> new RubberLeavesBlock(properties.strength(0.2F).sound(SoundType.GRASS).randomTicks().isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false));
            case "sapling" -> new RubberSaplingBlock(properties.instabreak().noCollission().randomTicks().sound(SoundType.GRASS));
            case "glass" -> new ReinforcedGlassBlock(properties);
            case "fence" -> new FenceBlock(properties);
            case "reinforced_door" -> new PlaceholderDoorBlock(properties);
            case "dynamite" -> new PlaceholderDynamiteBlock(properties);
            default -> new Block(properties);
        };
    }

    private static BlockBehaviour.Properties placeholderProperties(String path) {
        BlockBehaviour.Properties properties = "resource".equals(path)
                ? BlockBehaviour.Properties.of().strength(3.0F).requiresCorrectToolForDrops()
                : BlockBehaviour.Properties.of().strength(1.0F);
        if ("te".equals(path)
                || "leaves".equals(path)
                || "sapling".equals(path)
                || "scaffold".equals(path)
                || "fence".equals(path)
                || "sheet".equals(path)
                || "glass".equals(path)
                || "mining_pipe".equals(path)
                || "reinforced_door".equals(path)
                || "dynamite".equals(path)
                || MANIFEST.registries().fluidPaths().contains(path)) {
            properties.noOcclusion();
        }
        return properties;
    }

    private static BlockEntity createMachineBlockEntity(MachineSpec spec, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        return switch (spec.kind()) {
            case STANDARD -> new MachineBlockEntity(spec, pos, state);
            case METAL_FORMER -> new MetalFormerBlockEntity(pos, state);
            case ORE_WASHING -> new OreWashingPlantBlockEntity(pos, state);
            case THERMAL_CENTRIFUGE -> new ThermalCentrifugeBlockEntity(pos, state);
            case CANNER -> new CannerBlockEntity(pos, state);
            case SOLID_CANNER -> new SolidCannerBlockEntity(pos, state);
        };
    }

    private static BlockEntity createFurnaceBlockEntity(FurnaceSpec spec, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        return switch (spec) {
            case IRON -> new IronFurnaceBlockEntity(pos, state);
            case ELECTRIC -> new ElectricFurnaceBlockEntity(pos, state);
            case INDUCTION -> new InductionFurnaceBlockEntity(pos, state);
        };
    }

    public static net.minecraft.world.item.crafting.RecipeSerializer<?> jetpackAttachmentSerializer() {
        return BuiltInRegistries.RECIPE_SERIALIZER.get(adapterId("jetpack_attachment"));
    }

    public static net.minecraft.world.item.crafting.RecipeSerializer<?> quantumUndyeSerializer() {
        return BuiltInRegistries.RECIPE_SERIALIZER.get(adapterId("quantum_undye"));
    }

    private static Item createElectricArmor(String path) {
        ArmorItem.Type type = path.endsWith("_helmet") || path.equals("nightvision_goggles") ? ArmorItem.Type.HELMET
                : path.endsWith("_leggings") ? ArmorItem.Type.LEGGINGS
                : path.endsWith("_boots") ? ArmorItem.Type.BOOTS : ArmorItem.Type.CHESTPLATE;
        String texture = path.startsWith("nano_") ? "nano" : path.startsWith("quantum_") ? "quantum" : switch (path) {
            case "advanced_batpack" -> "advbatpack";
            case "energy_pack" -> "energypack";
            case "jetpack_electric" -> "jetpack";
            case "nightvision_goggles" -> "nightvision";
            default -> path;
        };
        return new com.shipovskijkorp.ic2modernadapter.content.item.armor.EuElectricArmorItem(path,
                ModernArmorMaterials.electric(texture), type, new Item.Properties().stacksTo(1), IC2VariantStacks::variantKey);
    }

    private static Item createChargingArmor(String path) {
        boolean solar = path.equals("solar_helmet");
        return new com.shipovskijkorp.ic2modernadapter.content.item.armor.EuChargingArmorItem(path,
                ModernArmorMaterials.electric(solar ? "solar" : "rubber"), solar ? ArmorItem.Type.HELMET : ArmorItem.Type.BOOTS,
                new Item.Properties().stacksTo(1), IC2VariantStacks::variantKey);
    }

    private static Item createStandaloneItem(String path) {
        if (ReactorComponent.find(path) != null) return new ReactorComponentItem(path, new Item.Properties());
        if ("upgrade".equals(path)) return new ReactorUpgradeItem(new Item.Properties());
        if ("debug_item".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.EuDebugItem(
                path, new Item.Properties().stacksTo(1), IC2VariantStacks::variantKey);
        if ("wrench".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.tool.ClassicWrenchItem(
                path, new Item.Properties(), IC2VariantStacks::variantKey);
        if ("painter".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.tool.PainterItem(
                path, new Item.Properties(), IC2VariantStacks::variantKey);
        EuElectricItemSpec electric = EuElectricItemSpec.fromItemPath(path);
        if ("electric_wrench".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.tool.ElectricWrenchItem(
                path, new Item.Properties(), IC2VariantStacks::variantKey);
        if (Set.of("drill", "diamond_drill", "iridium_drill", "chainsaw", "electric_hoe", "nano_saber").contains(path))
            return new com.shipovskijkorp.ic2modernadapter.content.item.tool.ElectricMiningToolItem(
                    path, electric, new Item.Properties(), IC2VariantStacks::variantKey);
        if (electric != null && !"electric_treetap".equals(path)) {
            if (electric.isArmor()) {
                return createElectricArmor(path);
            }
            return new EuElectricItem(path, electric, new Item.Properties().stacksTo(electric.stackLimit()), IC2VariantStacks::variantKey);
        }
        if ("solar_helmet".equals(path) || "static_boots".equals(path)) return createChargingArmor(path);
        return switch (path) {
            case "bronze_sword" -> new TranslatedSwordItem(
                    path, BronzeToolMaterial.INSTANCE, 5, -2.4F, new Item.Properties(), IC2VariantStacks::variantKey);
            case "bronze_pickaxe" -> new TranslatedPickaxeItem(
                    path, BronzeToolMaterial.INSTANCE, 1, -2.8F, new Item.Properties(), IC2VariantStacks::variantKey);
            case "bronze_shovel" -> new TranslatedShovelItem(
                    path, BronzeToolMaterial.INSTANCE, 1.5F, -3.0F, new Item.Properties(), IC2VariantStacks::variantKey);
            case "bronze_axe" -> new TranslatedAxeItem(
                    path, BronzeToolMaterial.INSTANCE, 8.0F, -3.1F, new Item.Properties(), IC2VariantStacks::variantKey);
            case "bronze_hoe" -> new TranslatedHoeItem(
                    path, BronzeToolMaterial.INSTANCE, 0, -3.0F, new Item.Properties(), IC2VariantStacks::variantKey);
            case "bronze_helmet" -> new TranslatedArmorItem(
                    path, ModernArmorMaterials.BRONZE.holder(), ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ModernArmorMaterials.BRONZE.durability(ArmorItem.Type.HELMET)),
                    IC2VariantStacks::variantKey);
            case "bronze_chestplate" -> new TranslatedArmorItem(
                    path, ModernArmorMaterials.BRONZE.holder(), ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ModernArmorMaterials.BRONZE.durability(ArmorItem.Type.CHESTPLATE)),
                    IC2VariantStacks::variantKey);
            case "bronze_leggings" -> new TranslatedArmorItem(
                    path, ModernArmorMaterials.BRONZE.holder(), ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ModernArmorMaterials.BRONZE.durability(ArmorItem.Type.LEGGINGS)),
                    IC2VariantStacks::variantKey);
            case "bronze_boots" -> new TranslatedArmorItem(
                    path, ModernArmorMaterials.BRONZE.holder(), ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ModernArmorMaterials.BRONZE.durability(ArmorItem.Type.BOOTS)),
                    IC2VariantStacks::variantKey);
            case "alloy_chestplate" -> new TranslatedArmorItem(
                    path, ModernArmorMaterials.ALLOY.holder(), ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ModernArmorMaterials.ALLOY.durability(ArmorItem.Type.CHESTPLATE)),
                    IC2VariantStacks::variantKey);
            case "hazmat_helmet" -> new HazmatArmorItem(
                    path, ModernArmorMaterials.HAZMAT.holder(), ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ModernArmorMaterials.HAZMAT.durability(ArmorItem.Type.HELMET)),
                    IC2VariantStacks::variantKey);
            case "hazmat_chestplate" -> new HazmatArmorItem(
                    path, ModernArmorMaterials.HAZMAT.holder(), ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ModernArmorMaterials.HAZMAT.durability(ArmorItem.Type.CHESTPLATE)),
                    IC2VariantStacks::variantKey);
            case "hazmat_leggings" -> new HazmatArmorItem(
                    path, ModernArmorMaterials.HAZMAT.holder(), ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ModernArmorMaterials.HAZMAT.durability(ArmorItem.Type.LEGGINGS)),
                    IC2VariantStacks::variantKey);
            case "rubber_boots" -> new HazmatArmorItem(
                    path, ModernArmorMaterials.RUBBER_BOOTS.holder(), ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ModernArmorMaterials.RUBBER_BOOTS.durability(ArmorItem.Type.BOOTS)),
                    IC2VariantStacks::variantKey);
            case "filled_tin_can" -> new com.shipovskijkorp.ic2modernadapter.content.item.FilledTinCanItem(new Item.Properties());
            case "iodine_tablet" -> new IodineTabletItem(
                    path, new Item.Properties(), IC2VariantStacks::variantKey);
            case "nuclear" -> new RadioactiveItem(
                    path, new Item.Properties(), IC2VariantStacks::variantKey);
            case "foam_sprayer" -> new com.shipovskijkorp.ic2modernadapter.content.item.FoamSprayerItem(
                    path, new Item.Properties().stacksTo(1), IC2VariantStacks::variantKey);
            case "treetap" -> new TreetapItem(
                    path, new Item.Properties().durability(TreetapItem.MAX_USES), IC2VariantStacks::variantKey);
            case "electric_treetap" -> new ElectricTreetapItem(
                    path, new Item.Properties().stacksTo(1), IC2VariantStacks::variantKey);
            case "cutter" -> new WireCutterItem(
                    path, new Item.Properties().durability(WireCutterItem.MAX_USES), IC2VariantStacks::variantKey);
            case "containment_box" -> new com.shipovskijkorp.ic2modernadapter.containment.ContainmentBoxItem(
                    path, new Item.Properties().stacksTo(1), IC2VariantStacks::variantKey);
            case "tool_box" -> new ToolBoxItem(
                    path, new Item.Properties().stacksTo(1), IC2VariantStacks::variantKey);
            case "forge_hammer" -> new LegacyCraftingToolItem(
                    path, new Item.Properties().durability(80), IC2VariantStacks::variantKey);
            case "cf_pack", "jetpack" -> new LegacyTranslatedItem(
                    path, new Item.Properties().durability(27), IC2VariantStacks::variantKey);
            case "rsh_condensator" -> new LegacyTranslatedItem(
                    path, new Item.Properties().durability(20_000), IC2VariantStacks::variantKey);
            case "lzh_condensator" -> new LegacyTranslatedItem(
                    path, new Item.Properties().durability(100_000), IC2VariantStacks::variantKey);
            default -> RadioactivitySpec.radioactiveFuelRods().contains(path)
                    ? new RadioactiveItem(path, new Item.Properties(), IC2VariantStacks::variantKey)
                    : new LegacyTranslatedItem(path, new Item.Properties(), IC2VariantStacks::variantKey);
        };
    }

    private static Item createBlockItem(String path, Block block) {
        Item.Properties properties = new Item.Properties();
        if ("reinforced_door".equals(path)) {
            return new LegacyTranslatedDoubleHighBlockItem(
                    path, block, properties, IC2VariantStacks::variantKey);
        }
        return new LegacyTranslatedBlockItem(path, block, properties, IC2VariantStacks::variantKey);
    }

    private static Supplier<? extends Block> requireBlock(String path) {
        return require(BLOCKS_BY_PATH, "block", path);
    }

    private static <T> T require(Map<String, T> entries, String kind, String path) {
        T value = entries.get(path);
        if (value == null) {
            throw new IllegalArgumentException("Unknown IC2 " + kind + " registry path: " + path);
        }
        return value;
    }

    private static void validateCoverage() {
        requireSameKeys("blocks", MANIFEST.registries().blocks(), BLOCKS_BY_PATH.keySet());
        requireSameKeys("items", MANIFEST.registries().runtimeItems(), ITEMS_BY_PATH.keySet());
        requireSameKeys("fluids", MANIFEST.registries().fluidPaths(), FLUIDS_BY_PATH.keySet());
        requireSameKeys("flowing fluids", MANIFEST.registries().fluidPaths(), FLOWING_FLUIDS.keySet());
        requireSameKeys("fluid buckets", MANIFEST.registries().fluidPaths(), FLUID_BUCKETS.keySet());
        requireSameKeys("mob effects", MANIFEST.registries().mobEffects(), EFFECTS_BY_PATH.keySet());
        requireSameKeys("entities", MANIFEST.registries().entities(), ENTITIES_BY_PATH.keySet());
        requireSameKeys("block entities", MANIFEST.registries().blockEntities(), BLOCK_ENTITIES_BY_PATH.keySet());
    }

    private static void requireSameKeys(String kind, Iterable<String> expected, Set<String> actual) {
        Set<String> expectedSet = new java.util.LinkedHashSet<>();
        expected.forEach(expectedSet::add);
        if (!expectedSet.equals(actual)) {
            throw new IllegalStateException("Incomplete IC2 " + kind + " registration: expected "
                    + expectedSet + ", got " + actual);
        }
    }

    private static ResourceLocation adapterId(String path) {
        return ResourceLocation.fromNamespaceAndPath("ic2_modern_adapter", path);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
    }

    private IC2ContentRegistries() {
    }
}
