package com.shipovskijkorp.ic2modernadapter.content.item;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Resin applies to a piston face or forms a thin sheet on a solid upper surface. */
public final class ResinItem extends LegacyTranslatedItem {
    public ResinItem(Properties properties) { super("resin", properties); }
    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel(); var player = context.getPlayer(); var pos = context.getClickedPos();
        var face = context.getClickedFace(); var stack = context.getItemInHand();
        if (player == null || !player.mayBuild() || !level.mayInteract(player, pos)
                || !player.mayUseItemAt(pos, face, stack)) return InteractionResult.PASS;
        BlockState state = level.getBlockState(pos);
        var target = pos;
        BlockState replacement;
        if (state.is(Blocks.PISTON) && state.getValue(PistonBaseBlock.FACING) == face) {
            // An extended vanilla piston has a separate head block; never leave an inconsistent pair.
            if (state.getValue(PistonBaseBlock.EXTENDED)) return InteractionResult.PASS;
            replacement = Blocks.STICKY_PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, face);
        } else {
            if (face != Direction.UP) return InteractionResult.PASS;
            target = pos.above();
            if (level.isOutsideBuildHeight(target) || !level.isEmptyBlock(target)) return InteractionResult.PASS;
            replacement = IC2ContentRegistries.block("resin_sheet").get().defaultBlockState();
            if (!replacement.canSurvive(level, target) || !level.mayInteract(player,target)
                    || !player.mayUseItemAt(target,face,stack)) return InteractionResult.PASS;
        }
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!level.setBlock(target,replacement,3)) return InteractionResult.FAIL;
        if (!player.getAbilities().instabuild) stack.shrink(1);
        return InteractionResult.CONSUME;
    }
}
