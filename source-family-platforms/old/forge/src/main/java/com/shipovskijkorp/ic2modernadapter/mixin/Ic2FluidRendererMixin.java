package com.shipovskijkorp.ic2modernadapter.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shipovskijkorp.ic2modernadapter.client.FluidClientRegistration;
import com.shipovskijkorp.ic2modernadapter.fluid.Ic2WorldFluid;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LiquidBlockRenderer.class)
public abstract class Ic2FluidRendererMixin {
    @Inject(method="tesselate",at=@At("HEAD"),cancellable=true)
    private void ic2ma$renderFluid(BlockAndTintGetter world, BlockPos pos, VertexConsumer consumer,
                                  BlockState block, FluidState fluid, CallbackInfo ci) {
        if (fluid.getType() instanceof Ic2WorldFluid) {
            FluidClientRegistration.renderState(world,pos,fluid,consumer);
            ci.cancel();
        }
    }
}
