package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.content.item.LegacyTranslatedItem;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.network.chat.Component;
import com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeKind;
import com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeFilterMenu;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

/** Direction selection for item and fluid transfer upgrades. */
public final class ReactorUpgradeItem extends LegacyTranslatedItem {
    public ReactorUpgradeItem(Properties properties) { super("upgrade", properties); }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);
        UpgradeKind kind=UpgradeKind.of(com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.itemPath(stack));
        if(kind==null||!kind.advanced())return InteractionResultHolder.pass(stack);
        if(!level.isClientSide()&&player instanceof ServerPlayer server)
            server.openMenu(new SimpleMenuProvider((id,inv,p)->new UpgradeFilterMenu(id,inv,stack,hand),stack.getHoverName()));
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide());
    }
    @Override public InteractionResult useOn(UseOnContext context) {
        var stack = context.getItemInHand();
        UpgradeKind kind=UpgradeKind.of(com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.itemPath(stack));
        if(kind==null||!kind.directional()||context.getPlayer()==null)return InteractionResult.PASS;
        boolean pulling=kind.pulling();
        if (!context.getLevel().isClientSide()) {
            int direction = context.getClickedFace().get3DDataValue()+1;
            var data = IC2Stacks.electricData(stack);
            if (data.getByte("dir") == direction) direction = 0;
            if (direction == 0) data.remove("dir"); else data.putByte("dir", (byte)direction);
            IC2Stacks.setElectricData(stack,data);
            String key = switch (direction) {
                case 1 -> "ic2ma.dir.bottom"; case 2 -> "ic2ma.dir.top"; case 3 -> "ic2ma.dir.north";
                case 4 -> "ic2ma.dir.south"; case 5 -> "ic2ma.dir.west"; case 6 -> "ic2ma.dir.east";
                default -> "ic2ma.tooltip.upgrade.ejector.anyside";
            };
            context.getPlayer().displayClientMessage(Component.translatable(pulling
                    ? "ic2ma.tooltip.upgrade.pulling" : "ic2ma.tooltip.upgrade.ejector", Component.translatable(key)), true);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }
}
