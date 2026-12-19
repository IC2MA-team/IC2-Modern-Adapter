package com.shipovskijkorp.ic2modernadapter.content.item.tool;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

final class NewWrenchDamage {
    private NewWrenchDamage() {}

    static void apply(ItemStack stack, int amount, LivingEntity user) {
        stack.hurtAndBreak(amount, user, living -> living.broadcastBreakEvent(net.minecraft.world.InteractionHand.MAIN_HAND));
    }
}
