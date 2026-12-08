package com.shipovskijkorp.ic2modernadapter.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shipovskijkorp.ic2modernadapter.fluid.Ic2FluidSpec;
import com.shipovskijkorp.ic2modernadapter.fluid.Ic2WorldFluid;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

@net.neoforged.fml.common.EventBusSubscriber(modid="ic2_modern_adapter", value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class FluidClientRegistration {
    @net.neoforged.bus.api.SubscribeEvent
    public static void setup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (Ic2FluidSpec spec : Ic2FluidSpec.values()) {
                ItemBlockRenderTypes.setRenderLayer(IC2ContentRegistries.fluid(spec.path()).get(), RenderType.translucent());
                ItemBlockRenderTypes.setRenderLayer(IC2ContentRegistries.flowingFluid(spec.path()).get(), RenderType.translucent());
            }
        });
    }
    @net.neoforged.bus.api.SubscribeEvent
    public static void extensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
        for (Ic2FluidSpec spec : Ic2FluidSpec.values()) event.registerFluidType(new Extensions(spec), IC2ContentRegistries.fluidType(spec.path()).get());
    }
    public static final class Extensions implements IClientFluidTypeExtensions {
        private final Ic2FluidSpec spec;
        public Extensions(Ic2FluidSpec spec) { this.spec=spec; }
        @Override public ResourceLocation getStillTexture() { return ResourceLocation.parse(spec.stillTexture()); }
        @Override public ResourceLocation getFlowingTexture() { return ResourceLocation.parse(spec.flowTexture()); }
        @Override public boolean renderFluid(FluidState state, BlockAndTintGetter world, BlockPos pos, VertexConsumer consumer, BlockState block) {
            renderState(world,pos,state,consumer);
            return true;
        }
    }
    public static void renderState(BlockAndTintGetter world, BlockPos pos, FluidState state, VertexConsumer consumer) {
        if (!(state.getType() instanceof Ic2WorldFluid fluid)) return;
        var atlas = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        render(world,pos,state,consumer,atlas.apply(ResourceLocation.parse(fluid.spec().stillTexture())),atlas.apply(ResourceLocation.parse(fluid.spec().flowTexture())));
    }
    public static void render(BlockAndTintGetter world, BlockPos pos, FluidState state, VertexConsumer consumer, TextureAtlasSprite still, TextureAtlasSprite flow) {
        Ic2FluidMesh.render(world,pos,state,still,flow,(x,y,z,u,v,shade,light,nx,ny,nz) ->
            consumer.addVertex(x,y,z).setColor(shade,shade,shade,1f).setUv(u,v).setLight(light).setNormal(nx,ny,nz));
    }
}
