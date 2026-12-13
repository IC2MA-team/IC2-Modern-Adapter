package com.shipovskijkorp.ic2modernadapter.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Post-flow thermal transitions and neighbor-triggered solidification. */
final class FluidThermalTransitions {
    private FluidThermalTransitions() {}
    private static int temperature(Fluid fluid) {
        if (fluid instanceof Ic2WorldFluid f) return f.spec().temperature;
        if (fluid.isSame(Fluids.LAVA)) return 1300;
        if (fluid.isSame(Fluids.WATER)) return 300;
        return Integer.MAX_VALUE;
    }
    static void afterFlow(Level world, BlockPos pos, Ic2FluidBlock block, Ic2FluidSpec spec, int amount) {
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
    static boolean harden(Level world, BlockPos pos, Ic2FluidBlock block) {
        if (block.spec() != Ic2FluidSpec.PAHOEHOE_LAVA || !world.getBlockState(pos).is(block)) return false;
        for (Direction direction : Direction.values()) {
            var neighbor = world.getFluidState(pos.relative(direction));
            if (neighbor.isEmpty() || temperature(neighbor.getType()) > block.spec().temperature / 4) continue;
            if (Ic2FluidSimulation.amount(world, pos, block) == 8) world.setBlock(pos, Blocks.BASALT.defaultBlockState(), Block.UPDATE_ALL);
            else Ic2FluidSimulation.clearFluid(world, pos, block);
            return true;
        }
        return false;
    }
}
