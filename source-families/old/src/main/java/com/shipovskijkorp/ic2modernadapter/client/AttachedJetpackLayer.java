package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.energy.item.AttachedJetpackEnergy;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;

/** The attachment remains visible over the original chest armor, including third-person players. */
public final class AttachedJetpackLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.tryParse("ic2ma:textures/models/armor/jetpack_layer_1.png");
    private final HumanoidModel<AbstractClientPlayer> model = new HumanoidModel<>(LayerDefinition.create(
            HumanoidModel.createMesh(new CubeDeformation(1.15F), 0F), 64, 32).bakeRoot());
    public AttachedJetpackLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }
    @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
            float limbSwing, float limbAmount, float partialTick, float age, float headYaw, float headPitch) {
        if (!AttachedJetpackEnergy.attached(player.getItemBySlot(EquipmentSlot.CHEST))) return;
        getParentModel().copyPropertiesTo(model);
        model.setAllVisible(false);
        model.body.visible = model.rightArm.visible = model.leftArm.visible = true;
        var buffer = buffers.getBuffer(RenderType.armorCutoutNoCull(TEXTURE));
        model.renderToBuffer(pose, buffer, light, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
    }
}
