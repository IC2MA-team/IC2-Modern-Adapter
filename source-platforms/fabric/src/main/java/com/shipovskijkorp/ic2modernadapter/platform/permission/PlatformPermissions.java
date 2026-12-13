package com.shipovskijkorp.ic2modernadapter.platform.permission;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;

/** Asks the native protection hook as the actual player. No synthetic owner or ACL. */
public final class PlatformPermissions {
    private PlatformPermissions() {}
    public static boolean mayBreak(ServerPlayer player, BlockPos pos, BlockState state) {
        var level = player.serverLevel();
        return PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, player, pos, state, level.getBlockEntity(pos));
    }
}
