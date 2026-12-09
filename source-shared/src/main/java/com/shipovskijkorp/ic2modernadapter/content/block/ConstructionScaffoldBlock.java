package com.shipovskijkorp.ic2modernadapter.content.block;

import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import com.shipovskijkorp.ic2modernadapter.recipe.LegacyRecipeRuntime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Original material upgrade of supported wooden and iron scaffold pillars. */
public class ConstructionScaffoldBlock extends Block {
    public ConstructionScaffoldBlock(Properties properties) {
        super(properties);
    }

    protected boolean tryReinforce(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
        if (player.isShiftKeyDown() || stack.isEmpty() || !level.mayInteract(player, pos)) return false;
        String path = com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.blockPath(state);
        int cost;
        String output;
        if ("wood_scaffold".equals(path) && LegacyRecipeRuntime.matchesIngredient("ore:stickWood", stack)) {
            cost = 2;
            output = "reinforced_wood_scaffold";
        } else if ("iron_scaffold".equals(path) && "iron_fence".equals(IC2Stacks.path(stack))) {
            cost = 1;
            output = "reinforced_iron_scaffold";
        } else return false;
        if (stack.getCount() < cost) return false;
        BlockPos below = pos.below();
        while (!level.isOutsideBuildHeight(below) && level.getBlockState(below).getBlock() instanceof ConstructionScaffoldBlock) below = below.below();
        if (level.isOutsideBuildHeight(below) || !level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) return false;
        if (level.isClientSide()) return true;
        if (!level.setBlock(pos, ConstructionFoamBlock.stateFor(output), Block.UPDATE_ALL)) return false;
        if (!player.getAbilities().instabuild) stack.shrink(cost);
        return true;
    }
}
