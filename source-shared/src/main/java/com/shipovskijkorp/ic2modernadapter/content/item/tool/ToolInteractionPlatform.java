package com.shipovskijkorp.ic2modernadapter.content.item.tool;
import com.shipovskijkorp.ic2modernadapter.platform.events.PlatformEvents;
import com.shipovskijkorp.ic2modernadapter.platform.permission.PlatformPermissions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

/** Shared painter, wrench and chainsaw interaction rules. */
public final class ToolInteractionPlatform {
    private ToolInteractionPlatform() {}
    public static void register() {
        PlatformEvents.onHandledBlockBreak(ElectricMiningToolItem::shearBlock);
        PlatformEvents.onToolUse(ToolInteractionPlatform::useBlock);
    }
    private static InteractionResult useBlock(UseOnContext context) {
        var player = context.getPlayer();
        if (player == null || player.isSpectator()) return InteractionResult.PASS;
        var level = context.getLevel(); var stack = context.getItemInHand(); var pos = context.getClickedPos();
        var state = level.getBlockState(pos);
        boolean painter = stack.getItem() instanceof PainterItem && PainterItem.color(stack) != null
                && PaintBlockSupport.supported(state, level.getBlockEntity(pos), PainterItem.color(stack));
        boolean wrench = (stack.getItem() instanceof ClassicWrenchItem || stack.getItem() instanceof ElectricWrenchItem) && WrenchAction.target(state);
        if (painter || wrench) return stack.getItem().useOn(context);
        if (!player.isShiftKeyDown() && com.shipovskijkorp.ic2modernadapter.luminator.AbstractLuminatorBlockEntity.isLuminator(state)
                && level.mayInteract(player, pos)) {
            if (level.isClientSide()) return InteractionResult.SUCCESS;
            if (level.getBlockEntity(pos) instanceof com.shipovskijkorp.ic2modernadapter.luminator.AbstractLuminatorBlockEntity lamp) {
                lamp.activate(stack);
                player.getInventory().setChanged();
                return InteractionResult.CONSUME;
            }
        }
        return InteractionResult.PASS;
    }
    public static boolean mayDismantle(ServerPlayer player, BlockPos pos, BlockState state) {
        return PlatformPermissions.mayBreak(player, pos, state);
    }
}
