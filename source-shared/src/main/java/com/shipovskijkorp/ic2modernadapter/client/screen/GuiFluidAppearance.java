package com.shipovskijkorp.ic2modernadapter.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

record GuiFluidAppearance(TextureAtlasSprite sprite, int argb) {
    static TextureAtlasSprite sprite(ResourceLocation texture) {
        var atlas=Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        return atlas.apply(texture==null?ResourceLocation.tryParse("minecraft:missingno"):texture);
    }
    static GuiFluidAppearance missing() {
        return new GuiFluidAppearance(sprite(null),0xffffffff);
    }
}
