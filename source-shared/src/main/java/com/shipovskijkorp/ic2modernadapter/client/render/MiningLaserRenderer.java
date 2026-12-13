package com.shipovskijkorp.ic2modernadapter.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.shipovskijkorp.ic2modernadapter.laser.MiningLaserBolt;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** Crossed luminous quads use the original texture only from the user's in-memory resource pack. */
public final class MiningLaserRenderer extends EntityRenderer<MiningLaserBolt> {
    private static final ResourceLocation TEXTURE = ResourceLocation.tryParse("ic2ma:textures/models/laser.png");
    public MiningLaserRenderer(EntityRendererProvider.Context context) { super(context); shadowRadius = 0; }
    @Override public ResourceLocation getTextureLocation(MiningLaserBolt entity) { return TEXTURE; }
    @Override public void render(MiningLaserBolt entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        var velocity = entity.getDeltaMovement();
        if (velocity.lengthSqr() < 1e-8) return;
        pose.pushPose();
        // Local +X follows the travel vector.
        pose.mulPose(Axis.YP.rotationDegrees((float)Math.toDegrees(Math.atan2(-velocity.z, velocity.x))));
        pose.mulPose(Axis.ZP.rotationDegrees((float)Math.toDegrees(Math.atan2(velocity.y, Math.hypot(velocity.x, velocity.z)))));
        pose.mulPose(Axis.XP.rotationDegrees(45));
        pose.scale(.05625F,.05625F,.05625F);
        pose.translate(-4,0,0);
        VertexConsumer vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        quad(pose, vertices, new float[]{-7,-2,-2, -7,-2,2, -7,2,2, -7,2,-2}, .15625F, .15625F, .3125F, -1,0,0);
        // No-cull quads need just two perpendicular planes, not duplicate back faces.
        for (int i = 0; i < 2; i++) {
            quad(pose, vertices, new float[]{-8,-2,0, 8,-2,0, 8,2,0, -8,2,0}, .5F, 0, .15625F, 0,0,1);
            pose.mulPose(Axis.XP.rotationDegrees(90));
        }
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }
    private static void quad(PoseStack pose, VertexConsumer out, float[] p, float u, float v0, float v1, float nx, float ny, float nz) {
        for (int i=0;i<4;i++) LaserRenderVertex.put(pose.last(), out, p[3*i],p[3*i+1],p[3*i+2], i==1||i==2?u:0, i<2?v0:v1, nx,ny,nz);
    }
}
