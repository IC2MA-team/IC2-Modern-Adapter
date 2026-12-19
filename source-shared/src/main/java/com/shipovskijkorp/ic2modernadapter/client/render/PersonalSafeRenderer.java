package com.shipovskijkorp.ic2modernadapter.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import com.shipovskijkorp.ic2modernadapter.storage.PersonalSafeBlock;
import com.shipovskijkorp.ic2modernadapter.storage.PersonalSafeBlockEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The door swings independently of the static casing model. */
public final class PersonalSafeRenderer implements BlockEntityRenderer<PersonalSafeBlockEntity> {
    private static final ResourceLocation DOOR_TEXTURE = ResourceLocation.tryParse("ic2ma:textures/models/newsafe.png");
    private static final float HINGE_X = 13.5F / 16F;
    private static final float HINGE_Z = 2.5F / 16F;
    private final ModelPart door;

    public PersonalSafeRenderer(BlockEntityRendererProvider.Context context) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("door", CubeListBuilder.create().texOffs(30, 0).mirror()
                .addBox(2, 1, 2, 12, 14, 1), PartPose.ZERO);
        door = LayerDefinition.create(mesh, 64, 64).bakeRoot().getChild("door");
    }

    @SuppressWarnings("unchecked")
    public static BlockEntityType<PersonalSafeBlockEntity> type() {
        return (BlockEntityType<PersonalSafeBlockEntity>) IC2ContentRegistries.blockEntityType(PersonalSafeBlock.PATH).get();
    }

    @Override public void render(PersonalSafeBlockEntity safe, float tickDelta, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - safe.getBlockState().getValue(MachineFacingBlock.FACING).toYRot()));
        pose.translate(HINGE_X - 0.5, 0, HINGE_Z - 0.5);
        float closed = 1 - safe.doorFraction(tickDelta);
        pose.mulPose(Axis.YP.rotationDegrees(-90 * (1 - closed * closed * closed)));
        pose.translate(-HINGE_X, 0, -HINGE_Z);
        door.render(pose, buffers.getBuffer(RenderType.entityCutout(DOOR_TEXTURE)), light, overlay);
        pose.popPose();
    }
}
