package com.shipovskijkorp.ic2modernadapter.content.block;

import com.shipovskijkorp.ic2modernadapter.reactor.*;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.NewWrenchItem;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.WrenchAction;
import com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec;
import com.shipovskijkorp.ic2modernadapter.power.PowerUnitBlockEntity;
import com.shipovskijkorp.ic2modernadapter.power.PowerUnitBlockEntityBase;
import com.shipovskijkorp.ic2modernadapter.luminator.AbstractLuminatorBlockEntity;
import com.shipovskijkorp.ic2modernadapter.luminator.LuminatorBlockEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import com.shipovskijkorp.ic2modernadapter.energy.storage.AbstractEuStorageBlockEntity;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageSpec;
import com.shipovskijkorp.ic2modernadapter.generator.GeneratorBlockEntityBase;
import com.shipovskijkorp.ic2modernadapter.furnace.FurnaceSpec;
import com.shipovskijkorp.ic2modernadapter.furnace.AbstractIronFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.furnace.AbstractInductionFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.furnace.AbstractElectricFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.AbstractStandardMachineBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.AbstractBlastFurnaceBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.AbstractCannerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.AbstractSolidCannerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.AbstractMetalFormerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.AbstractOreWashingPlantBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.AbstractThermalCentrifugeBlockEntity;
import com.shipovskijkorp.ic2modernadapter.machine.MachineSpec;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;

/** Machine block implementation shared by independent IC2MA block IDs. */
public final class MachineCarrierBlock extends MachineFacingBlock implements EntityBlock {
    @FunctionalInterface
    public interface StorageFactory {
        BlockEntity create(EuStorageSpec spec, BlockPos pos, BlockState state);
    }

    @FunctionalInterface
    public interface MachineFactory {
        BlockEntity create(MachineSpec spec, BlockPos pos, BlockState state);
    }

    @FunctionalInterface
    public interface FurnaceFactory {
        BlockEntity create(FurnaceSpec spec, BlockPos pos, BlockState state);
    }

    private final BiFunction<BlockPos, BlockState, ? extends BlockEntity> generatorFactory;
    private final BiFunction<BlockPos, BlockState, ? extends BlockEntity> reactorFactory;
    private final BiFunction<BlockPos, BlockState, ? extends BlockEntity> reactorPartFactory;
    private final StorageFactory storageFactory;
    private final MachineFactory machineFactory;
    private final FurnaceFactory furnaceFactory;

    public MachineCarrierBlock(
            Properties properties,
            String contentPath,
            BiFunction<BlockPos, BlockState, ? extends BlockEntity> generatorFactory,
            BiFunction<BlockPos, BlockState, ? extends BlockEntity> reactorFactory,
            BiFunction<BlockPos, BlockState, ? extends BlockEntity> reactorPartFactory,
            StorageFactory storageFactory,
            MachineFactory machineFactory,
            FurnaceFactory furnaceFactory) {
        super(machineProperties(properties, contentPath), contentPath);
        this.generatorFactory = generatorFactory;
        this.reactorFactory = reactorFactory;
        this.reactorPartFactory = reactorPartFactory;
        this.storageFactory = storageFactory;
        this.machineFactory = machineFactory;
        this.furnaceFactory = furnaceFactory;
    }

    private static Properties machineProperties(Properties properties, String contentPath) {
        if (AbstractBlastFurnaceBlockEntity.PATH.equals(contentPath)) properties.strength(2.0F, 10.0F).sound(SoundType.METAL);
        return properties.lightLevel(state -> "luminator".equals(contentPath) && state.getValue(ACTIVE) ? 15 : 0);
    }

    public static boolean isGenerator(BlockState state) {
        return "generator".equals(path(state));
    }

    public static boolean isEuStorage(BlockState state) {
        return EuStorageSpec.isStorage(state);
    }

    public static boolean isStandardMachine(BlockState state) {
        MachineSpec machine = MachineSpec.fromBlockState(state);
        return machine != null && machine.kind() == MachineSpec.Kind.STANDARD;
    }

    public static boolean isMetalFormer(BlockState state) {
        return MachineSpec.fromBlockState(state) == MachineSpec.METAL_FORMER;
    }

    public static boolean isOreWashingPlant(BlockState state) {
        return MachineSpec.fromBlockState(state) == MachineSpec.ORE_WASHING_PLANT;
    }

    public static boolean isImplementedFurnace(BlockState state) {
        return FurnaceSpec.fromBlockState(state) != null;
    }

    @Override
    public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
            net.minecraft.world.phys.shapes.CollisionContext context) {
        if (AbstractLuminatorBlockEntity.isLuminator(state)) return AbstractLuminatorBlockEntity.shape(state.getValue(FACING));
        EuStorageSpec spec = EuStorageSpec.fromBlockState(state);
        return spec != null && spec.isChargepad() ? box(0, 0, 0, 16, 15, 16) : super.getShape(state, level, pos, context);
    }

    @Override
    public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            net.minecraft.world.phys.shapes.CollisionContext context) {
        if (AbstractLuminatorBlockEntity.isLuminator(state)) return AbstractLuminatorBlockEntity.shape(state.getValue(FACING));
        EuStorageSpec spec = EuStorageSpec.fromBlockState(state);
        return spec != null && spec.isChargepad() ? box(0, 0, 0, 16, 15, 16) : super.getCollisionShape(state, level, pos, context);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        PowerUnitSpec power = PowerUnitSpec.from(state);
        if (NewWrenchItem.safelyHarvests(state,
                params.getOptionalParameter(LootContextParams.TOOL))) {
            return List.of(WrenchAction.machineDrop(state,
                    params.getOptionalParameter(LootContextParams.BLOCK_ENTITY)));
        }
        if (power != null) return switch (power) {
            case CREATIVE -> List.of();
            case GEO, SEMIFLUID, RT, SOLAR, WIND, KINETIC_EU -> List.of(IC2Stacks.create("generator"));
            case MV, HV, EV, CONDENSER, LIQUID_EXCHANGER -> List.of(IC2Stacks.create("machine_casing"));
            default -> List.of(new ItemStack(this));
        };
        if (com.shipovskijkorp.ic2modernadapter.crop.CropMachineEntityBase.isCropMachine(state)) return List.of(IC2Stacks.create("machine_casing"));
        if (AbstractBlastFurnaceBlockEntity.PATH.equals(path(state))
                || com.shipovskijkorp.ic2modernadapter.tesla.AbstractTeslaBlockEntity.isTesla(state)) return List.of(IC2Stacks.create("machine_casing"));
        if (AbstractLuminatorBlockEntity.isLuminator(state) || "magnetizer".equals(path(state)) || ReactorStructure.isCore(state)
                || ReactorStructure.isPart(state) || isGenerator(state)
                || EuStorageSpec.fromBlockState(state) != null || MachineSpec.fromBlockState(state) != null
                || FurnaceSpec.fromBlockState(state) != null) {
            return List.of(new ItemStack(this));
        }
        return super.getDrops(state, params);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide()) {
            return;
        }
        EuStorageSpec storageSpec = EuStorageSpec.fromBlockState(state);
        if (storageSpec == null) {
            return;
        }
        long stored = Math.min(storageSpec.capacityEu(), IC2Stacks.blockEntityEnergy(stack));
        if (stored <= 0L) {
            return;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof AbstractEuStorageBlockEntity storage) {
            storage.setStoredEnergyFromItem(stored);
        }
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (com.shipovskijkorp.ic2modernadapter.crop.CropMachineEntityBase.isCropMachine(state)) return new com.shipovskijkorp.ic2modernadapter.crop.CropMachineEntity(pos,state);
        if (PowerUnitSpec.from(state) != null) return new PowerUnitBlockEntity(pos, state);
        if (AbstractLuminatorBlockEntity.isLuminator(state)) return new LuminatorBlockEntity(pos, state);
        if (com.shipovskijkorp.ic2modernadapter.tesla.AbstractTeslaBlockEntity.isTesla(state))
            return new com.shipovskijkorp.ic2modernadapter.tesla.TeslaBlockEntity(pos,state);
        if (com.shipovskijkorp.ic2modernadapter.magnetizer.AbstractMagnetizerBlockEntity.isMagnetizer(state))
            return new com.shipovskijkorp.ic2modernadapter.magnetizer.MagnetizerBlockEntity(pos,state);
        if (ReactorStructure.isCore(state)) return reactorFactory.apply(pos, state);
        if (ReactorStructure.isPart(state)) return reactorPartFactory.apply(pos, state);
        if (isGenerator(state)) {
            return generatorFactory.apply(pos, state);
        }
        EuStorageSpec storage = EuStorageSpec.fromBlockState(state);
        if (storage != null) {
            return storageFactory.create(storage, pos, state);
        }
        MachineSpec machine = MachineSpec.fromBlockState(state);
        if (machine != null) {
            return machineFactory.create(machine, pos, state);
        }
        FurnaceSpec furnace = FurnaceSpec.fromBlockState(state);
        return furnace == null ? null : furnaceFactory.create(furnace, pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            EuStorageSpec storage=EuStorageSpec.fromBlockState(state);
            if(storage!=null&&storage.isChargepad())return (tickLevel,pos,tickState,entity)->{
                if(tickState.getValue(ACTIVE))com.shipovskijkorp.ic2modernadapter.particle.ChargepadParticles.tick(tickLevel,pos);
            };
            return null;
        }
        if (com.shipovskijkorp.ic2modernadapter.crop.CropMachineEntityBase.isCropMachine(state)) return (world,pos,current,be) -> {if(be instanceof com.shipovskijkorp.ic2modernadapter.crop.CropMachineEntityBase machine) machine.serverTick();};
        if (AbstractLuminatorBlockEntity.isLuminator(state)) {
            return (tickLevel, pos, tickState, entity) -> {
                if (entity instanceof AbstractLuminatorBlockEntity lamp) lamp.serverTick();
            };
        }
        if (com.shipovskijkorp.ic2modernadapter.tesla.AbstractTeslaBlockEntity.isTesla(state)) {
            return (tickLevel,pos,tickState,entity) -> {
                if (entity instanceof com.shipovskijkorp.ic2modernadapter.tesla.AbstractTeslaBlockEntity tesla) tesla.serverTick();
            };
        }
        if (com.shipovskijkorp.ic2modernadapter.magnetizer.AbstractMagnetizerBlockEntity.isMagnetizer(state)) {
            return (tickLevel,pos,tickState,entity) -> {
                if (entity instanceof com.shipovskijkorp.ic2modernadapter.magnetizer.AbstractMagnetizerBlockEntity machine) machine.serverTick();
            };
        }
        if (ReactorStructure.isCore(state) || ReactorStructure.isPart(state)) {
            return (tickLevel, pos, tickState, entity) -> {
                if (entity instanceof ReactorBlockEntityBase reactor) reactor.serverTick();
                else if (entity instanceof ReactorPartBlockEntity part) part.serverTick();
            };
        }
        if (PowerUnitSpec.from(state) != null) {
            return (tickLevel, pos, tickState, entity) -> {
                if (entity instanceof PowerUnitBlockEntityBase power) power.serverTick();
            };
        }
        if (isGenerator(state)) {
            return (tickLevel, pos, tickState, blockEntity) -> {
                if (blockEntity instanceof GeneratorBlockEntityBase generator) {
                    generator.serverTick();
                }
            };
        }
        if (isEuStorage(state)) {
            return (tickLevel, pos, tickState, blockEntity) -> {
                if (blockEntity instanceof AbstractEuStorageBlockEntity storage) {
                    storage.serverTick();
                }
            };
        }
        MachineSpec machineSpec = MachineSpec.fromBlockState(state);
        if (machineSpec != null) {
            return (tickLevel, pos, tickState, blockEntity) -> {
                if (blockEntity instanceof com.shipovskijkorp.ic2modernadapter.machine.AbstractContainerProcessingMachine machine) {
                    machine.serverTick();
                } else if (blockEntity instanceof AbstractStandardMachineBlockEntity machine) {
                    machine.serverTick();
                } else if (blockEntity instanceof AbstractMetalFormerBlockEntity metalFormer) {
                    metalFormer.serverTick();
                } else if (blockEntity instanceof AbstractOreWashingPlantBlockEntity oreWasher) {
                    oreWasher.serverTick();
                } else if (blockEntity instanceof AbstractThermalCentrifugeBlockEntity centrifuge) {
                    centrifuge.serverTick();
                } else if (blockEntity instanceof AbstractBlastFurnaceBlockEntity blastFurnace) {
                    blastFurnace.serverTick();
                } else if (blockEntity instanceof AbstractCannerBlockEntity canner) {
                    canner.serverTick();
                } else if (blockEntity instanceof AbstractSolidCannerBlockEntity solidCanner) {
                    solidCanner.serverTick();
                }
            };
        }
        if (isImplementedFurnace(state)) {
            return (tickLevel, pos, tickState, blockEntity) -> {
                if (blockEntity instanceof AbstractIronFurnaceBlockEntity furnace) {
                    furnace.serverTick();
                } else if (blockEntity instanceof AbstractElectricFurnaceBlockEntity furnace) {
                    furnace.serverTick();
                } else if (blockEntity instanceof AbstractInductionFurnaceBlockEntity furnace) {
                    furnace.serverTick();
                }
            };
        }
        return null;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!newState.is(this) && !level.isClientSide() && level.getBlockEntity(pos) instanceof com.shipovskijkorp.ic2modernadapter.crop.CropMachineEntityBase cropMachine) Containers.dropContents(level,pos,cropMachine);
        if (!newState.is(this) && PowerUnitSpec.from(state) != null && !level.isClientSide()
                && level.getBlockEntity(pos) instanceof PowerUnitBlockEntityBase power) {
            Containers.dropContents(level, pos, power);
        }
        if ("magnetizer".equals(path(state)) && (!newState.is(this) || !"magnetizer".equals(path(newState)))
                && !level.isClientSide() && level.getBlockEntity(pos) instanceof com.shipovskijkorp.ic2modernadapter.magnetizer.AbstractMagnetizerBlockEntity magnetizer) {
            Containers.dropContents(level, pos, magnetizer);
        }
        boolean removePort = ReactorStructure.kind(state) == ReactorStructure.Kind.FLUID_PORT && (!newState.is(this) || ReactorStructure.kind(newState) != ReactorStructure.Kind.FLUID_PORT);
        if (removePort && !level.isClientSide() && level.getBlockEntity(pos) instanceof ReactorPartBlockEntity part) Containers.dropContents(level, pos, part.upgrades());
        boolean removeReactor = ReactorStructure.isCore(state) && (!newState.is(this) || !ReactorStructure.isCore(newState));
        boolean removeGenerator = isGenerator(state) && (!newState.is(this) || !isGenerator(newState));
        EuStorageSpec oldStorage = EuStorageSpec.fromBlockState(state);
        EuStorageSpec newStorage = newState.is(this) ? EuStorageSpec.fromBlockState(newState) : null;
        boolean removeStorage = oldStorage != null && oldStorage != newStorage;
        MachineSpec oldMachine = MachineSpec.fromBlockState(state);
        MachineSpec newMachine = newState.is(this) ? MachineSpec.fromBlockState(newState) : null;
        boolean removeMachine = oldMachine != null && oldMachine != newMachine;
        FurnaceSpec oldFurnace = FurnaceSpec.fromBlockState(state);
        FurnaceSpec newFurnace = newState.is(this) ? FurnaceSpec.fromBlockState(newState) : null;
        boolean removeFurnace = oldFurnace != null && oldFurnace != newFurnace;

        if ((removeReactor || removeGenerator || removeStorage || removeMachine || removeFurnace) && !level.isClientSide()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof ReactorBlockEntityBase reactor) {
                Containers.dropContents(level, pos, reactor);
            } else if (blockEntity instanceof GeneratorBlockEntityBase generator) {
                Containers.dropContents(level, pos, generator);
            } else if (blockEntity instanceof AbstractEuStorageBlockEntity storage) {
                Containers.dropContents(level, pos, storage);
            } else if (blockEntity instanceof com.shipovskijkorp.ic2modernadapter.machine.AbstractContainerProcessingMachine machine) {
                Containers.dropContents(level, pos, machine);
            } else if (blockEntity instanceof AbstractStandardMachineBlockEntity machine) {
                Containers.dropContents(level, pos, machine);
            } else if (blockEntity instanceof AbstractMetalFormerBlockEntity metalFormer) {
                Containers.dropContents(level, pos, metalFormer);
            } else if (blockEntity instanceof AbstractOreWashingPlantBlockEntity oreWasher) {
                Containers.dropContents(level, pos, oreWasher);
            } else if (blockEntity instanceof AbstractThermalCentrifugeBlockEntity centrifuge) {
                Containers.dropContents(level, pos, centrifuge);
            } else if (blockEntity instanceof AbstractBlastFurnaceBlockEntity blastFurnace) {
                Containers.dropContents(level, pos, blastFurnace);
            } else if (blockEntity instanceof AbstractCannerBlockEntity canner) {
                Containers.dropContents(level, pos, canner);
            } else if (blockEntity instanceof AbstractSolidCannerBlockEntity solidCanner) {
                Containers.dropContents(level, pos, solidCanner);
            } else if (blockEntity instanceof AbstractIronFurnaceBlockEntity furnace) {
                Containers.dropContents(level, pos, furnace);
            } else if (blockEntity instanceof AbstractElectricFurnaceBlockEntity furnace) {
                Containers.dropContents(level, pos, furnace);
            } else if (blockEntity instanceof AbstractInductionFurnaceBlockEntity furnace) {
                Containers.dropContents(level, pos, furnace);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return isEuStorage(state);
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (isEuStorage(state)) {
            return blockEntity instanceof AbstractEuStorageBlockEntity storage
                    ? storage.getRedstoneOutputLevel()
                    : 0;
        }
        return blockEntity instanceof AbstractInductionFurnaceBlockEntity furnace
                ? furnace.getComparatorLevel()
                : 0;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return "teleporter".equals(path(state)) || "magnetizer".equals(path(state)) || AbstractLuminatorBlockEntity.isLuminator(state) || isEuStorage(state) || FurnaceSpec.fromBlockState(state) == FurnaceSpec.INDUCTION
                || MachineSpec.fromBlockState(state) == MachineSpec.RECYCLER || MachineSpec.fromBlockState(state) == MachineSpec.FLUID_BOTTLER;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof PowerUnitBlockEntityBase unit && unit.spec()==PowerUnitSpec.TELEPORTER) return unit.teleportTarget()==null?0:15;
        if (blockEntity instanceof com.shipovskijkorp.ic2modernadapter.magnetizer.AbstractMagnetizerBlockEntity magnetizer) return magnetizer.comparatorLevel();
        if (blockEntity instanceof AbstractLuminatorBlockEntity lamp) return lamp.comparatorLevel();
        if (blockEntity instanceof com.shipovskijkorp.ic2modernadapter.machine.AbstractContainerProcessingMachine machine) return machine.comparatorLevel();
        if (blockEntity instanceof AbstractEuStorageBlockEntity storage) {
            return storage.getComparatorLevel();
        }
        return blockEntity instanceof AbstractInductionFurnaceBlockEntity furnace
                ? furnace.getComparatorLevel()
                : 0;
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (AbstractLuminatorBlockEntity.isLuminator(state)) {
            // Legacy TE carrier has hardness 1; the flat lamp has its own hardness 5.
            return super.getDestroyProgress(state, player, level, pos) / 5.0F;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return !AbstractLuminatorBlockEntity.isLuminator(state)
                || AbstractLuminatorBlockEntity.validSupport(level, pos, state.getValue(FACING));
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moved) {
        super.neighborChanged(state, level, pos, neighbor, from, moved);
        if (!level.isClientSide() && AbstractLuminatorBlockEntity.isLuminator(state)
                && level.getBlockEntity(pos) instanceof AbstractLuminatorBlockEntity lamp) lamp.checkSupport();
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (!level.isClientSide() && AbstractLuminatorBlockEntity.isLuminator(state) && state.getValue(ACTIVE)) {
            LuminatorBlockEntity.igniteHostile(entity);
        }
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!level.isClientSide() && AbstractLuminatorBlockEntity.isLuminator(state) && state.getValue(ACTIVE)) {
            LuminatorBlockEntity.igniteHostile(entity);
        }
    }

    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(this);
    }

    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return getCloneItemStack((BlockGetter) level, pos, state);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (PowerUnitSpec.from(state)==PowerUnitSpec.TELEPORTER && state.getValue(ACTIVE)) {
            for(int i=0;i<2;i++)level.addParticle(ParticleTypes.PORTAL,pos.getX()+random.nextDouble(),pos.getY()+1+random.nextDouble(),pos.getZ()+random.nextDouble(),0,.1,0);
            return;
        }
        boolean showFlames = isGenerator(state) || FurnaceSpec.fromBlockState(state) == FurnaceSpec.IRON;
        if (!showFlames || !state.getValue(ACTIVE) || random.nextInt(8) != 0) {
            return;
        }

        Direction facing = state.getValue(FACING);
        // Original TileEntityIronFurnace.showFlames geometry used by TileEntityGenerator.
        double x = pos.getX() + (facing.getStepX() * 1.04D + 1.0D) / 2.0D;
        double y = pos.getY() + random.nextFloat() * 0.375D;
        double z = pos.getZ() + (facing.getStepZ() * 1.04D + 1.0D) / 2.0D;
        if (facing.getAxis() == Direction.Axis.X) {
            z += random.nextFloat() * 0.625D - 0.3125D;
        } else {
            x += random.nextFloat() * 0.625D - 0.3125D;
        }
        level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
        level.addParticle(ParticleTypes.FLAME, x, y, z, 0.0D, 0.0D, 0.0D);
    }
}
