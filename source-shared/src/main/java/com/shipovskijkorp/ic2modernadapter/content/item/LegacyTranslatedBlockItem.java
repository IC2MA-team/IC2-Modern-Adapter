package com.shipovskijkorp.ic2modernadapter.content.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

/** BlockItem counterpart of {@link LegacyTranslatedItem}. */
public class LegacyTranslatedBlockItem extends BlockItem {

    public LegacyTranslatedBlockItem(
            String itemPath,
            Block block,
            Properties properties) {
        super(block, properties);
    }




}
