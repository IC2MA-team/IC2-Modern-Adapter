package com.shipovskijkorp.ic2modernadapter.content.item;

import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.level.block.Block;

/** Reinforced door item with the original upward-face placement restriction. */
public final class LegacyTranslatedDoubleHighBlockItem extends DoubleHighBlockItem {

    public LegacyTranslatedDoubleHighBlockItem(
            String itemPath,
            Block block,
            Properties properties) {
        super(block, properties);
    }

    @Override public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
        if (context.getClickedFace() != net.minecraft.core.Direction.UP) return net.minecraft.world.InteractionResult.FAIL;
        return super.useOn(context);
    }
}
