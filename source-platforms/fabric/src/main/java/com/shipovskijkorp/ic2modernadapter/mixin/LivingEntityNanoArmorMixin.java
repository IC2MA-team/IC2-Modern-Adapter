package com.shipovskijkorp.ic2modernadapter.mixin;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.SuitArmorProtection;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityNanoArmorMixin {
    @Inject(method = "causeFallDamage(FFLnet/minecraft/world/damagesource/DamageSource;)Z", at = @At("HEAD"), cancellable = true)
    private void ic2ma$absorbFall(float distance, float multiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (SuitArmorProtection.absorbFall((LivingEntity) (Object) this, distance, multiplier)) cir.setReturnValue(false);
    }
}
