package com.shipovskijkorp.ic2modernadapter.client.render;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shipovskijkorp.ic2modernadapter.boat.IndustrialBoat;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;

public final class IndustrialBoatRenderer extends EntityRenderer<IndustrialBoat> {
    private final BoatModel model;
    public IndustrialBoatRenderer(EntityRendererProvider.Context context) {
        super(context);shadowRadius=.8F;model=new BoatModel(context.bakeLayer(ModelLayers.createBoatModelName(Boat.Type.OAK)));
    }
    @Override public ResourceLocation getTextureLocation(IndustrialBoat boat) {
        return ResourceLocation.tryParse("ic2ma:textures/models/ic2ma_boat_"+boat.kind().texture+".png");
    }
    @Override public void render(IndustrialBoat boat,float yaw,float tick,PoseStack pose,MultiBufferSource buffers,int light) {
        pose.pushPose();pose.translate(0,.375,0);pose.mulPose(Axis.YP.rotationDegrees(180-yaw));
        float hurt=boat.getHurtTime()-tick,damage=Math.max(0,boat.getDamage()-tick);
        if(hurt>0)pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurt)*hurt*damage/10*boat.getHurtDir()));
        pose.scale(-1,-1,1);pose.mulPose(Axis.YP.rotationDegrees(90));
        model.setupAnim(boat,tick,0,-.1F,0,0);
        model.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(boat))),light,OverlayTexture.NO_OVERLAY,1F,1F,1F,1F);
        if(!boat.isUnderWater())model.waterPatch().render(pose,buffers.getBuffer(RenderType.waterMask()),light,OverlayTexture.NO_OVERLAY);
        pose.popPose();super.render(boat,yaw,tick,pose,buffers,light);
    }
}
