package com.shipovskijkorp.ic2modernadapter.crop;

import com.shipovskijkorp.ic2modernadapter.content.item.LegacyTranslatedItem;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;

public final class CropStickItem extends LegacyTranslatedItem {
    public CropStickItem(Properties properties){super("crop_stick",properties);}
    @Override public InteractionResult useOn(UseOnContext ctx){
        var level=ctx.getLevel(); var soil=ctx.getClickedPos();var pos=soil.above();var player=ctx.getPlayer();
        if(ctx.getClickedFace()!=Direction.UP||!level.getBlockState(soil).is(Blocks.FARMLAND)||!level.isEmptyBlock(pos))return InteractionResult.PASS;
        if(player!=null&&(!player.mayUseItemAt(pos,Direction.UP,ctx.getItemInHand())||!player.mayBuild()))return InteractionResult.FAIL;
        if(!level.isClientSide()&&level.setBlock(pos,IC2ContentRegistries.block("crop").get().defaultBlockState(),3)){
            if(player==null||!player.getAbilities().instabuild)ctx.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
