package com.shipovskijkorp.ic2modernadapter.mixin;

import com.shipovskijkorp.ic2modernadapter.client.screen.OriginalArchiveScreen;
import com.shipovskijkorp.ic2modernadapter.resource.IC2RuntimeResources;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Minecraft.class)
abstract class OriginalArchiveScreenMixin {
    @Shadow public Screen screen;

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen ic2ma$keepArchiveScreen(Screen next) {
        if (next instanceof OriginalArchiveScreen) return next;
        if (screen instanceof OriginalArchiveScreen installer) return installer;
        if (next instanceof TitleScreen && IC2RuntimeResources.clientStartupBlocked()) {
            return new OriginalArchiveScreen();
        }
        return next;
    }
}
