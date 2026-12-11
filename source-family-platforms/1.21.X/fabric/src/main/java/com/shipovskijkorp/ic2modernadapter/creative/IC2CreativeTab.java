package com.shipovskijkorp.ic2modernadapter.creative;

import com.shipovskijkorp.ic2modernadapter.content.OriginalCreativeTabLayout;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;

/** Registers the release and development tabs in a stable order. */
public final class IC2CreativeTab {
    private static boolean registered;

    public static synchronized void register() {
        if (registered) return;
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("ic2"), create(false));
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("ic2_dev"), create(true));
        registered = true;
    }

    private static CreativeModeTab create(boolean development) {
        return FabricItemGroup.builder()
                .title(Component.translatable(development ? CreativeTabContent.DEV_TITLE_TRANSLATION_KEY
                        : OriginalCreativeTabLayout.TITLE_TRANSLATION_KEY))
                .icon(() -> IC2CreativeItems.icon(development))
                .displayItems((parameters, output) -> IC2CreativeItems.displayItems(output, development))
                .build();
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("ic2ma", path);
    }

    private IC2CreativeTab() {}
}
