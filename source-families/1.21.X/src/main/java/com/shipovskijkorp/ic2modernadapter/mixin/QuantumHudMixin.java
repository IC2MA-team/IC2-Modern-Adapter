package com.shipovskijkorp.ic2modernadapter.mixin;

import com.shipovskijkorp.ic2modernadapter.client.QuantumHud;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class QuantumHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void ic2ma$renderQuantum(GuiGraphics graphics, net.minecraft.client.DeltaTracker tick, CallbackInfo ci) {
        QuantumHud.render(graphics);
    }
    @Redirect(method = "renderArmor", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getArmorValue()I"), require = 0)
    private static int ic2ma$displaySuitArmor(Player player) { return QuantumHud.armorDisplay(player); }
}
