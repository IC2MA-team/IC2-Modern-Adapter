package com.shipovskijkorp.ic2modernadapter.fluid;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;

/** Level 0 is a source; levels 1..7 carry decreasing amounts. */
public final class Ic2FluidBlock extends Block implements BucketPickup {
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 7);
    private final Ic2FluidSpec spec;
    public Ic2FluidBlock(Ic2FluidSpec spec) {
        super(Properties.of().liquid().replaceable().noCollission().noOcclusion().strength(100f).noLootTable()
                .lightLevel(state -> spec.luminosity * (8 - state.getValue(LEVEL)) / 8));
        this.spec = spec;
        registerDefaultState(stateDefinition.any().setValue(LEVEL, 0));
    }
    public Ic2FluidSpec spec() { return spec; }
    @Override public String getDescriptionId() { return spec.translationKey(); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(LEVEL); }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }
    // Like vanilla LiquidBlock, the block itself is not a selectable cube. Bucket raycasts
    // independently use Ic2WorldFluid.getShape() with the SOURCE_ONLY fluid clip mode.
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }
    @Override public FluidState getFluidState(BlockState state) {
        FlowingFluid fluid = (FlowingFluid) IC2ContentRegistries.fluid(spec.path()).get();
        int level = state.getValue(LEVEL);
        return level == 0 ? fluid.getSource(false) : fluid.getFlowing(8-level, false);
    }
    public void schedule(Level level, BlockPos pos) {
        if (!level.isClientSide && level.getBlockState(pos).is(this)) {
            FluidState state = level.getFluidState(pos);
            level.scheduleTick(pos, state.getType(), spec.tickDelay());
        }
    }
    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!level.isClientSide && !Ic2FluidSimulation.harden(level, pos, this)) schedule(level, pos);
    }
    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moved) {
        if (!level.isClientSide && !Ic2FluidSimulation.harden(level, pos, this)) schedule(level, pos);
    }
    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide && spec.dispersesWhenBlockPlaced()) {
            Ic2FluidSimulation.clearFluid(level, pos, this);
            level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1f, 0.8f + level.random.nextFloat()*0.4f);
        }
    }
    @Override public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide) FluidEffects.apply(spec, level, entity);
    }
    @Override public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide) FluidEffects.apply(spec, level, entity);
    }
    public ItemStack pickupBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        if (state.getValue(LEVEL) != 0) return ItemStack.EMPTY;
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        return new ItemStack(IC2ContentRegistries.fluidBucket(spec.path()).get());
    }
    // The 1.21 signature adds a nullable player; both families use the same pickup semantics.
    public ItemStack pickupBlock(Player player, LevelAccessor level, BlockPos pos, BlockState state) {
        return pickupBlock(level, pos, state);
    }
    @Override public Optional<SoundEvent> getPickupSound() { return Optional.of(SoundEvents.BUCKET_FILL); }
}
