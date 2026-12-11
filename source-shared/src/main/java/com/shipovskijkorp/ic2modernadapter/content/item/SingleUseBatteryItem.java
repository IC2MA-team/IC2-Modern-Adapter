package com.shipovskijkorp.ic2modernadapter.content.item;

import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageItemHooks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class SingleUseBatteryItem extends LegacyTranslatedItem {
    public SingleUseBatteryItem(Properties properties) { super("single_use_battery", properties); }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        long transferred = SingleUseBatteryRules.distribute(EuStorageItemHooks.SINGLE_USE_BATTERY_EU, (slot, remaining) -> {
            ItemStack target = player.getInventory().getItem((int)slot);
            return target == held ? 0 : EuItemManager.charge(target, remaining, 1, true, level.isClientSide());
        });
        if (transferred == 0) return InteractionResultHolder.pass(held);
        if (!level.isClientSide()) { held.shrink(1); player.getInventory().setChanged(); }
        return InteractionResultHolder.sidedSuccess(held,level.isClientSide());
    }
}
