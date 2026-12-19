package com.shipovskijkorp.ic2modernadapter.content.item.tool;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineCarrierBlock;
import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingRules;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.QuantumMotion;
import com.shipovskijkorp.ic2modernadapter.config.GeneralConfig;
import com.shipovskijkorp.ic2modernadapter.energy.storage.AbstractEuStorageBlockEntity;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import com.shipovskijkorp.ic2modernadapter.explosive.ExplosiveBlockBase;
import com.shipovskijkorp.ic2modernadapter.storage.AbstractPersonalSafeBlockEntity;
import com.shipovskijkorp.ic2modernadapter.storage.PersonalSafeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Classic IC2 wrench: face selection, followed by lossless dismantling on the same face. */
public final class WrenchAction {
    public enum Result { NOTHING, ROTATED, REMOVED }
    private WrenchAction() {}
    public static boolean isWrench(ItemStack stack) {
        return stack.getItem() instanceof ClassicWrenchItem || stack.getItem() instanceof ElectricWrenchItem;
    }
    public static boolean held(Player player) {
        return isWrench(player.getMainHandItem()) || isWrench(player.getOffhandItem());
    }
    public static boolean target(BlockState state) {
        return (state.getBlock() instanceof MachineCarrierBlock
                && com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec.from(state) != com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec.CREATIVE)
                || (state.getBlock() instanceof com.shipovskijkorp.ic2modernadapter.storage.StorageBlock storage
                    && storage.spec() != com.shipovskijkorp.ic2modernadapter.storage.StorageSpec.WOOD_BOX)
                || state.getBlock() instanceof PersonalSafeBlock
                || state.getBlock() instanceof ExplosiveBlockBase
                || simpleVanilla(state);
    }
    private static boolean simpleVanilla(BlockState state) {
        return state.is(Blocks.FURNACE) || state.is(Blocks.BLAST_FURNACE) || state.is(Blocks.SMOKER)
                || state.is(Blocks.DISPENSER) || state.is(Blocks.DROPPER) || state.is(Blocks.OBSERVER)
                ;
    }
    public static ItemStack machineDrop(BlockState state, BlockEntity blockEntity) {
        ItemStack drop = new ItemStack(state.getBlock());
        if (blockEntity instanceof AbstractEuStorageBlockEntity energy) {
            double ratio = GeneralConfig.number(
                    "balance/energyRetainedInStorageBlockDrops", .8, 0, 1);
            IC2Stacks.setBlockEntityEnergy(drop, (long)(energy.getEuStored() * ratio));
        }
        return drop;
    }

    public static Result apply(UseOnContext ctx, boolean remove) {
        Level level = ctx.getLevel(); BlockPos pos = ctx.getClickedPos(); Player player = ctx.getPlayer();
        if (player == null || !player.mayBuild() || !level.mayInteract(player, pos) || !player.mayUseItemAt(pos, ctx.getClickedFace(), ctx.getItemInHand())) return Result.NOTHING;
        BlockState state = level.getBlockState(pos);
        if (level.isClientSide()) return target(state) ? Result.ROTATED : Result.NOTHING;
        Direction clicked = ctx.getClickedFace();
        boolean sneaking = player.isShiftKeyDown();
        Direction facing = sneaking ? clicked.getOpposite() : clicked;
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
        if (state.getBlock() instanceof PersonalSafeBlock) {
            if (!remove || !(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                    || !ToolInteractionPlatform.mayDismantle(serverPlayer, pos, state)
                    || level.getBlockState(pos) != state
                    || !(level.getBlockEntity(pos) instanceof AbstractPersonalSafeBlockEntity safe)
                    || !safe.mayWrenchRemove(serverPlayer)) return Result.NOTHING;
            if (!level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS)) return Result.NOTHING;
            if (!player.getAbilities().instabuild) Block.popResource(level, pos, new ItemStack(state.getBlock()));
            return Result.REMOVED;
        }
        if (state.getBlock() instanceof com.shipovskijkorp.ic2modernadapter.storage.StorageBlock block) {
            if (!target(state)) return Result.NOTHING;
            Direction old = state.getValue(MachineFacingBlock.FACING);
            Direction wanted = MachineFacingRules.wrenchFacing(old, clicked, sneaking, QuantumMotion.wrenchAltHeld(player));
            if (old != wanted && MachineFacingRules.forPath(block.contentPath()).supportsWrench(wanted)) {
                return level.setBlock(pos, state.setValue(MachineFacingBlock.FACING, wanted), Block.UPDATE_ALL)
                        ? Result.ROTATED : Result.NOTHING;
            }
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
            Direction old = state.getValue(MachineFacingBlock.FACING);
            Direction wanted = MachineFacingRules.wrenchFacing(old, clicked, sneaking, QuantumMotion.wrenchAltHeld(player));
            if (level.getBlockEntity(pos) instanceof com.shipovskijkorp.ic2modernadapter.luminator.AbstractLuminatorBlockEntity lamp) {
                if (old == wanted) return Result.NOTHING;
                lamp.toggleRedstone();
                return Result.ROTATED;
            }
            if (old != wanted && MachineFacingRules.forPath(MachineFacingBlock.path(state)).supportsWrench(wanted)) {
                if (!level.setBlock(pos, state.setValue(MachineFacingBlock.FACING, wanted), Block.UPDATE_ALL))
                    return Result.NOTHING;
                com.shipovskijkorp.ic2modernadapter.energy.net.EuNetwork.invalidate(level,pos);
                return Result.ROTATED;
            }
            if (!remove) return Result.NOTHING;
            if (!(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                    || !ToolInteractionPlatform.mayDismantle(serverPlayer, pos, state)) return Result.NOTHING;
            ItemStack drop = machineDrop(state, level.getBlockEntity(pos));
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
