package com.shipovskijkorp.ic2modernadapter.content.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Scrap box with one weighted random reward per opening. */
public final class ScrapBoxItem extends LegacyTranslatedItem {
    public ScrapBoxItem(Properties properties) {
        super("scrap_box", properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            ItemStack drop = ScrapBoxDrops.randomDrop(level.getRandom());
            if (drop.isEmpty() || player.drop(drop, false) == null) return InteractionResultHolder.pass(held);
            if (!player.getAbilities().instabuild) held.shrink(1);
            player.getInventory().setChanged();
        }
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide());
    }
}
