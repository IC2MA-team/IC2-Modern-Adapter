package com.shipovskijkorp.ic2modernadapter.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.kinetic.RotorSpec;
import com.shipovskijkorp.ic2modernadapter.power.PowerUnitBlockEntityBase;
import com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Generated rotor mesh, with the texture supplied exclusively by the runtime resource pack. */
public final class KineticRotorRenderer implements BlockEntityRenderer<PowerUnitBlockEntityBase> {
    private final Map<Integer,ModelPart> models=new HashMap<>();
    private final Map<PowerUnitBlockEntityBase,Spin> spins=new WeakHashMap<>();
    private static final class Spin { double lastTime; float angle; Spin(double time){lastTime=time;} }
    public KineticRotorRenderer(BlockEntityRendererProvider.Context context) { }
    @SuppressWarnings("unchecked")
    public static BlockEntityType<PowerUnitBlockEntityBase> type(PowerUnitSpec spec) {
        if(!spec.rotorVisual())throw new IllegalArgumentException("Not a rotor unit: "+spec);
        return (BlockEntityType<PowerUnitBlockEntityBase>)(BlockEntityType<?>)IC2ContentRegistries.blockEntityType(spec.id).get();
    }
    private static ModelPart mesh(int diameter) {
        MeshDefinition mesh=new MeshDefinition();
        float[] pitchX={0.0F,3.1F,4.7F,1.5F};
        float[] pitchY={-0.5F,0.5F,0.0F,0.0F};
        float[] pitchZ={0.0F,0.0F,0.5F,-0.5F};
        for(int i=0;i<4;i++) {
            mesh.getRoot().addOrReplaceChild("blade"+i,CubeListBuilder.create().texOffs(0,0).mirror().addBox(0,0,-4,1,diameter*8,8),
                    PartPose.offsetAndRotation(-8,0,0,pitchX[i],pitchY[i],pitchZ[i]));
        }
        return LayerDefinition.create(mesh,32,256).bakeRoot();
    }
    @Override public void render(PowerUnitBlockEntityBase unit,float partialTick,PoseStack pose,MultiBufferSource buffers,int light,int overlay) {
        int material=unit.rotorMaterial(),diameter=unit.rotorDiameter();
        if(material<0||material>=RotorSpec.values().length||diameter<1||diameter>11||unit.getLevel()==null)return;
        var direction=unit.getBlockState().getValue(MachineFacingBlock.FACING);
        if(!direction.getAxis().isHorizontal())return;
        var rotor=RotorSpec.values()[material];
        ResourceLocation texture=ResourceLocation.tryParse("ic2ma:textures/item/rotor/"+rotor.material+"_rotor_model.png");
        double time=unit.getLevel().getGameTime()+partialTick;
        Spin spin=spins.computeIfAbsent(unit,k->new Spin(time));
        float degreesPerTick = switch (unit.spec()) {
            case WIND, WATER -> 20.0F;
            case WIND_KU -> 50.0F;
            default -> 5.0F;
        };
        spin.angle=(spin.angle+(float)Math.max(0,Math.min(40,time-spin.lastTime))*unit.rotorSpeed()*degreesPerTick)%360;
        spin.lastTime=time;
        pose.pushPose();
        pose.translate(.5,.5,.5);
        pose.mulPose(Axis.YP.rotationDegrees(switch(direction){case NORTH->-90;case EAST->-180;case SOUTH->-270;default->0;}));
        pose.mulPose(Axis.XP.rotationDegrees(spin.angle));
        pose.translate(-.2,0,0);
        models.computeIfAbsent(diameter,KineticRotorRenderer::mesh).render(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(texture)),
                LevelRenderer.getLightColor(unit.getLevel(),unit.getBlockPos().relative(direction)),overlay);
        pose.popPose();
    }
    @Override public boolean shouldRenderOffScreen(PowerUnitBlockEntityBase unit){return true;}
}
