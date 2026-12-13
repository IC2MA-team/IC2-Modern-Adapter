package com.shipovskijkorp.ic2modernadapter.platform.events;
import java.util.function.Consumer;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.TickEvent;

public final class PlatformEvents {
    private PlatformEvents() {}
    public static void onBlockMenu(BlockMenuResolver resolver) {
        MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
            if (!(event.getEntity() instanceof ServerPlayer player) || event.getLevel().isClientSide() || player.isShiftKeyDown()) return;
            MenuProvider menu = resolver.resolve(event.getLevel().getBlockEntity(event.getPos()));
            if (menu == null) return;
            player.openMenu(menu);
            event.setCancellationResult(InteractionResult.CONSUME);
            event.setCanceled(true);
        });
    }
    public static void onServerLevelTickEnd(Consumer<Level> listener) {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.LevelTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END && !event.level.isClientSide()) listener.accept(event.level);
        });
    }
    public static void onToolUse(ToolUseHandler handler) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, (PlayerInteractEvent.RightClickBlock event) -> {
            InteractionResult result = handler.use(new UseOnContext(event.getEntity(), event.getHand(), event.getHitVec()));
            if (result != InteractionResult.PASS) { event.setCancellationResult(result); event.setCanceled(true); }
        });
    }
    public static void onHandledBlockBreak(BlockBreakHandler handler) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (BlockEvent.BreakEvent event) -> {
            if (!event.isCanceled() && event.getPlayer() instanceof ServerPlayer player
                    && handler.handle(player, event.getPos(), event.getState())) event.setCanceled(true);
        });
    }
}
