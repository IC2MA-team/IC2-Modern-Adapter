package com.shipovskijkorp.ic2modernadapter.mixin;

import com.shipovskijkorp.ic2modernadapter.client.screen.OriginalArchiveScreen;
import com.shipovskijkorp.ic2modernadapter.resource.IC2RuntimeResources;
import net.minecraft.client.Minecraft;
import net.minecraft.client.quickplay.QuickPlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(QuickPlay.class)
abstract class OriginalArchiveQuickPlayMixin {
    @Inject(method = "connect", at = @At("HEAD"), cancellable = true)
    private static void ic2ma$requireOriginalArchive(CallbackInfo ci) {
        if (IC2RuntimeResources.clientStartupBlocked()) {
            Minecraft.getInstance().setScreen(new OriginalArchiveScreen());
            ci.cancel();
        }
    }
}
