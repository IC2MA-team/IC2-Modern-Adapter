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
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;

public final class FluidClientRegistration {
    public static void register() {
        for (Ic2FluidSpec spec : Ic2FluidSpec.values()) {
            var source = IC2ContentRegistries.fluid(spec.path()).get();
            var flowing = IC2ContentRegistries.flowingFluid(spec.path()).get();
            FluidRenderHandlerRegistry.INSTANCE.register(source, flowing, new Handler(spec));
            BlockRenderLayerMap.INSTANCE.putFluid(source, RenderType.translucent());
            BlockRenderLayerMap.INSTANCE.putFluid(flowing, RenderType.translucent());
        }
    }
    private static final class Handler implements FluidRenderHandler {
        private final Ic2FluidSpec spec;
        private TextureAtlasSprite[] sprites;
        Handler(Ic2FluidSpec spec) { this.spec = spec; }
        @Override public void reloadTextures(TextureAtlas atlas) {
            sprites = new TextureAtlasSprite[]{atlas.getSprite(ResourceLocation.parse(spec.stillTexture())), atlas.getSprite(ResourceLocation.parse(spec.flowTexture()))};
        }
        @Override public TextureAtlasSprite[] getFluidSprites(BlockAndTintGetter world, BlockPos pos, FluidState state) { return sprites; }
        @Override public void renderFluid(BlockPos pos, BlockAndTintGetter world, VertexConsumer consumer, BlockState block, FluidState state) {
            render(world,pos,state,consumer,sprites[0],sprites[1]);
        }
    }
    public static void render(BlockAndTintGetter world, BlockPos pos, FluidState state, VertexConsumer consumer, TextureAtlasSprite still, TextureAtlasSprite flow) {
        Ic2FluidMesh.render(world,pos,state,still,flow,(x,y,z,u,v,shade,light,nx,ny,nz) ->
            consumer.addVertex(x,y,z).setColor(shade,shade,shade,1f).setUv(u,v).setLight(light).setNormal(nx,ny,nz));
    }
}
