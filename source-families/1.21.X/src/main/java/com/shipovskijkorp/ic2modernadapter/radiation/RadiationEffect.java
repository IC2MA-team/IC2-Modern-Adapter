package com.shipovskijkorp.ic2modernadapter.radiation;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.HazmatSuit;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Inventory radiation effect with periodic damage and localized display. */
public final class RadiationEffect extends MobEffect {
    public RadiationEffect() {
        super(MobEffectCategory.HARMFUL, 5_149_489);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (HazmatSuit.hasCompleteSuit(entity)) {
            return true;
        }
        entity.hurt(RadiationDamage.source(entity), RadiationRules.damage(amplifier));
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return RadiationRules.ticks(duration, amplifier);
    }

    @Override
    public String getDescriptionId() {
        return "ic2ma.potion.radiation";
    }
}
