package com.shipovskijkorp.ic2modernadapter.crop;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class CropPlotBlock extends CropPlotBlockBase {
    public CropPlotBlock(Properties properties){super(properties);}
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,Player user,InteractionHand hand,BlockHitResult hit){
        return interact(level,pos,user,hand)?ItemInteractionResult.sidedSuccess(level.isClientSide()):ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player user,BlockHitResult hit){
        return interact(level,pos,user,InteractionHand.MAIN_HAND)?InteractionResult.sidedSuccess(level.isClientSide()):InteractionResult.PASS;
    }
}
