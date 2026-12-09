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
import com.shipovskijkorp.ic2modernadapter.platform.registry.DeferredRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidType;
import com.shipovskijkorp.ic2modernadapter.fluid.PlatformFluid;
import com.shipovskijkorp.ic2modernadapter.fluid.Ic2FluidSpec;
import com.shipovskijkorp.ic2modernadapter.fluid.Ic2FluidBlock;
import com.shipovskijkorp.ic2modernadapter.fluid.Ic2WorldFluid;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;

/**
 * NeoForge 1.21.1 registration of the static IC2 2.8.222 content surface.
 *
 * <p>The original registry surface remains stable under the {@code ic2} namespace. Most entries
 * are still identity placeholders, while completed subtypes (Generator and electric storage blocks) attach
 * their real behavior without changing the original registry IDs.</p>
 */
public final class IC2ContentRegistries {
    private static final OriginalContentManifest MANIFEST = OriginalContentManifest.get();
    private static final String NAMESPACE = MANIFEST.namespace();

    private static final DeferredRegistry<Block> BLOCKS = DeferredRegistry.create(Registries.BLOCK, NAMESPACE);
    private static final DeferredRegistry<Item> ITEMS = DeferredRegistry.create(Registries.ITEM, NAMESPACE);
    private static final DeferredRegistry<FluidType> FLUID_TYPES = DeferredRegistry.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.FLUID_TYPES, NAMESPACE);
    private static final Map<String, Supplier<? extends FluidType>> FLUID_TYPES_BY_PATH = new LinkedHashMap<>();
    private static final DeferredRegistry<Fluid> FLUIDS =
            DeferredRegistry.create(Registries.FLUID, NAMESPACE);
    private static final DeferredRegistry<MobEffect> MOB_EFFECTS =
            DeferredRegistry.create(Registries.MOB_EFFECT, NAMESPACE);
    private static final DeferredRegistry<EntityType<?>> ENTITY_TYPES =
            DeferredRegistry.create(Registries.ENTITY_TYPE, NAMESPACE);
    private static final DeferredRegistry<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegistry.create(Registries.BLOCK_ENTITY_TYPE, NAMESPACE);
    private static final DeferredRegistry<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegistry.create(Registries.RECIPE_SERIALIZER, "ic2_modern_adapter");
    private static final Supplier<RecipeSerializer<?>> JETPACK_ATTACHMENT_SERIALIZER = RECIPE_SERIALIZERS.register("jetpack_attachment",
            () -> new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(com.shipovskijkorp.ic2modernadapter.recipe.JetpackAttachmentRecipe::new));
    private static final Supplier<RecipeSerializer<?>> QUANTUM_UNDYE_SERIALIZER = RECIPE_SERIALIZERS.register("quantum_undye",
            () -> new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(com.shipovskijkorp.ic2modernadapter.recipe.QuantumUndyeRecipe::new));
    private static final Supplier<RecipeSerializer<?>> LEGACY_CRAFTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("legacy_crafting", LegacyCraftingRecipe.Serializer::new);
    private static final Supplier<RecipeSerializer<?>> LEGACY_SMELTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("legacy_smelting", LegacySmeltingRecipe.Serializer::new);

    /** Internal modern carrier block for the original standalone ic2:cable item. */
    private static final Supplier<CableBlock> CABLE_BLOCK = BLOCKS.register("cable", () -> new CableCarrierBlock(
            BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.WOOL).noOcclusion(),
            IC2VariantStacks::variantKey,
            IC2VariantStacks::create,
            CableBlockEntity::new));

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

    static {
        for (Ic2FluidSpec spec : Ic2FluidSpec.values()) {
            FLUID_TYPES_BY_PATH.put(spec.path(), FLUID_TYPES.register(spec.path(), () -> PlatformFluid.createType(spec)));
            FLUIDS_BY_PATH.put(spec.path(), FLUIDS.register(spec.path(), () -> new PlatformFluid(spec, true)));
            FLOWING_FLUIDS.put(spec.path(), FLUIDS.register("flowing_" + spec.path(), () -> new PlatformFluid(spec, false)));
            FLUID_BUCKETS.put(spec.path(), ITEMS.register(spec.bucketPath(), () -> new BucketItem(FLUIDS_BY_PATH.get(spec.path()).get(),
                    new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET))));
        }

        for (String path : MANIFEST.registries().blocks()) {
            BLOCKS_BY_PATH.put(path, BLOCKS.register(path, () -> createPlaceholderBlock(path)));
        }

        for (String path : MANIFEST.registries().runtimeItems()) {
            Supplier<? extends Item> item;
            if ("cable".equals(path)) {
                item = ITEMS.register(path, () -> new CableItem(
                        new Item.Properties(), CABLE_BLOCK.get(), IC2VariantStacks::variantKey));
            } else if (BLOCK_ITEM_PATHS.contains(path) || "dynamite".equals(path)) {
                Supplier<? extends Block> block = requireBlock(path);
                item = ITEMS.register(path, () -> createBlockItem(path, block.get()));
            } else {
                item = ITEMS.register(path, () -> createStandaloneItem(path));
            }
            ITEMS_BY_PATH.put(path, item);
        }


        for (String path : MANIFEST.registries().mobEffects()) {
            EFFECTS_BY_PATH.put(path, MOB_EFFECTS.register(path, RadiationEffect::new));
        }

        // NeoForge 1.21.1 does not yet have the later DeferredRegister.Entities helper, so use the
        // vanilla entity registry directly. EntityType.Builder#build still takes the string ID on
        // this target.
        for (String path : MANIFEST.registries().entities()) {
            ENTITIES_BY_PATH.put(path, ENTITY_TYPES.register(path, () -> EntityType.Builder
                    .<Entity>of((type, level) -> null, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .build(NAMESPACE + ":" + path)));
        }

        Supplier<? extends Block> teBlock = requireBlock("te");
        for (String path : MANIFEST.registries().blockEntities()) {
            BLOCK_ENTITIES_BY_PATH.put(path, BLOCK_ENTITY_TYPES.register(path, () -> {
                if (AbstractLuminatorBlockEntity.PATH.equals(path)) {
                    return BlockEntityType.Builder.of(LuminatorBlockEntity::new, teBlock.get()).build(null);
                }
                if ("nuclear_reactor".equals(path)) {
                    return BlockEntityType.Builder.of(ReactorBlockEntity::new, teBlock.get()).build(null);
                }
                if (ReactorBlockEntity.isPartPath(path)) {
                    return BlockEntityType.Builder.of((pos, state) -> new PlatformReactorPart(blockEntityType(path).get(), pos, state), teBlock.get()).build(null);
                }
                if ("generator".equals(path)) {
                    return BlockEntityType.Builder.of(GeneratorBlockEntity::new, teBlock.get()).build(null);
                }
                EuStorageSpec storage = EuStorageSpec.fromBlockEntityPath(path);
                if (storage != null) {
                    return BlockEntityType.Builder.of(
                            (pos, state) -> new EuStorageBlockEntity(storage, pos, state),
                            teBlock.get()).build(null);
                }
                MachineSpec machine = MachineSpec.fromBlockEntityPath(path);
                if (machine != null) {
                    return BlockEntityType.Builder.of(
                            (pos, state) -> createMachineBlockEntity(machine, pos, state),
                            teBlock.get()).build(null);
                }
                FurnaceSpec furnace = FurnaceSpec.fromBlockEntityPath(path);
                if (furnace != null) {
                    return BlockEntityType.Builder.of(
                            (pos, state) -> createFurnaceBlockEntity(furnace, pos, state),
                            teBlock.get()).build(null);
                }
                if ("cable".equals(path) || "detector_cable".equals(path) || "splitter_cable".equals(path)) {
                    return BlockEntityType.Builder.of(
                            (pos, state) -> new CableBlockEntity(
                                    java.util.Objects.requireNonNull(EuCableVariant.fromBlockState(state)), pos, state),
                            CABLE_BLOCK.get()).build(null);
                }
                return BlockEntityType.Builder.<BlockEntity>of((pos, state) -> null, teBlock.get()).build(null);
            }));
        }

        validateCoverage();
    }

    public static void register(RegistryBinder binder) {
        BLOCKS.bind(binder);
        ITEMS.bind(binder);
        FLUID_TYPES.bind(binder);
        FLUIDS.bind(binder);
        MOB_EFFECTS.bind(binder);
        ENTITY_TYPES.bind(binder);
        BLOCK_ENTITY_TYPES.bind(binder);
        RECIPE_SERIALIZERS.bind(binder);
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
    public static Supplier<? extends FluidType> fluidType(String path) {
        return require(FLUID_TYPES_BY_PATH, "fluid type", path);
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
        return JETPACK_ATTACHMENT_SERIALIZER.get();
    }

    public static net.minecraft.world.item.crafting.RecipeSerializer<?> quantumUndyeSerializer() {
        return QUANTUM_UNDYE_SERIALIZER.get();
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

    private IC2ContentRegistries() {
    }
}
