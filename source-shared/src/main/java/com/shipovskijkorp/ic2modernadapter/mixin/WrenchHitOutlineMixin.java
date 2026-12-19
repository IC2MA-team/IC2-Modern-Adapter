package com.shipovskijkorp.ic2modernadapter.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shipovskijkorp.ic2modernadapter.client.WrenchGridRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
abstract class WrenchHitOutlineMixin {
    @Inject(method = "renderHitOutline", at = @At("TAIL"))
    private void ic2ma$drawWrenchGrid(PoseStack pose, VertexConsumer lines, Entity viewer,
            double cameraX, double cameraY, double cameraZ, BlockPos pos, BlockState state, CallbackInfo ci) {
        WrenchGridRenderer.draw(pose, lines, viewer, cameraX, cameraY, cameraZ, pos, state);
    }
}
