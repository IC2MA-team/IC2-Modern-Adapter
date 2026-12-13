package com.shipovskijkorp.ic2modernadapter.creative;

import com.shipovskijkorp.ic2modernadapter.content.NativeContent;
import com.shipovskijkorp.ic2modernadapter.development.InDevContent;
import java.util.List;

/** Partitions the native catalogue into the release and development tabs. */
public final class CreativeTabContent {
    public static final String TITLE_TRANSLATION_KEY = "itemGroup.IC2";
    public static final String DEV_TITLE_TRANSLATION_KEY = "itemGroup.ic2ma.dev";
    public static final String ICON_ITEM_PATH = "mining_laser";

    public static boolean isVisible(String namespace, String path) {
        return CreativeVisibility.isVisible(namespace, path);
    }

    public static boolean belongsToTab(String namespace, String path, boolean development) {
        return CreativeVisibility.isVisible(namespace, path) && InDevContent.isItem(namespace, path) == development;
    }

    public static List<String> paths(boolean development) {
        return CreativeVisibility.orderedStaticItems().stream()
                .filter(path -> InDevContent.isItem(NativeContent.NAMESPACE, path) == development)
                .toList();
    }

    private CreativeTabContent() {}
}
