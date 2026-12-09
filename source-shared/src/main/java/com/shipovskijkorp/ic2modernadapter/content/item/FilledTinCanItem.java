package com.shipovskijkorp.ic2modernadapter.content.item;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorConsumables;
import com.shipovskijkorp.ic2modernadapter.registry.IC2VariantStacks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class FilledTinCanItem extends LegacyTranslatedItem {
    public FilledTinCanItem(Properties properties) { super("filled_tin_can", properties, IC2VariantStacks::variantKey); }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!player.getFoodData().needsFood()) return InteractionResultHolder.pass(player.getItemInHand(hand));
        int slot = hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : 40;
        if (level.isClientSide() || ArmorConsumables.eatCans(player, slot))
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }
}
