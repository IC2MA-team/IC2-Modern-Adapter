package com.shipovskijkorp.ic2modernadapter.fluid;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Modern fluid identity; the world simulation is deliberately shared across loaders. */
public class Ic2WorldFluid extends FlowingFluid {
    private final Ic2FluidSpec spec;
    private final boolean source;
    public Ic2WorldFluid(Ic2FluidSpec spec, boolean source) {
        this.spec = spec;
        this.source = source;
        registerDefaultState(defaultFluidState().setValue(LEVEL, 7).setValue(FALLING, false));
    }
    public Ic2FluidSpec spec() { return spec; }
    public Direction gravity() { return spec.rises() ? Direction.UP : Direction.DOWN; }
    @Override protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
        super.createFluidStateDefinition(builder);
        builder.add(LEVEL);
    }
    @Override public Fluid getSource() { return IC2ContentRegistries.fluid(spec.path()).get(); }
    @Override public Fluid getFlowing() { return IC2ContentRegistries.flowingFluid(spec.path()).get(); }
    @Override public Item getBucket() { return IC2ContentRegistries.fluidBucket(spec.path()).get(); }
    @Override public boolean isSame(Fluid other) { return other instanceof Ic2WorldFluid f && f.spec == spec; }
    @Override public boolean isSource(FluidState state) { return source; }
    @Override public int getAmount(FluidState state) { return source ? 8 : state.getValue(LEVEL); }
    @Override public int getTickDelay(LevelReader level) { return spec.tickDelay(); }
    @Override protected int getSlopeFindDistance(LevelReader level) { return 4; }
    @Override protected int getDropOff(LevelReader level) { return 1; }
    @Override protected boolean canConvertToSource(Level level) { return false; }
    @Override protected float getExplosionResistance() { return 100; }
    @Override protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        Block.dropResources(state, level, pos, level.getBlockEntity(pos));
    }
    @Override protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluid, Direction direction) {
        int otherDensity = Ic2FluidSimulation.density(fluid);
        return !isSame(fluid) && otherDensity != Integer.MAX_VALUE && otherDensity > spec.density;
    }
    @Override protected BlockState createLegacyBlock(FluidState state) {
        return IC2ContentRegistries.block(spec.path()).get().defaultBlockState()
                .setValue(Ic2FluidBlock.LEVEL, source ? 0 : Math.max(1, 8 - getAmount(state)));
    }
    @Override public void tick(Level level, BlockPos pos, FluidState state) {
        if (!level.isClientSide && level.getBlockState(pos).getBlock() instanceof Ic2FluidBlock block && block.spec() == spec) {
            Ic2FluidSimulation.tick(level, pos, block);
        }
    }
    @Override public float getOwnHeight(FluidState state) { return getAmount(state) / 9f; }
    @Override public float getHeight(FluidState state, BlockGetter level, BlockPos pos) {
        return isSame(level.getFluidState(pos.relative(gravity().getOpposite())).getType()) ? 1f : getOwnHeight(state);
    }
    @Override public VoxelShape getShape(FluidState state, BlockGetter level, BlockPos pos) {
        float height = getHeight(state, level, pos);
        return spec.rises() ? Shapes.box(0, 1-height, 0, 1, 1, 1) : Shapes.box(0, 0, 0, 1, height, 1);
    }
    @Override public Vec3 getFlow(BlockGetter level, BlockPos pos, FluidState state) {
        int here = effectiveAmount(level, pos);
        double x = 0, z = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = pos.relative(side);
            int there = effectiveAmount(level, neighbor);
            int difference = 0;
            if (there > 0) difference = here - there;
            else if (!level.getBlockState(neighbor).blocksMotion()) {
                int next = effectiveAmount(level, neighbor.relative(gravity()));
                if (next > 0) difference = here + 8 - next;
            }
            x += side.getStepX() * difference;
            z += side.getStepZ() * difference;
        }
        Vec3 horizontal = new Vec3(x, 0, z).normalize();
        if (isSame(level.getFluidState(pos.relative(gravity().getOpposite())).getType())) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                if (level.getBlockState(pos.relative(side)).blocksMotion())
                    return horizontal.add(0, gravity().getStepY() * 6, 0).normalize();
            }
        }
        return horizontal;
    }
    private int effectiveAmount(BlockGetter level, BlockPos pos) {
        FluidState state = level.getFluidState(pos);
        if (!isSame(state.getType())) return 0;
        return isSame(level.getFluidState(pos.relative(gravity().getOpposite())).getType()) ? 8 : state.getAmount();
    }
}
