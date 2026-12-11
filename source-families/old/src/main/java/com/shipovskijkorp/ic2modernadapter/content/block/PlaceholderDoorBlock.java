package com.shipovskijkorp.ic2modernadapter.content.block;

import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/** Reinforced iron door: vanilla two-half placement, redstone and destruction semantics. */
public final class PlaceholderDoorBlock extends DoorBlock {
    public PlaceholderDoorBlock(Properties properties) { super(properties, BlockSetType.IRON); }
}
