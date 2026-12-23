package com.shipovskijkorp.ic2modernadapter.registry;

import com.shipovskijkorp.ic2modernadapter.content.NativeContent;
import com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group;
import com.shipovskijkorp.ic2modernadapter.content.block.MachineCarrierBlock;
import com.shipovskijkorp.ic2modernadapter.content.block.ReinforcedGlassBlock;
import com.shipovskijkorp.ic2modernadapter.luminator.AbstractLuminatorBlockEntity;
import com.shipovskijkorp.ic2modernadapter.luminator.LuminatorBlockEntity;
import com.shipovskijkorp.ic2modernadapter.generator.GeneratorBlockEntity;
import com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec;
import com.shipovskijkorp.ic2modernadapter.power.PowerUnitBlockEntity;
import com.shipovskijkorp.ic2modernadapter.reactor.*;
import com.shipovskijkorp.ic2modernadapter.furnace.FurnaceSpec;
import com.shipovskijkorp.ic2modernadapter.furnace.IronFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.furnace.ElectricFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.furnace.InductionFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.MachineBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.CannerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.SolidCannerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.MetalFormerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.BlastFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.OreWashingPlantBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.ThermalCentrifugeBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.MachineSpec;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageBlockEntity;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageSpec;
import com.shipovskijkorp.ic2modernadapter.storage.PersonalSafeBlock;
import com.shipovskijkorp.ic2modernadapter.storage.PersonalSafeBlockEntity;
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
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;

/**
 * NeoForge 1.21.1 registration of the static IC2 2.8.222 content surface.
 *
 * <p>The native {@code ic2ma} registry uses IC2MA content identities. The reference catalogue
 * and import mappings describe the IC2 2.8.222 compatibility target; implementation availability
 * is tracked separately from those identities.</p>
 */
public final class IC2ContentRegistries {
    private static final String NAMESPACE = NativeContent.NAMESPACE;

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
            DeferredRegistry.create(Registries.RECIPE_SERIALIZER, "ic2ma");
    private static final Supplier<RecipeSerializer<?>> JETPACK_ATTACHMENT_SERIALIZER = RECIPE_SERIALIZERS.register("jetpack_attachment",
            () -> new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(com.shipovskijkorp.ic2modernadapter.recipe.ChestArmorJetpackCraft::new));
    private static final Supplier<RecipeSerializer<?>> QUANTUM_UNDYE_SERIALIZER = RECIPE_SERIALIZERS.register("quantum_undye",
            () -> new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(com.shipovskijkorp.ic2modernadapter.recipe.QuantumUndyeRecipe::new));
    private static final Supplier<RecipeSerializer<?>> LEGACY_CRAFTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("legacy_crafting", LegacyCraftingRecipe.Serializer::new);
    private static final Supplier<RecipeSerializer<?>> LEGACY_SMELTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("legacy_smelting", LegacySmeltingRecipe.Serializer::new);

    private static final Map<String, Supplier<? extends Block>> BLOCKS_BY_PATH = new LinkedHashMap<>();
    private static final Map<String, Supplier<? extends Item>> ITEMS_BY_PATH = new LinkedHashMap<>();
    private static final Map<String, Supplier<? extends Fluid>> FLUIDS_BY_PATH = new LinkedHashMap<>();
    private static final Map<String, Supplier<? extends Fluid>> FLOWING_FLUIDS = new LinkedHashMap<>();
    private static final Map<String, Supplier<? extends Item>> FLUID_BUCKETS = new LinkedHashMap<>();
    private static final Map<String, Supplier<? extends MobEffect>> EFFECTS_BY_PATH = new LinkedHashMap<>();
    private static final Map<String, Supplier<? extends EntityType<?>>> ENTITIES_BY_PATH = new LinkedHashMap<>();
    private static final Map<String, Supplier<? extends BlockEntityType<?>>> BLOCK_ENTITIES_BY_PATH =
            new LinkedHashMap<>();

    static {
        for (Ic2FluidSpec spec : Ic2FluidSpec.values()) {
            FLUID_TYPES_BY_PATH.put(spec.path(), FLUID_TYPES.register(spec.path(), () -> PlatformFluid.createType(spec)));
            FLUIDS_BY_PATH.put(spec.path(), FLUIDS.register(spec.path(), () -> new PlatformFluid(spec, true)));
            FLOWING_FLUIDS.put(spec.path(), FLUIDS.register("flowing_" + spec.path(), () -> new PlatformFluid(spec, false)));
            FLUID_BUCKETS.put(spec.path(), ITEMS.register(spec.bucketPath(), () -> new BucketItem(FLUIDS_BY_PATH.get(spec.path()).get(),
                    new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET))));
        }

        for (NativeContent.Entry entry : NativeContent.blocks()) {
            BLOCKS_BY_PATH.put(entry.id(), BLOCKS.register(entry.id(), () -> createContentBlock(entry)));
        }
        for (NativeContent.Entry entry : NativeContent.items()) {
            ITEMS_BY_PATH.put(entry.id(), ITEMS.register(entry.id(), () -> createContentItem(entry)));
        }

        for (String path : NativeContent.EFFECTS) {
            EFFECTS_BY_PATH.put(path, MOB_EFFECTS.register(path, RadiationEffect::new));
        }

        // NeoForge 1.21.1 does not yet have the later DeferredRegister.Entities helper, so use the
        // vanilla entity registry directly. EntityType.Builder#build still takes the string ID on
        // this target.
        for (String path : NativeContent.ENTITIES) {
            ENTITIES_BY_PATH.put(path, ENTITY_TYPES.<EntityType<?>>register(path, () -> path.equals("mining_laser")
                    ? com.shipovskijkorp.ic2modernadapter.laser.MiningToolsPlatform.createLaserType()
                    : com.shipovskijkorp.ic2modernadapter.boat.BoatKind.find(path)!=null || com.shipovskijkorp.ic2modernadapter.explosive.ExplosiveKind.find(path)!=null
                    ? com.shipovskijkorp.ic2modernadapter.boat.VehicleExplosivePlatform.entityType(path)
                    : EntityType.Builder.<Entity>of((type, level) -> null, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .build(NAMESPACE + ":" + path)));
        }

        for (String path : NativeContent.BLOCK_ENTITIES) {
            BLOCK_ENTITIES_BY_PATH.put(path, BLOCK_ENTITY_TYPES.register(path, () -> {
                Block[] validBlocks = entityBlocks(path);
                if ("crop".equals(path)) return BlockEntityType.Builder.of(com.shipovskijkorp.ic2modernadapter.crop.CropPlotEntity::new,validBlocks).build(null);
                if ("crop_harvester".equals(path) || "cropmatron".equals(path)) return BlockEntityType.Builder.of(com.shipovskijkorp.ic2modernadapter.crop.CropMachineEntity::new,validBlocks).build(null);
                if ("itnt".equals(path)) return BlockEntityType.Builder.of(com.shipovskijkorp.ic2modernadapter.explosive.ItntBlockEntity::new,validBlocks).build(null);
                if ("nuke".equals(path)) return BlockEntityType.Builder.of(com.shipovskijkorp.ic2modernadapter.explosive.NukeBlockEntity::new,validBlocks).build(null);
                if ("tesla_coil".equals(path)) {
                    return BlockEntityType.Builder.of(com.shipovskijkorp.ic2modernadapter.tesla.TeslaBlockEntity::new, validBlocks).build(null);
                }
                if ("magnetizer".equals(path)) {
                    return BlockEntityType.Builder.of(com.shipovskijkorp.ic2modernadapter.magnetizer.MagnetizerBlockEntity::new, validBlocks).build(null);
                }
                if (AbstractLuminatorBlockEntity.PATH.equals(path)) {
                    return BlockEntityType.Builder.of(LuminatorBlockEntity::new, validBlocks).build(null);
                }
                if ("nuclear_reactor".equals(path)) {
                    return BlockEntityType.Builder.of(ReactorBlockEntity::new, validBlocks).build(null);
                }
                if (ReactorBlockEntity.isPartPath(path)) {
                    return BlockEntityType.Builder.of((pos, state) -> new PlatformReactorPart(blockEntityType(path).get(), pos, state), validBlocks).build(null);
                }
                if ("generator".equals(path)) {
                    return BlockEntityType.Builder.of(GeneratorBlockEntity::new, validBlocks).build(null);
                }
                if (PowerUnitSpec.find(path) != null) {
                    return BlockEntityType.Builder.of(PowerUnitBlockEntity::new, validBlocks).build(null);
                }
                if (PersonalSafeBlock.PATH.equals(path)) {
                    return BlockEntityType.Builder.of(PersonalSafeBlockEntity::new, validBlocks).build(null);
                }
                if (com.shipovskijkorp.ic2modernadapter.storage.StorageSpec.find(path) != null) {
                    return BlockEntityType.Builder.of((pos, state) -> new com.shipovskijkorp.ic2modernadapter.storage.StorageEntity(com.shipovskijkorp.ic2modernadapter.storage.StorageSpec.find(path), pos, state), validBlocks).build(null);
                }
                EuStorageSpec storage = EuStorageSpec.fromBlockEntityPath(path);
                if (storage != null) {
                    return BlockEntityType.Builder.of(
                            (pos, state) -> new EuStorageBlockEntity(storage, pos, state),
                            validBlocks).build(null);
                }
                MachineSpec machine = MachineSpec.fromBlockEntityPath(path);
                if (machine != null) {
                    return BlockEntityType.Builder.of(
                            (pos, state) -> createMachineBlockEntity(machine, pos, state),
                            validBlocks).build(null);
                }
                FurnaceSpec furnace = FurnaceSpec.fromBlockEntityPath(path);
                if (furnace != null) {
                    return BlockEntityType.Builder.of(
                            (pos, state) -> createFurnaceBlockEntity(furnace, pos, state),
                            validBlocks).build(null);
                }
                if ("cable".equals(path) || "detector_cable".equals(path) || "splitter_cable".equals(path)) {
                    return BlockEntityType.Builder.of(
                            (pos, state) -> new CableBlockEntity(
                                    java.util.Objects.requireNonNull(EuCableVariant.fromBlockState(state)), pos, state),
                            validBlocks).build(null);
                }
                return BlockEntityType.Builder.<BlockEntity>of((pos, state) -> null, validBlocks).build(null);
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

    public static Block[] blockGroup(Group root) {
        return NativeContent.group(root).stream().filter(NativeContent.Entry::block)
                .map(entry -> block(entry.id()).get()).toArray(Block[]::new);
    }
    public static Item[] itemGroup(Group root) {
        return NativeContent.group(root).stream().filter(NativeContent.Entry::item)
                .map(entry -> item(entry.id()).get()).toArray(Item[]::new);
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

    private static Block[] entityBlocks(String path) {
        if (path.equals("cable") || path.equals("detector_cable") || path.equals("splitter_cable")) {
            return NativeContent.group(Group.CABLE).stream().filter(entry ->
                    EuCableVariant.fromContentPath(entry.id()).blockEntityPath().equals(path))
                    .map(entry -> block(entry.id()).get()).toArray(Block[]::new);
        }
        if (path.equals("wall")) return blockGroup(Group.FOAM_WALL);
        var entry = NativeContent.get(path);
        return entry != null && entry.block() ? new Block[]{block(entry.id()).get()} : new Block[0];
    }

    private static Item createContentItem(NativeContent.Entry entry) {
        String path = entry.id();
        if (entry.group() == Group.CABLE) return new CableItem(new Item.Properties(),
                (CableBlock) block(entry.id()).get());
        if (entry.block()) return createBlockItem(path, block(path).get());
        if (entry.group() == Group.NUCLEAR_MATERIAL) return new RadioactiveItem(path, new Item.Properties());
        if (entry.group() == Group.UPGRADE) return new ReactorUpgradeItem(new Item.Properties());
        if (entry.group() == Group.PAINTER) return new com.shipovskijkorp.ic2modernadapter.content.item.tool.PainterItem(path, new Item.Properties());
        if (entry.group() == Group.FLUID_CELL) return new com.shipovskijkorp.ic2modernadapter.content.item.FluidCellItem(new Item.Properties());
        return createStandaloneItem(path);
    }

    private static Block createContentBlock(NativeContent.Entry entry) {
        String path = entry.id();
        if (entry.group() == Group.CABLE) return new CableCarrierBlock(
                BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.WOOL).noOcclusion(),
                EuCableVariant.fromContentPath(entry.id()),
                IC2Stacks::create, CableBlockEntity::new);
        Ic2FluidSpec fluid = Ic2FluidSpec.find(path);
        if (fluid != null) return new Ic2FluidBlock(fluid);
        BlockBehaviour.Properties properties = placeholderProperties(entry);
        if ("crop".equals(path)) return new com.shipovskijkorp.ic2modernadapter.crop.CropPlotBlock(properties.instabreak().noCollission().noOcclusion().sound(SoundType.GRASS).noLootTable());
        var explosive=com.shipovskijkorp.ic2modernadapter.explosive.ExplosiveKind.find(path);
        if(explosive!=null) return new com.shipovskijkorp.ic2modernadapter.explosive.ExplosiveBlock(properties.strength(0F,0F).sound(SoundType.GRASS),explosive);
        if (path.equals("tesla_coil") || path.equals("magnetizer")) properties.strength(2.0F,10.0F).sound(SoundType.METAL);
        if (PersonalSafeBlock.PATH.equals(path)) return new PersonalSafeBlock(properties.sound(SoundType.METAL));
        var portableStorage = com.shipovskijkorp.ic2modernadapter.storage.StorageSpec.find(path);
        if (portableStorage != null) return new com.shipovskijkorp.ic2modernadapter.storage.StorageBlock(
                properties.strength(portableStorage.hardness, portableStorage.resistance)
                        .sound(portableStorage == com.shipovskijkorp.ic2modernadapter.storage.StorageSpec.WOOD_BOX ? SoundType.WOOD : SoundType.METAL),
                portableStorage, (pos, state) -> new com.shipovskijkorp.ic2modernadapter.storage.StorageEntity(portableStorage, pos, state));
        if (PowerUnitSpec.find(path) != null) {
            if (PowerUnitSpec.find(path) == PowerUnitSpec.CREATIVE) properties.strength(-1.0F, 3600000.0F).noLootTable();
            else properties.strength(PowerUnitSpec.find(path)==PowerUnitSpec.MANUAL_KU?5.0F:2.0F, 10.0F);
        }
                if (entry.group() == Group.MACHINE) {
            return new MachineCarrierBlock(
                    properties,
                    path,
                    GeneratorBlockEntity::new,
                    ReactorBlockEntity::new,
                    (pos, state) -> new PlatformReactorPart(blockEntityType(ReactorStructure.kind(state).path()).get(), pos, state),
                    EuStorageBlockEntity::new,
                    IC2ContentRegistries::createMachineBlockEntity,
                    IC2ContentRegistries::createFurnaceBlockEntity);
        }
        if (entry.group() == Group.SCAFFOLD) {
            return new com.shipovskijkorp.ic2modernadapter.content.block.PlatformScaffoldBlock(
                    properties.strength(path.equals("wood_scaffold") ? 0.5F : path.equals("reinforced_wood_scaffold") ? 0.6F : path.equals("iron_scaffold") ? 0.8F : 1.0F,
                            path.equals("wood_scaffold") ? 0.12F : path.equals("reinforced_wood_scaffold") ? 0.24F : path.equals("iron_scaffold") ? 6F : 8F)
                            .sound(path.contains("iron") ? SoundType.METAL : SoundType.WOOD).randomTicks());
        }
        if (entry.group() == Group.FOAM) {
            return new com.shipovskijkorp.ic2modernadapter.content.block.PlatformFoamBlock(
                    properties.strength(0.01F, 10.0F).sound(SoundType.WOOL).noOcclusion().noCollission().randomTicks().isValidSpawn((s, l, p, e) -> false));
        }
        if (path.endsWith("_construction_foam_wall")) properties.strength(3.0F, 30.0F).sound(SoundType.STONE);
        if (path.equals("reactor_vessel")) properties.strength(40.0F, 90.0F).sound(SoundType.METAL);
        if (path.equals("reinforced_stone")) properties.strength(80.0F, 180.0F).sound(SoundType.STONE);
        return switch (path) {
            case "rubber_wood" -> new RubberWoodBlock(properties.strength(1.0F).sound(SoundType.WOOD).randomTicks());
            case "rubber_leaves" -> new RubberLeavesBlock(properties.strength(0.2F).sound(SoundType.GRASS).randomTicks().isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false));
            case "rubber_sapling" -> new RubberSaplingBlock(properties.instabreak().noCollission().randomTicks().sound(SoundType.GRASS));
            case "reinforced_glass" -> new ReinforcedGlassBlock(properties);
            case "iron_fence" -> new com.shipovskijkorp.ic2modernadapter.content.block.IronFenceBlock(properties.strength(5.0F,10.0F).sound(SoundType.METAL));
            case "resin_sheet" -> new com.shipovskijkorp.ic2modernadapter.content.block.ResinSheetBlock(properties.strength(1.6F,0.5F).noCollission());
            case "rubber_sheet" -> new com.shipovskijkorp.ic2modernadapter.content.block.ElasticSheetBlock(properties.strength(0.8F,2.0F).sound(SoundType.WOOL),true);
            case "wool_sheet" -> new com.shipovskijkorp.ic2modernadapter.content.block.ElasticSheetBlock(properties.strength(0.8F,0.8F).sound(SoundType.WOOL).dynamicShape(),false);
            case "reinforced_door" -> new PlaceholderDoorBlock(properties.strength(50.0F,90.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
            case "dynamite" -> new PlaceholderDynamiteBlock(properties);
            default -> new Block(properties);
        };
    }

    private static BlockBehaviour.Properties placeholderProperties(NativeContent.Entry entry) {
        BlockBehaviour.Properties properties = entry.group() == Group.RESOURCE_BLOCK
                ? BlockBehaviour.Properties.of().strength(3.0F).requiresCorrectToolForDrops()
                : BlockBehaviour.Properties.of().strength(1.0F);
        switch (entry.group()) {
            case MACHINE, RUBBER_LEAVES, RUBBER_SAPLING, SCAFFOLD, IRON_FENCE, SHEET,
                    REINFORCED_GLASS, MINING_PIPE, REINFORCED_DOOR, DYNAMITE, FLUID -> properties.noOcclusion();
            default -> { }
        }
        return properties;
    }

    private static BlockEntity createMachineBlockEntity(MachineSpec spec, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        return switch (spec.kind()) {
            case STANDARD -> new MachineBlockEntity(spec, pos, state);
            case RECYCLER -> new com.shipovskijkorp.ic2modernadapter.machine.RecyclerBlockEntity(pos, state);
            case FLUID_BOTTLER -> new com.shipovskijkorp.ic2modernadapter.machine.FluidBottlerBlockEntity(pos, state);
            case METAL_FORMER -> new MetalFormerBlockEntity(pos, state);
            case BLAST_FURNACE -> new BlastFurnaceBlockEntity(pos, state);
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
                ModernArmorMaterials.electric(texture), type, new Item.Properties().stacksTo(1));
    }

    private static Item createChargingArmor(String path) {
        boolean solar = path.equals("solar_helmet");
        return new com.shipovskijkorp.ic2modernadapter.content.item.armor.EuChargingArmorItem(path,
                ModernArmorMaterials.electric(solar ? "solar" : "rubber"), solar ? ArmorItem.Type.HELMET : ArmorItem.Type.BOOTS,
                new Item.Properties().stacksTo(1));
    }

    private static Item createStandaloneItem(String path) {
        if ("crop_stick".equals(path)) return new com.shipovskijkorp.ic2modernadapter.crop.CropStickItem(new Item.Properties());
        if ("crop_seed_bag".equals(path)) return new com.shipovskijkorp.ic2modernadapter.crop.CropSeedItem(new Item.Properties());
        if ("cropnalyzer".equals(path)) return new com.shipovskijkorp.ic2modernadapter.crop.CropAnalyzerItem(new Item.Properties());
        if ("weeding_trowel".equals(path)) return new LegacyTranslatedItem(path, new Item.Properties().stacksTo(1));
        if ("mfsu_upgrade_kit".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.MfsuUpgradeKitItem(new Item.Properties());
        if ("water_sheet".equals(path) || "lava_sheet".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.LiquidSheetItem(path,new Item.Properties());
        if ("resin".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.ResinItem(new Item.Properties());
        if ("single_use_battery".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.SingleUseBatteryItem(new Item.Properties());
        var boat=com.shipovskijkorp.ic2modernadapter.boat.BoatKind.find(path);
        if(boat!=null)return new com.shipovskijkorp.ic2modernadapter.boat.IndustrialBoatItem(boat,new Item.Properties());
        if ("scrap_box".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.ScrapBoxItem(new Item.Properties());
        if ("frequency_transmitter".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.FrequencyTransmitterItem(new Item.Properties());
        if ("coke".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.LegacyTranslatedItem(path, new Item.Properties()) {
            @Override public int getBurnTime(net.minecraft.world.item.ItemStack stack, net.minecraft.world.item.crafting.RecipeType<?> recipeType) { return 3200; }
        };
        var rotor = com.shipovskijkorp.ic2modernadapter.kinetic.RotorSpec.find(path);
        if (rotor != null) return new com.shipovskijkorp.ic2modernadapter.kinetic.RotorItem(rotor, new Item.Properties());
        if ("wind_meter".equals(path)) return new com.shipovskijkorp.ic2modernadapter.kinetic.WindMeterItem(new Item.Properties());
        if (ReactorComponent.find(path) != null) return new ReactorComponentItem(path, new Item.Properties());
        if ("debug_item".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.EuDebugItem(
                path, new Item.Properties().stacksTo(1));
        if ("wrench_new".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.tool.NewWrenchItem(
                new Item.Properties());
        if ("wrench".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.tool.ClassicWrenchItem(
                path, new Item.Properties());
        if ("painter".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.tool.PainterItem(
                path, new Item.Properties());
        EuElectricItemSpec electric = EuElectricItemSpec.fromItemPath(path);
        if (electric == EuElectricItemSpec.MINING_LASER) return new com.shipovskijkorp.ic2modernadapter.laser.MiningLaserItem(path, new Item.Properties());
        if (electric == EuElectricItemSpec.SCANNER || electric == EuElectricItemSpec.ADVANCED_SCANNER)
            return new com.shipovskijkorp.ic2modernadapter.scanner.OreScannerItem(path, electric, new Item.Properties());
        if ("electric_wrench".equals(path)) return new com.shipovskijkorp.ic2modernadapter.content.item.tool.ElectricWrenchItem(
                path, new Item.Properties());
        if (Set.of("drill", "diamond_drill", "iridium_drill", "chainsaw", "electric_hoe", "nano_saber").contains(path))
            return new com.shipovskijkorp.ic2modernadapter.content.item.tool.ElectricMiningToolItem(
                    path, electric, new Item.Properties());
        if (electric != null && !"electric_treetap".equals(path)) {
            if (electric.isArmor()) {
                return createElectricArmor(path);
            }
            return new EuElectricItem(path, electric, new Item.Properties().stacksTo(electric.stackLimit()));
        }
        if ("solar_helmet".equals(path) || "static_boots".equals(path)) return createChargingArmor(path);
        return switch (path) {
            case "bronze_sword" -> new TranslatedSwordItem(
                    path, BronzeToolMaterial.INSTANCE, 5, -2.4F, new Item.Properties());
            case "bronze_pickaxe" -> new TranslatedPickaxeItem(
                    path, BronzeToolMaterial.INSTANCE, 1, -2.8F, new Item.Properties());
            case "bronze_shovel" -> new TranslatedShovelItem(
                    path, BronzeToolMaterial.INSTANCE, 1.5F, -3.0F, new Item.Properties());
            case "bronze_axe" -> new TranslatedAxeItem(
                    path, BronzeToolMaterial.INSTANCE, 8.0F, -3.1F, new Item.Properties());
            case "bronze_hoe" -> new TranslatedHoeItem(
                    path, BronzeToolMaterial.INSTANCE, 0, -3.0F, new Item.Properties());
            case "bronze_helmet" -> new TranslatedArmorItem(
                    path, ModernArmorMaterials.BRONZE.holder(), ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ModernArmorMaterials.BRONZE.durability(ArmorItem.Type.HELMET)));
            case "bronze_chestplate" -> new TranslatedArmorItem(
                    path, ModernArmorMaterials.BRONZE.holder(), ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ModernArmorMaterials.BRONZE.durability(ArmorItem.Type.CHESTPLATE)));
            case "bronze_leggings" -> new TranslatedArmorItem(
                    path, ModernArmorMaterials.BRONZE.holder(), ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ModernArmorMaterials.BRONZE.durability(ArmorItem.Type.LEGGINGS)));
            case "bronze_boots" -> new TranslatedArmorItem(
                    path, ModernArmorMaterials.BRONZE.holder(), ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ModernArmorMaterials.BRONZE.durability(ArmorItem.Type.BOOTS)));
            case "alloy_chestplate" -> new TranslatedArmorItem(
                    path, ModernArmorMaterials.ALLOY.holder(), ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ModernArmorMaterials.ALLOY.durability(ArmorItem.Type.CHESTPLATE)));
            case "hazmat_helmet" -> new HazmatArmorItem(
                    path, ModernArmorMaterials.HAZMAT.holder(), ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ModernArmorMaterials.HAZMAT.durability(ArmorItem.Type.HELMET)));
            case "hazmat_chestplate" -> new HazmatArmorItem(
                    path, ModernArmorMaterials.HAZMAT.holder(), ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ModernArmorMaterials.HAZMAT.durability(ArmorItem.Type.CHESTPLATE)));
            case "hazmat_leggings" -> new HazmatArmorItem(
                    path, ModernArmorMaterials.HAZMAT.holder(), ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ModernArmorMaterials.HAZMAT.durability(ArmorItem.Type.LEGGINGS)));
            case "rubber_boots" -> new HazmatArmorItem(
                    path, ModernArmorMaterials.RUBBER_BOOTS.holder(), ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ModernArmorMaterials.RUBBER_BOOTS.durability(ArmorItem.Type.BOOTS)));
            case "filled_tin_can" -> new com.shipovskijkorp.ic2modernadapter.content.item.FilledTinCanItem(new Item.Properties());
            case "iodine_tablet" -> new IodineTabletItem(
                    path, new Item.Properties());
            case "foam_sprayer" -> new com.shipovskijkorp.ic2modernadapter.content.item.FoamSprayerItem(
                    path, new Item.Properties().stacksTo(1));
            case "treetap" -> new TreetapItem(
                    path, new Item.Properties().durability(TreetapItem.MAX_USES));
            case "electric_treetap" -> new ElectricTreetapItem(
                    path, new Item.Properties().stacksTo(1));
            case "cutter" -> new WireCutterItem(
                    path, new Item.Properties().durability(WireCutterItem.MAX_USES));
            case "containment_box" -> new com.shipovskijkorp.ic2modernadapter.containment.ContainmentBoxItem(
                    path, new Item.Properties().stacksTo(1));
            case "tool_box" -> new ToolBoxItem(
                    path, new Item.Properties().stacksTo(1));
            case "forge_hammer" -> new LegacyCraftingToolItem(
                    path, new Item.Properties().durability(80));
            case "jetpack" -> new com.shipovskijkorp.ic2modernadapter.content.item.armor.FluidJetpackItem(new Item.Properties());
            case "cf_pack" -> new com.shipovskijkorp.ic2modernadapter.content.item.armor.FoamPackItem(new Item.Properties());
            case "rsh_condensator" -> new LegacyTranslatedItem(
                    path, new Item.Properties().durability(20_000));
            case "lzh_condensator" -> new LegacyTranslatedItem(
                    path, new Item.Properties().durability(100_000));
            default -> RadioactivitySpec.radioactiveFuelRods().contains(path)
                    ? new RadioactiveItem(path, new Item.Properties())
                    : new LegacyTranslatedItem(path, new Item.Properties());
        };
    }

    private static Item createBlockItem(String path, Block block) {
        Item.Properties properties = new Item.Properties();
        if ("steel_storage_box".equals(path) || "nuke".equals(path) || PersonalSafeBlock.PATH.equals(path)) properties.rarity(net.minecraft.world.item.Rarity.UNCOMMON);
        if ("iridium_storage_box".equals(path)) properties.rarity(net.minecraft.world.item.Rarity.EPIC);
        if ("reinforced_door".equals(path)) {
            return new LegacyTranslatedDoubleHighBlockItem(
                    path, block, properties.stacksTo(8));
        }
        return new LegacyTranslatedBlockItem(path, block, properties);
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
        requireSameKeys("blocks", NativeContent.blocks().stream().map(NativeContent.Entry::id).toList(), BLOCKS_BY_PATH.keySet());
        requireSameKeys("items", NativeContent.items().stream().map(NativeContent.Entry::id).toList(), ITEMS_BY_PATH.keySet());
        requireSameKeys("fluids", NativeContent.FLUIDS, FLUIDS_BY_PATH.keySet());
        requireSameKeys("flowing fluids", NativeContent.FLUIDS, FLOWING_FLUIDS.keySet());
        requireSameKeys("fluid buckets", NativeContent.FLUIDS, FLUID_BUCKETS.keySet());
        requireSameKeys("mob effects", NativeContent.EFFECTS, EFFECTS_BY_PATH.keySet());
        requireSameKeys("entities", NativeContent.ENTITIES, ENTITIES_BY_PATH.keySet());
        requireSameKeys("block entities", NativeContent.BLOCK_ENTITIES, BLOCK_ENTITIES_BY_PATH.keySet());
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
