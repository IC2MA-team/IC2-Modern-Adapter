package com.shipovskijkorp.ic2modernadapter.platform.events;
import java.util.function.Consumer;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public final class PlatformEvents {
    private PlatformEvents() {}
    public static void onBlockMenu(BlockMenuResolver resolver) {
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
            if (!(event.getEntity() instanceof ServerPlayer player) || event.getLevel().isClientSide() || player.isShiftKeyDown()) return;
            MenuProvider menu = resolver.resolve(event.getLevel().getBlockEntity(event.getPos()));
            if (menu == null) return;
            player.openMenu(menu);
            event.setCancellationResult(InteractionResult.CONSUME);
            event.setCanceled(true);
        });
    }
    public static void onServerLevelTickEnd(Consumer<Level> listener) {
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post event) -> {
            if (!event.getLevel().isClientSide()) listener.accept(event.getLevel());
        });
    }
    public static void onToolUse(ToolUseHandler handler) {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, (PlayerInteractEvent.RightClickBlock event) -> {
            InteractionResult result = handler.use(new UseOnContext(event.getEntity(), event.getHand(), event.getHitVec()));
            if (result != InteractionResult.PASS) { event.setCancellationResult(result); event.setCanceled(true); }
        });
    }
    public static void onHandledBlockBreak(BlockBreakHandler handler) {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (BlockEvent.BreakEvent event) -> {
            if (!event.isCanceled() && event.getPlayer() instanceof ServerPlayer player
                    && handler.handle(player, event.getPos(), event.getState())) event.setCanceled(true);
        });
    }
}
