package com.shipovskijkorp.ic2modernadapter.energy.cable;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/** Minecraft 1.21.1 clone-stack signature bridge for the shared cable carrier block. */
public final class CableCarrierBlock extends CableBlock {
    public CableCarrierBlock(
            Properties properties,
            EuCableVariant cableType,
            Function<String, ItemStack> variantStackFactory,
            CableEntityFactory cableEntityFactory) {
        super(properties, cableType, variantStackFactory, cableEntityFactory);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        return tryFoamInteraction(stack, state, level, pos, player)
                ? ItemInteractionResult.sidedSuccess(level.isClientSide()) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return variantStack(state);
    }
}
