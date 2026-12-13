package com.shipovskijkorp.ic2modernadapter.client.render;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;

final class LaserRenderVertex {
    private LaserRenderVertex() {}
    static void put(PoseStack.Pose pose, VertexConsumer out, float x,float y,float z,float u,float v,float nx,float ny,float nz) {
        out.vertex(pose.pose(), x, y, z).color(255,255,255,255).uv(u,v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(),nx,ny,nz).endVertex();
    }
}
