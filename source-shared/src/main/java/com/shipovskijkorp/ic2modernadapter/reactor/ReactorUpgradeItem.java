package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.content.item.LegacyTranslatedItem;
import com.shipovskijkorp.ic2modernadapter.registry.IC2VariantStacks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

/** Direction selection for the two functional fluid-transfer upgrades. */
public final class ReactorUpgradeItem extends LegacyTranslatedItem {
    public ReactorUpgradeItem(Properties properties) { super("upgrade", properties, IC2VariantStacks::variantKey); }
    @Override public InteractionResult useOn(UseOnContext context) {
        var stack = context.getItemInHand(); var spec = ReactorPartBlockEntity.upgradeSpec(stack);
        if (spec == null || context.getPlayer() == null) return InteractionResult.PASS;
        if (!context.getLevel().isClientSide()) {
            int direction = context.getClickedFace().get3DDataValue()+1;
            if (spec.direction() == direction) direction = 0;
            var data = IC2VariantStacks.electricData(stack);
            if (direction == 0) data.remove("dir"); else data.putByte("dir", (byte)direction);
            IC2VariantStacks.setElectricData(stack,data);
            String key = switch (direction) {
                case 1 -> "ic2.dir.bottom"; case 2 -> "ic2.dir.top"; case 3 -> "ic2.dir.north";
                case 4 -> "ic2.dir.south"; case 5 -> "ic2.dir.west"; case 6 -> "ic2.dir.east";
                default -> "ic2.tooltip.upgrade.ejector.anyside";
            };
            context.getPlayer().displayClientMessage(Component.translatable(spec.pulling()
                    ? "ic2.tooltip.upgrade.pulling" : "ic2.tooltip.upgrade.ejector", Component.translatable(key)), true);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }
}
