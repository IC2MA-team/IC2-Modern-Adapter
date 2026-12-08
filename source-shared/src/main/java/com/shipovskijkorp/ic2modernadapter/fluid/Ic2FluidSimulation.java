package com.shipovskijkorp.ic2modernadapter.fluid;

import java.util.EnumMap;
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
    private static int temperature(Fluid fluid) {
        if (fluid instanceof Ic2WorldFluid f) return f.spec().temperature;
        if (fluid.isSame(Fluids.LAVA)) return 1300;
        if (fluid.isSame(Fluids.WATER)) return 300;
        return Integer.MAX_VALUE;
    }
    public static void tick(Level world, BlockPos pos, Ic2FluidBlock block) {
        if (!world.getBlockState(pos).is(block)) return;
        Ic2FluidSpec spec = block.spec();
        Direction gravity = spec.rises() ? Direction.UP : Direction.DOWN;
        int amount = amount(world, pos, block);
        boolean fedVertically = amount(world, pos.relative(gravity.getOpposite()), block) > 0;
        if (amount < 8) {
            int next = fedVertically ? 7 : horizontalSupply(world, pos, block) - 1;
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
        } else if (amount > 1 && (amount == 8 || amount(world, vertical, block) == 0)) {
            int spreadAmount = fedVertically ? 7 : amount - 1;
            EnumMap<Direction, Integer> costs = new EnumMap<>(Direction.class);
            int best = 1000;
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos target = pos.relative(side);
                if (!canTraverse(world, target, block)) continue;
                int cost = canTraverse(world, target.relative(gravity), block) ? 0
                        : cost(world, target, block, gravity, side.getOpposite(), 1);
                costs.put(side, cost);
                best = Math.min(best, cost);
            }
            for (var entry : costs.entrySet()) {
                if (entry.getValue() == best) flowInto(world, pos.relative(entry.getKey()), block, spreadAmount);
            }
        }
        if (spec == Ic2FluidSpec.PAHOEHOE_LAVA) {
            if ((amount == 8 && world.getMaxLocalRawBrightness(pos) >= world.random.nextInt(120)) || harden(world, pos, block)) {
                if (world.getBlockState(pos).is(block)) world.setBlock(pos, Blocks.BASALT.defaultBlockState(), Block.UPDATE_ALL);
                return;
            }
        } else if (spec == Ic2FluidSpec.HOT_WATER && amount == 8
                && !world.getFluidState(pos.below(2)).getType().isSame(Fluids.LAVA)
                && !world.getBlockState(pos.below()).is(block) && world.random.nextInt(60) == 0) {
            world.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
            return;
        }
        if (spec == Ic2FluidSpec.PAHOEHOE_LAVA || spec == Ic2FluidSpec.HOT_WATER) block.schedule(world, pos);
    }
    private static int horizontalSupply(Level world, BlockPos pos, Ic2FluidBlock block) {
        int supply = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) supply = Math.max(supply, amount(world, pos.relative(side), block));
        return supply;
    }
    private static int amount(Level world, BlockPos pos, Ic2FluidBlock block) {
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
    private static int cost(Level world, BlockPos pos, Ic2FluidBlock block, Direction gravity, Direction back, int distance) {
        int best = 1000;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (side == back) continue;
            BlockPos target = pos.relative(side);
            if (!canTraverse(world, target, block)) continue;
            if (canTraverse(world, target.relative(gravity), block)) return distance;
            if (distance < 4) best = Math.min(best, cost(world, target, block, gravity, side.getOpposite(), distance + 1));
        }
        return best;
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
        if (block.spec() != Ic2FluidSpec.PAHOEHOE_LAVA || !world.getBlockState(pos).is(block)) return false;
        for (Direction direction : Direction.values()) {
            var neighbor = world.getFluidState(pos.relative(direction));
            if (neighbor.isEmpty() || temperature(neighbor.getType()) > block.spec().temperature / 4) continue;
            if (amount(world, pos, block) == 8) world.setBlock(pos, Blocks.BASALT.defaultBlockState(), Block.UPDATE_ALL);
            else clearFluid(world, pos, block);
            return true;
        }
        return false;
    }
}
