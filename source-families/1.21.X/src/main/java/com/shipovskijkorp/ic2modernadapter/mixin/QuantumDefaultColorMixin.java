package com.shipovskijkorp.ic2modernadapter.mixin;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.SuitArmor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DyedItemColor.class)
public abstract class QuantumDefaultColorMixin {
    @Inject(method = "getOrDefault", at = @At("HEAD"), cancellable = true)
    private static void ic2ma$whiteQuantum(ItemStack stack, int fallback, CallbackInfoReturnable<Integer> cir) {
        if (SuitArmor.quantum(stack) && !stack.has(DataComponents.DYED_COLOR)) cir.setReturnValue(0xFFFFFF);
    }
}
