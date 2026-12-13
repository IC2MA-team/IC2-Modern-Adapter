package com.shipovskijkorp.ic2modernadapter.mixin;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.SuitArmorProtection;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class SuitArmorDamageMixin {
    @ModifyVariable(method = "getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float ic2ma$specialArmor(float amount, DamageSource source) {
        return SuitArmorProtection.reduce((LivingEntity) (Object) this, source, amount);
    }
}
