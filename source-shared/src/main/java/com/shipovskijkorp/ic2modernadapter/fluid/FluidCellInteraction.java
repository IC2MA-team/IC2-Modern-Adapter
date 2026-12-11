package com.shipovskijkorp.ic2modernadapter.fluid;

import com.shipovskijkorp.ic2modernadapter.platform.storage.FluidStorage;
import com.shipovskijkorp.ic2modernadapter.platform.storage.PlatformStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/** Player interaction parity for the original IC2 universal fluid cell. */
public final class FluidCellInteraction {
    private FluidCellInteraction() {}

    public static InteractionResult useInWorld(net.minecraft.world.item.context.UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        BlockPos pos = context.getClickedPos();
        Direction side = context.getClickedFace();
        ItemStack held = context.getItemInHand();
        if (!canUseAt(player, context.getLevel(), pos, side, held)) return InteractionResult.FAIL;
        if (context.getLevel().isClientSide) return InteractionResult.SUCCESS;
        if (fillFromSourceBlock(context, pos, side) || placeIntoWorld(context, pos, side)) return InteractionResult.CONSUME;
        return InteractionResult.FAIL;
    }

    public static boolean transferToTank(net.minecraft.world.item.context.UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        FluidStorage tank = PlatformStorage.fluids(level, context.getClickedPos(), context.getClickedFace());
        if (tank == null || player == null || !canUseAt(player, level, context.getClickedPos(), context.getClickedFace(), context.getItemInHand())) return false;
        if (level.isClientSide) return !FluidCellData.read(context.getItemInHand()).isEmpty();

        InteractionHand hand = context.getHand();
        boolean changed = false;
        while (true) {
            ItemStack held = player.getItemInHand(hand);
            FluidCellData.Contents contents = FluidCellData.read(held);
            if (contents.isEmpty()) break;

            int available = contents.amountMillibuckets();
            if (available <= 0) break;
            int simulated = tank.insert(contents.fluid(), contents.fluidData(), available, true);
            if (simulated <= 0) break;

            int moved = tank.insert(contents.fluid(), contents.fluidData(), Math.min(available, simulated), false);
            moved = Math.max(0, Math.min(Math.min(available, simulated), moved));
            if (moved <= 0) break;

            long remaining = contents.amountDroplets() - FluidCellMath.toDroplets(moved);
            ItemStack updated = FluidCellData.withContents(held, contents.fluid(), remaining, contents.fluidData());
            boolean single = held.getCount() == 1;
            replaceOne(player, hand, held, updated);
            changed = true;
            if (single) break;
        }
        return changed;
    }

    private static boolean fillFromSourceBlock(net.minecraft.world.item.context.UseOnContext context,
            BlockPos pos, Direction side) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack held = context.getItemInHand();
        if (player == null || !canUseAt(player, level, pos, side, held)) return false;

        Fluid fluid = drainableSource(level, pos);
        if (fluid == Fluids.EMPTY) return false;

        FluidCellData.Contents contents = FluidCellData.read(held);
        long sourceAmount = FluidCellMath.toDroplets(1_000L);
        if (!contents.isEmpty() && (contents.fluid() != fluid || !contents.fluidData().isEmpty())) return false;
        if (contents.amountDroplets() + sourceAmount > FluidCellData.CAPACITY_DROPLETS) return false;

        if (!level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3)) return false;
        ItemStack filled = FluidCellData.withContents(held, fluid, contents.amountDroplets() + sourceAmount);
        replaceOne(player, context.getHand(), held, filled);
        return true;
    }

    private static boolean placeIntoWorld(net.minecraft.world.item.context.UseOnContext context,
            BlockPos pos, Direction side) {
        Player player = context.getPlayer();
        if (player == null) return false;
        ItemStack held = player.getItemInHand(context.getHand());
        FluidCellData.Contents contents = FluidCellData.read(held);
        if (contents.isEmpty() || contents.amountDroplets() < FluidCellData.CAPACITY_DROPLETS || !contents.fluidData().isEmpty()) return false;

        if (tryPlace(context, pos, side, contents.fluid(), held)) {
            replaceOne(player, context.getHand(), held, FluidCellData.withContents(held, Fluids.EMPTY, 0L));
            return true;
        }
        BlockPos adjacent = pos.relative(side);
        if (tryPlace(context, adjacent, side, contents.fluid(), held)) {
            replaceOne(player, context.getHand(), held, FluidCellData.withContents(held, Fluids.EMPTY, 0L));
            return true;
        }
        return false;
    }

    private static boolean tryPlace(net.minecraft.world.item.context.UseOnContext context, BlockPos pos,
            Direction side, Fluid fluid, ItemStack held) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null || !canUseAt(player, level, pos, side, held) || !canPlaceAt(level, pos, fluid)) return false;

        if (level.dimensionType().ultraWarm() && isWaterLike(fluid)) {
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS,
                    0.5F, 2.6F + (level.random.nextFloat() - level.random.nextFloat()) * 0.8F);
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                for (int i = 0; i < 8; i++) {
                    serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,
                            pos.getX() + level.random.nextDouble(), pos.getY() + level.random.nextDouble(),
                            pos.getZ() + level.random.nextDouble(), 1, 0.0, 0.0, 0.0, 0.0);
                }
            }
            return true;
        }

        BlockState existing = level.getBlockState(pos);
        FluidState existingFluid = level.getFluidState(pos);
        if (!existing.isAir() && existingFluid.isEmpty() && !existing.blocksMotion()) {
            if (!level.destroyBlock(pos, true)) return false;
        }

        BlockState fluidBlock = fluid.defaultFluidState().createLegacyBlock();
        return !fluidBlock.isAir() && level.setBlock(pos, fluidBlock, 3);
    }

    private static boolean canPlaceAt(Level level, BlockPos pos, Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY || level.isOutsideBuildHeight(pos)) return false;
        BlockState fluidBlock = fluid.defaultFluidState().createLegacyBlock();
        if (fluidBlock.isAir()) return false;

        BlockState existing = level.getBlockState(pos);
        FluidState existingFluid = level.getFluidState(pos);
        if (!existing.isAir() && existing.blocksMotion()) return false;
        if (level.getBlockEntity(pos) != null) return false;
        if (!existingFluid.isEmpty() && existingFluid.isSource() && existingFluid.getType() == fluid) return false;
        return true;
    }

    private static boolean canUseAt(Player player, Level level, BlockPos pos, Direction side, ItemStack held) {
        return player.mayUseItemAt(pos, side, held) && level.mayInteract(player, pos);
    }

    private static Fluid drainableSource(Level level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) return Fluids.EMPTY;
        BlockState blockState = level.getBlockState(pos);
        FluidState fluidState = level.getFluidState(pos);
        if (fluidState.isEmpty() || !fluidState.isSource()) return Fluids.EMPTY;
        if (!(blockState.getBlock() instanceof LiquidBlock)
                && blockState.getBlock() != fluidState.createLegacyBlock().getBlock()) return Fluids.EMPTY;
        return FluidCellData.normalizeFluid(fluidState.getType());
    }

    private static boolean isWaterLike(Fluid fluid) {
        fluid = FluidCellData.normalizeFluid(fluid);
        if (fluid == Fluids.WATER) return true;
        if (fluid == Fluids.LAVA) return false;
        net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(fluid);
        if (id == null || !"ic2ma".equals(id.getNamespace())) return false;
        Ic2FluidSpec spec = Ic2FluidSpec.find(id.getPath());
        return spec != null && spec.waterLike();
    }

    private static void replaceOne(Player player, InteractionHand hand, ItemStack held, ItemStack replacement) {
        if (held.getCount() <= 1) {
            player.setItemInHand(hand, replacement);
            return;
        }
        held.shrink(1);
        if (!player.getInventory().add(replacement)) player.drop(replacement, false);
    }
}
