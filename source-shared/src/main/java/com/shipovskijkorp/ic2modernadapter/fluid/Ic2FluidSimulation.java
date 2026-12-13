package com.shipovskijkorp.ic2modernadapter.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Eight-quanta classic flow, with the vertical axis selected by density. */
public final class Ic2FluidSimulation {
    private Ic2FluidSimulation() {}
    public static int density(Fluid fluid) {
        if (fluid instanceof Ic2WorldFluid f) return f.spec().density;
        if (fluid.isSame(Fluids.LAVA)) return 3000;
        if (fluid.isSame(Fluids.WATER)) return 1000;
        return Integer.MAX_VALUE; // unknown foreign fluid: do not destroy it
    }
    public static void tick(Level world, BlockPos pos, Ic2FluidBlock block) {
        if (!world.getBlockState(pos).is(block)) return;
        Ic2FluidSpec spec = block.spec();
        Direction gravity = spec.rises() ? Direction.UP : Direction.DOWN;
        int amount = amount(world, pos, block);
        boolean fedVertically = amount(world, pos.relative(gravity.getOpposite()), block) > 0;
        if (amount < 8) {
            int next = FlowLevels.replenish(fedVertically, () -> horizontalSupply(world, pos, block));
            if (next <= 0) {
                clearFluid(world, pos, block);
                return;
            }
            if (next != amount) {
                amount = next;
                setAmount(world, pos, block, amount);
                if (!world.getBlockState(pos).is(block)) return;
            }
        }
        BlockPos vertical = pos.relative(gravity);
        if (canDisplace(world, vertical, block)) {
            flowInto(world, vertical, block, 7);
        } else if (FlowLevels.canSpread(amount, () -> amount(world, vertical, block))) {
            int spreadAmount = FlowLevels.spreadAmount(fedVertically, amount);
            for (Direction side : FlowRouting.bestDirections(Direction.class, Direction.Plane.HORIZONTAL,
                    pos, gravity, BlockPos::relative, Direction::getOpposite,
                    target -> canTraverse(world, target, block))) {
                flowInto(world, pos.relative(side), block, spreadAmount);
            }
        }
        FluidThermalTransitions.afterFlow(world, pos, block, spec, amount);
    }
    private static int horizontalSupply(Level world, BlockPos pos, Ic2FluidBlock block) {
        int supply = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) supply = Math.max(supply, amount(world, pos.relative(side), block));
        return supply;
    }
    static int amount(Level world, BlockPos pos, Ic2FluidBlock block) {
        BlockState state = world.getBlockState(pos);
        return state.is(block) ? 8 - state.getValue(Ic2FluidBlock.LEVEL) : 0;
    }
    private static boolean canTraverse(Level world, BlockPos pos, Ic2FluidBlock block) {
        int amount = amount(world, pos, block);
        return amount > 0 ? amount < 8 : canDisplace(world, pos, block);
    }
    private static boolean canDisplace(Level world, BlockPos pos, Ic2FluidBlock block) {
        if (world.isOutsideBuildHeight(pos) || !world.hasChunkAt(pos)) return false;
        BlockState state = world.getBlockState(pos);
        if (state.is(block)) return false;
        var fluid = state.getFluidState();
        if (!fluid.isEmpty()) return density(fluid.getType()) != Integer.MAX_VALUE && block.spec().density > density(fluid.getType())
                && (state.getBlock() instanceof Ic2FluidBlock || state.is(Blocks.WATER) || state.is(Blocks.LAVA));
        return state.isAir() || (state.canBeReplaced() && !state.blocksMotion());
    }
    private static void flowInto(Level world, BlockPos pos, Ic2FluidBlock block, int amount) {
        if (!canDisplace(world, pos, block)) return;
        BlockState old = world.getBlockState(pos);
        if (!old.isAir() && old.getFluidState().isEmpty()) Block.dropResources(old, world, pos, world.getBlockEntity(pos));
        setAmount(world, pos, block, amount);
    }
    static void clearFluid(Level world, BlockPos pos, Ic2FluidBlock block) {
        // Level.removeBlock preserves a block's fluid (for waterlogged blocks).
        // For a fluid block that would recreate the very flow we are draining.
        if (world.getBlockState(pos).is(block)) {
            world.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
    }
    private static void setAmount(Level world, BlockPos pos, Ic2FluidBlock block, int amount) {
        world.setBlock(pos, block.defaultBlockState().setValue(Ic2FluidBlock.LEVEL, 8-amount), Block.UPDATE_ALL);
        block.schedule(world, pos);
    }
    public static boolean harden(Level world, BlockPos pos, Ic2FluidBlock block) {
        return FluidThermalTransitions.harden(world, pos, block);
    }
}
