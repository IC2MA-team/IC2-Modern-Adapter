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
    private static final ThreadLocal<Boolean> PERMISSION_QUERY = new ThreadLocal<>();
    private ToolInteractionPlatform() {}
    public static void register() {
        PlatformEvents.onHandledBlockBreak((player,pos,state) -> !Boolean.TRUE.equals(PERMISSION_QUERY.get())
                && (state.getBlock() instanceof com.shipovskijkorp.ic2modernadapter.storage.PersonalSafeBlock
                    || com.shipovskijkorp.ic2modernadapter.energy.cable.CableBlock.stripFoam(player.level(), pos, state)
                    || ElectricMiningToolItem.shearBlock(player,pos,state)));
        PlatformEvents.onToolUse(ToolInteractionPlatform::useBlock);
    }
    private static InteractionResult useBlock(UseOnContext context) {
        var player = context.getPlayer();
        if (player == null || player.isSpectator()) return InteractionResult.PASS;
        var level = context.getLevel(); var stack = context.getItemInHand(); var pos = context.getClickedPos();
        var state = level.getBlockState(pos);
        // Frequency Transmitter is an onItemUseFirst-style tool, not a machine GUI interaction.
        if (stack.getItem() instanceof com.shipovskijkorp.ic2modernadapter.content.item.FrequencyTransmitterItem
                && com.shipovskijkorp.ic2modernadapter.power.TeleporterAccess.isTeleporter(state))
            return stack.getItem().useOn(context);
        boolean painter = stack.getItem() instanceof PainterItem && PainterItem.color(stack) != null
                && PaintBlockSupport.supported(state, level.getBlockEntity(pos), PainterItem.color(stack));
        if (stack.getItem() instanceof NewWrenchItem && NewWrenchItem.isMachine(state))
            return stack.getItem().useOn(context);
        boolean wrench = (stack.getItem() instanceof ClassicWrenchItem || stack.getItem() instanceof ElectricWrenchItem) && WrenchAction.target(state);
        if (stack.getItem() instanceof com.shipovskijkorp.ic2modernadapter.content.item.MfsuUpgradeKitItem
                && com.shipovskijkorp.ic2modernadapter.content.item.MfsuUpgradeKitItem.target(
                    com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageSpec.fromBlockState(state)) != null)
            return stack.getItem().useOn(context);
        if (painter || wrench || stack.getItem() instanceof com.shipovskijkorp.ic2modernadapter.laser.MiningLaserItem)
            return stack.getItem().useOn(context);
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
        return mayBreak(player, pos, state);
    }
    public static boolean isPermissionQuery() { return Boolean.TRUE.equals(PERMISSION_QUERY.get()); }
    /** Permission queries must not run our own chainsaw break handler. */
    public static boolean mayBreak(ServerPlayer player, BlockPos pos, BlockState state) {
        Boolean previous = PERMISSION_QUERY.get();
        PERMISSION_QUERY.set(true);
        try { return PlatformPermissions.mayBreak(player, pos, state); }
        finally { if (previous == null) PERMISSION_QUERY.remove(); else PERMISSION_QUERY.set(previous); }
    }
}
