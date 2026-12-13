package com.shipovskijkorp.ic2modernadapter.client.render;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shipovskijkorp.ic2modernadapter.explosive.IndustrialPrimedExplosive;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TntMinecartRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class IndustrialExplosiveRenderer extends EntityRenderer<IndustrialPrimedExplosive> {
    private final BlockRenderDispatcher blocks;
    public IndustrialExplosiveRenderer(EntityRendererProvider.Context context) {super(context);shadowRadius=.5F;blocks=context.getBlockRenderDispatcher();}
    @Override public ResourceLocation getTextureLocation(IndustrialPrimedExplosive entity) {return TextureAtlas.LOCATION_BLOCKS;}
    @Override public void render(IndustrialPrimedExplosive entity,float yaw,float tick,PoseStack pose,MultiBufferSource buffers,int light) {
        pose.pushPose();pose.translate(0,.5,0);
        float left=entity.getFuse()-tick+1;
        if(left<10) {float f=1-Mth.clamp(left/10,0,1);f=f*f*f*f;pose.scale(1+f*.3F,1+f*.3F,1+f*.3F);}
        pose.mulPose(Axis.YP.rotationDegrees(-90));pose.translate(-.5,-.5,.5);pose.mulPose(Axis.YP.rotationDegrees(90));
        TntMinecartRenderer.renderWhiteSolidBlock(blocks,entity.renderState(),pose,buffers,light,entity.getFuse()/5%2==0);
        pose.popPose();super.render(entity,yaw,tick,pose,buffers,light);
    }
}
