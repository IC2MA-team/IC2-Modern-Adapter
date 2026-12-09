package com.shipovskijkorp.ic2modernadapter.mixin;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.QuantumMotion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class QuantumPlayerTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void ic2ma$quantumTick(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) QuantumMotion.serverTick(player);
    }
}
