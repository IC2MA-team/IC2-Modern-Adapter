package com.shipovskijkorp.ic2modernadapter.content.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.sounds.SoundSource;

/** Single-use solid UU sheet that places a water or lava source at the clicked position. */
public final class LiquidSheetItem extends LegacyTranslatedItem {
    private final boolean water;
    public LiquidSheetItem(String path, Properties properties) { super(path,properties); water = path.equals("water_sheet"); }
    @Override public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer(); var level = context.getLevel(); var stack = context.getItemInHand();
        if (player == null || !player.mayBuild() || player.isSpectator()) return InteractionResult.PASS;
        BlockPos target = context.getClickedPos();
        if (!level.getBlockState(target).canBeReplaced()) target = target.relative(context.getClickedFace());
        if (level.isOutsideBuildHeight(target) || !level.mayInteract(player,target)
                || !player.mayUseItemAt(target,context.getClickedFace(),stack)
                || !level.getBlockState(target).canBeReplaced()) return InteractionResult.FAIL;
        var state = (water ? Blocks.WATER : Blocks.LAVA).defaultBlockState();
        if (!state.canSurvive(level,target)) return InteractionResult.FAIL;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!level.setBlock(target,state,Block.UPDATE_ALL)) return InteractionResult.FAIL;
        SoundType sound = state.getSoundType();
        level.playSound(null,target,sound.getPlaceSound(),SoundSource.BLOCKS,(sound.getVolume()+1F)/2F,sound.getPitch()*0.8F);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        return InteractionResult.CONSUME;
    }
}
