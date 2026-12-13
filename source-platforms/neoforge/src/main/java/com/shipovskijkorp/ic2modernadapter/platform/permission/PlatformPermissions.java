package com.shipovskijkorp.ic2modernadapter.platform.permission;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Asks the native protection hook as the actual player. No synthetic owner or ACL. */
public final class PlatformPermissions {
    private PlatformPermissions() {}
    public static boolean mayBreak(ServerPlayer player, BlockPos pos, BlockState state) {
        var event = new BlockEvent.BreakEvent(player.level(), pos, state, player);
        NeoForge.EVENT_BUS.post(event);
        return !event.isCanceled();
    }
}
