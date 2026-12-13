package com.shipovskijkorp.ic2modernadapter.content.item.tool;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineCarrierBlock;
import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.energy.storage.AbstractEuStorageBlockEntity;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageSpec;
import com.shipovskijkorp.ic2modernadapter.explosive.ExplosiveBlockBase;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Classic IC2 wrench: face selection, followed by lossless dismantling on the same face. */
public final class WrenchAction {
    public enum Result { NOTHING, ROTATED, REMOVED }
    private WrenchAction() {}
    public static boolean target(BlockState state) {
        return (state.getBlock() instanceof MachineCarrierBlock
                && com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec.from(state) != com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec.CREATIVE)
                || (state.getBlock() instanceof com.shipovskijkorp.ic2modernadapter.storage.StorageBlock storage
                    && storage.spec() != com.shipovskijkorp.ic2modernadapter.storage.StorageSpec.WOOD_BOX)
                || state.getBlock() instanceof ExplosiveBlockBase
                || simpleVanilla(state);
    }
    private static boolean simpleVanilla(BlockState state) {
        return state.is(Blocks.FURNACE) || state.is(Blocks.BLAST_FURNACE) || state.is(Blocks.SMOKER)
                || state.is(Blocks.DISPENSER) || state.is(Blocks.DROPPER) || state.is(Blocks.OBSERVER)
                ;
    }
    public static Result apply(UseOnContext ctx, boolean remove) {
        Level level = ctx.getLevel(); BlockPos pos = ctx.getClickedPos(); Player player = ctx.getPlayer();
        if (player == null || !player.mayBuild() || !level.mayInteract(player, pos) || !player.mayUseItemAt(pos, ctx.getClickedFace(), ctx.getItemInHand())) return Result.NOTHING;
        BlockState state = level.getBlockState(pos);
        if (level.isClientSide()) return target(state) ? Result.ROTATED : Result.NOTHING;
        Direction facing = player.isShiftKeyDown() ? ctx.getClickedFace().getOpposite() : ctx.getClickedFace();
        // Neither original explosive supports wrench rotation. Removing ITNT with the wrench
        // goes through the same ignition path as mining; removing a placed Nuke returns its contents.
        if (state.getBlock() instanceof ExplosiveBlockBase explosive) {
            if (!remove || !(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                    || !ToolInteractionPlatform.mayDismantle(serverPlayer, pos, state)
                    || level.getBlockState(pos) != state) return Result.NOTHING;
            if (explosive.kind().primesOnRemoval()) {
                return explosive.ignite(level, pos, player, false) ? Result.REMOVED : Result.NOTHING;
            }
            ItemStack drop = new ItemStack(explosive);
            if (!level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS)) return Result.NOTHING;
            Block.popResource(level, pos, drop);
            return Result.REMOVED;
        }
        if (state.getBlock() instanceof com.shipovskijkorp.ic2modernadapter.storage.StorageBlock block) {
            if (!target(state)) return Result.NOTHING;
            if (!block.spec().box() && facing.getAxis().isHorizontal() && state.getValue(MachineFacingBlock.FACING) != facing)
                return level.setBlock(pos,state.setValue(MachineFacingBlock.FACING,facing),Block.UPDATE_ALL) ? Result.ROTATED : Result.NOTHING;
            if (!remove || !(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                    || !ToolInteractionPlatform.mayDismantle(serverPlayer,pos,state)) return Result.NOTHING;
            ItemStack drop = level.getBlockEntity(pos) instanceof com.shipovskijkorp.ic2modernadapter.storage.StorageEntityBase storage
                    ? storage.asItem() : new ItemStack(block);
            if (!level.setBlock(pos,Blocks.AIR.defaultBlockState(),Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS)) return Result.NOTHING;
            if (!player.getAbilities().instabuild) Block.popResource(level,pos,drop);
            return Result.REMOVED;
        }
        if (state.getBlock() instanceof MachineCarrierBlock && state.hasProperty(MachineFacingBlock.FACING)) {
            if (!target(state)) return Result.NOTHING;
            if (level.getBlockEntity(pos) instanceof com.shipovskijkorp.ic2modernadapter.luminator.AbstractLuminatorBlockEntity lamp) {
                lamp.toggleRedstone();
                return Result.ROTATED;
            }
            Direction old = state.getValue(MachineFacingBlock.FACING);
            EuStorageSpec storage = EuStorageSpec.fromBlockState(state);
            boolean horizontal = "solar_distiller".equals(MachineFacingBlock.path(state)) || "magnetizer".equals(MachineFacingBlock.path(state)) || "tesla_coil".equals(MachineFacingBlock.path(state)) || MachineCarrierBlock.isHorizontalGenerator(state) || MachineCarrierBlock.isImplementedFurnace(state)
                    || com.shipovskijkorp.ic2modernadapter.machine.MachineSpec.fromBlockState(state) != null;
            boolean supported = (!horizontal || facing.getAxis().isHorizontal()) && (storage == null || !storage.isChargepad() || facing != Direction.UP);
            if (old != facing && supported && level.setBlock(pos, state.setValue(MachineFacingBlock.FACING, facing), Block.UPDATE_ALL)) {
                com.shipovskijkorp.ic2modernadapter.energy.net.EuNetwork.invalidate(level,pos);
                return Result.ROTATED;
            }
            if (!remove) return Result.NOTHING;
            if (!(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                    || !ToolInteractionPlatform.mayDismantle(serverPlayer, pos, state)) return Result.NOTHING;
            ItemStack drop = new ItemStack(state.getBlock());
            if (level.getBlockEntity(pos) instanceof AbstractEuStorageBlockEntity energy) {
                // Same stored-EU item channel already used by MachineCarrierBlock placement.
                IC2Stacks.setBlockEntityEnergy(drop, (long)(energy.getEuStored() * com.shipovskijkorp.ic2modernadapter.config.GeneralConfig.number("balance/energyRetainedInStorageBlockDrops",.8,0,1)));
            }
            // setBlock triggers the existing onRemove inventory spill, exactly once.
            if (!level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS)) return Result.NOTHING;
            if (!player.getAbilities().instabuild) Block.popResource(level, pos, drop);
            return Result.REMOVED;
        }
        // Avoid turning multi-block structures (beds, doors, extended pistons) into invalid states.
        if (!simpleVanilla(state)) return Result.NOTHING;
        if (state.hasProperty(BlockStateProperties.FACING) && state.getValue(BlockStateProperties.FACING) != facing
                && BlockStateProperties.FACING.getPossibleValues().contains(facing)) {
            return level.setBlock(pos, state.setValue(BlockStateProperties.FACING, facing), Block.UPDATE_ALL) ? Result.ROTATED : Result.NOTHING;
        }
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) && facing.getAxis().isHorizontal()
                && state.getValue(BlockStateProperties.HORIZONTAL_FACING) != facing) {
            return level.setBlock(pos, state.setValue(BlockStateProperties.HORIZONTAL_FACING, facing), Block.UPDATE_ALL) ? Result.ROTATED : Result.NOTHING;
        }
        return Result.NOTHING;
    }
}
