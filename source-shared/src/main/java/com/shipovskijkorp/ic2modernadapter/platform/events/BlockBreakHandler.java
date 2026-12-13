package com.shipovskijkorp.ic2modernadapter.platform.events;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

@FunctionalInterface
public interface BlockBreakHandler {
    /** True means the action handled the break; cancel the ordinary break. */
    boolean handle(ServerPlayer player, BlockPos pos, BlockState state);
}
