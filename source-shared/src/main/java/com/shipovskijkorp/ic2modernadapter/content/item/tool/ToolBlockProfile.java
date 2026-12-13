package com.shipovskijkorp.ic2modernadapter.content.item.tool;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Shared block compatibility policy for mining and shearing callbacks. */
final class ToolBlockProfile {
    private ToolBlockProfile() {}
    static boolean effective(ElectricToolRules rules, BlockState state) {
        if (rules.drill()) return state.is(BlockTags.MINEABLE_WITH_PICKAXE) || state.is(BlockTags.MINEABLE_WITH_SHOVEL);
        return switch (rules) {
            case CHAINSAW -> state.is(BlockTags.MINEABLE_WITH_AXE) || state.is(BlockTags.LEAVES) || state.is(BlockTags.WOOL)
                    || state.is(Blocks.COBWEB) || state.is(Blocks.VINE) || state.is(Blocks.GLOW_LICHEN)
                    || state.is(Blocks.REDSTONE_WIRE) || state.is(Blocks.TRIPWIRE) || state.is(Blocks.PUMPKIN)
                    || state.is(Blocks.CARVED_PUMPKIN) || state.is(Blocks.MELON) || shearable(state);
            case ELECTRIC_HOE -> state.is(BlockTags.MINEABLE_WITH_HOE);
            case NANO_SABER -> state.is(Blocks.COBWEB);
            default -> false;
        };
    }
    static boolean shearable(BlockState state) {
        return state.is(BlockTags.LEAVES) || state.is(Blocks.COBWEB) || state.is(Blocks.VINE)
                || state.is(Blocks.GLOW_LICHEN) || state.is(Blocks.DEAD_BUSH) || state.is(Blocks.FERN)
                || state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS) || state.is(Blocks.TRIPWIRE)
                || state.is(Blocks.HANGING_ROOTS) || state.is(Blocks.NETHER_SPROUTS)
                || state.getBlock() instanceof com.shipovskijkorp.ic2modernadapter.content.block.RubberLeavesBlock
                || ToolVersionSupport.shortGrass(state);
    }
}
