package com.shipovskijkorp.ic2modernadapter.mixin;

import com.shipovskijkorp.ic2modernadapter.radiation.RadiationPlatform;
import java.util.ArrayDeque;
import java.util.Optional;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MilkBucketItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Milk may clear vanilla effects but must not be a free cure for IC2 radiation. */
@Mixin(MilkBucketItem.class)
public abstract class MilkRadiationMixin {
    @Unique private static final ThreadLocal<ArrayDeque<Optional<MobEffectInstance>>> ic2ma$saved =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(method = "finishUsingItem", at = @At("HEAD"))
    private void ic2ma$rememberRadiation(ItemStack stack, Level level, LivingEntity entity,
            CallbackInfoReturnable<ItemStack> cir) {
        if (!level.isClientSide()) ic2ma$saved.get().push(Optional.ofNullable(RadiationPlatform.snapshot(entity)));
    }

    @Inject(method = "finishUsingItem", at = @At("RETURN"))
    private void ic2ma$keepRadiation(ItemStack stack, Level level, LivingEntity entity,
            CallbackInfoReturnable<ItemStack> cir) {
        if (level.isClientSide()) return;
        var saved = ic2ma$saved.get();
        if (!saved.isEmpty()) saved.pop().ifPresent(effect -> RadiationPlatform.restoreAfterMilk(entity, effect));
        if (saved.isEmpty()) ic2ma$saved.remove();
    }
}
