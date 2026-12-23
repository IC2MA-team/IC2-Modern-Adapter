package com.shipovskijkorp.ic2modernadapter.crop;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class CropPlotBlock extends CropPlotBlockBase {
    public CropPlotBlock(Properties properties){super(properties);}
    @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player user,InteractionHand hand,BlockHitResult hit){
        return interact(level,pos,user,hand)?InteractionResult.sidedSuccess(level.isClientSide()):InteractionResult.PASS;
    }
}
