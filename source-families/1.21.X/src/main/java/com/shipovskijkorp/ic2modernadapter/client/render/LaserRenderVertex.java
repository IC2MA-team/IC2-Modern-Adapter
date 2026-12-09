package com.shipovskijkorp.ic2modernadapter.client.render;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;

final class LaserRenderVertex {
    private LaserRenderVertex() {}
    static void put(PoseStack.Pose pose, VertexConsumer out, float x,float y,float z,float u,float v,float nx,float ny,float nz) {
        out.addVertex(pose.pose(), x, y, z).setColor(255,255,255,255).setUv(u,v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose,nx,ny,nz);
    }
}
