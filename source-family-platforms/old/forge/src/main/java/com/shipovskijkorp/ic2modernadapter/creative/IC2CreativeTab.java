package com.shipovskijkorp.ic2modernadapter.creative;

import com.shipovskijkorp.ic2modernadapter.content.OriginalCreativeTabLayout;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

/** Registers the release and development tabs in a stable order. */
public final class IC2CreativeTab {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "ic2ma");

    static {
        TABS.register("ic2", () -> create(false));
        TABS.register("ic2_dev", () -> create(true));
    }

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }

    private static CreativeModeTab create(boolean development) {
        return CreativeModeTab.builder()
                .title(Component.translatable(development ? CreativeTabContent.DEV_TITLE_TRANSLATION_KEY
                        : OriginalCreativeTabLayout.TITLE_TRANSLATION_KEY))
                .icon(() -> IC2CreativeItems.icon(development))
                .displayItems((parameters, output) -> IC2CreativeItems.displayItems(output, development))
                .build();
    }

    private IC2CreativeTab() {}
}
