package com.shipovskijkorp.ic2modernadapter.platform.events;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

@FunctionalInterface
public interface BlockMenuResolver {
    /** Null means the interaction is not handled. */
    MenuProvider resolve(BlockEntity blockEntity);
}
