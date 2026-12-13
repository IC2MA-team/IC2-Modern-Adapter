package com.shipovskijkorp.ic2modernadapter.mixin;

import com.shipovskijkorp.ic2modernadapter.resource.IC2RuntimeResources;
import java.util.function.Consumer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Registers the required read-only pack on both vanilla repository domains. */
@Mixin(BuiltInPackSource.class)
abstract class RuntimePackSourceMixin {
    @Shadow @Final private PackType packType;

    @Inject(method = "loadPacks", at = @At("RETURN"))
    private void ic2ma$addRuntimePack(Consumer<Pack> consumer, CallbackInfo ci) {
        IC2RuntimeResources.addRuntimePack(packType, consumer);
    }
}
