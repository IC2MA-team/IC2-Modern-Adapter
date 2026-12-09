package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.content.item.LegacyTranslatedItem;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

/** Direction selection for the two functional fluid-transfer upgrades. */
public final class ReactorUpgradeItem extends LegacyTranslatedItem {
    public ReactorUpgradeItem(Properties properties) { super("upgrade", properties); }
    @Override public InteractionResult useOn(UseOnContext context) {
        var stack = context.getItemInHand(); var spec = ReactorPartBlockEntity.upgradeSpec(stack);
        if (spec == null || context.getPlayer() == null) return InteractionResult.PASS;
        if (!context.getLevel().isClientSide()) {
            int direction = context.getClickedFace().get3DDataValue()+1;
            if (spec.direction() == direction) direction = 0;
            var data = IC2Stacks.electricData(stack);
            if (direction == 0) data.remove("dir"); else data.putByte("dir", (byte)direction);
            IC2Stacks.setElectricData(stack,data);
            String key = switch (direction) {
                case 1 -> "ic2ma.dir.bottom"; case 2 -> "ic2ma.dir.top"; case 3 -> "ic2ma.dir.north";
                case 4 -> "ic2ma.dir.south"; case 5 -> "ic2ma.dir.west"; case 6 -> "ic2ma.dir.east";
                default -> "ic2ma.tooltip.upgrade.ejector.anyside";
            };
            context.getPlayer().displayClientMessage(Component.translatable(spec.pulling()
                    ? "ic2ma.tooltip.upgrade.pulling" : "ic2ma.tooltip.upgrade.ejector", Component.translatable(key)), true);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }
}
