package com.shipovskijkorp.ic2modernadapter.fluid;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public final class FluidEffects {
    private FluidEffects() {}
    public static void apply(Ic2FluidSpec spec, Level level, Entity entity) {
        switch (spec) {
            case PAHOEHOE_LAVA -> entity.igniteForSeconds(10);
            case HOT_COOLANT -> entity.igniteForSeconds(30);
            case CONSTRUCTION_FOAM -> effect(entity, MobEffects.MOVEMENT_SLOWDOWN, 300, 2);
            case UU_MATTER -> effect(entity, MobEffects.REGENERATION, 100, 1);
            case STEAM, SUPERHEATED_STEAM -> effect(entity, MobEffects.BLINDNESS, 300, 0);
            case HOT_WATER -> {
                if (entity instanceof LivingEntity living) effect(living,
                    living.getType().is(net.minecraft.tags.EntityTypeTags.UNDEAD) ? MobEffects.WITHER : MobEffects.REGENERATION, 100, level.random.nextInt(2));
            }
            default -> {}
        }
    }
    private static void effect(Entity entity, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int duration, int amplifier) {
        if (entity instanceof LivingEntity living && !living.hasEffect(effect))
            living.addEffect(new MobEffectInstance(effect, duration, amplifier, true, true));
    }
}
