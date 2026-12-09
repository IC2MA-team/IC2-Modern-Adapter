package com.shipovskijkorp.ic2modernadapter.platform.events;
import java.util.function.Consumer;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public final class PlatformEvents {
    private PlatformEvents() {}
    public static void onBlockMenu(BlockMenuResolver resolver) {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (player.isShiftKeyDown()) return InteractionResult.PASS;
            MenuProvider menu = resolver.resolve(level.getBlockEntity(hit.getBlockPos()));
            if (menu == null) return InteractionResult.PASS;
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) serverPlayer.openMenu(menu);
            return InteractionResult.sidedSuccess(level.isClientSide());
        });
    }
    public static void onServerLevelTickEnd(Consumer<Level> listener) {
        ServerTickEvents.END_WORLD_TICK.register(listener::accept);
    }
    public static void onToolUse(ToolUseHandler handler) {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> handler.use(new UseOnContext(player, hand, hit)));
    }
    public static void onHandledBlockBreak(BlockBreakHandler handler) {
        ResourceLocation phase = Objects.requireNonNull(ResourceLocation.tryParse("ic2ma:chainsaw_shearing"));
        PlayerBlockBreakEvents.BEFORE.addPhaseOrdering(net.fabricmc.fabric.api.event.Event.DEFAULT_PHASE, phase);
        PlayerBlockBreakEvents.BEFORE.register(phase, (world, player, pos, state, entity) ->
                !(player instanceof ServerPlayer server) || !handler.handle(server, pos, state));
    }
}
