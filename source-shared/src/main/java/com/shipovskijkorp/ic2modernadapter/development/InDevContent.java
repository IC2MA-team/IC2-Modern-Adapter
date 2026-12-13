package com.shipovskijkorp.ic2modernadapter.development;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.shipovskijkorp.ic2modernadapter.content.NativeContent;
import com.shipovskijkorp.ic2modernadapter.creative.CreativeVisibility;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Central list of creative-visible item identities that are still considered unfinished.
 *
 * <p>Every entry is a native IC2MA item registry ID eligible for a creative tab. A marker indicates missing or materially
 * incomplete gameplay, not merely a missing integration test or an unfinished unrelated machine.
 * Plain crafting materials do not require a custom item class.</p>
 */
public final class InDevContent {
    public static final String RESOURCE = "/ic2ma/development/in-dev-content.json";

    private static final Gson GSON = new GsonBuilder().create();
    private static final InDevManifest MANIFEST = load();
    private static final Set<String> ITEM_IDS = Set.copyOf(MANIFEST.items);

    public static boolean isItem(String namespace, String path) {
        return ITEM_IDS.contains(namespace + ":" + path);
    }

    public static boolean isItem(String registryId) {
        return ITEM_IDS.contains(registryId);
    }

    public static Set<String> items() {
        return ITEM_IDS;
    }

    private static InDevManifest load() {
        try (InputStream stream = InDevContent.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("Missing bundled in-dev content list: " + RESOURCE);
            }
            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                InDevManifest manifest = GSON.fromJson(reader, InDevManifest.class);
                validate(manifest);
                return manifest;
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read bundled in-dev content list", e);
        }
    }

    private static void validate(InDevManifest manifest) {
        Objects.requireNonNull(manifest, "in-dev manifest");
        Objects.requireNonNull(manifest.items, "in-dev items");
        Set<String> unique = new LinkedHashSet<>();
        for (String id : manifest.items) {
            if (id == null || id.isBlank()) {
                throw new IllegalStateException("Blank item ID in " + RESOURCE);
            }
            int separator = id.indexOf(':');
            if (separator <= 0 || separator == id.length() - 1 || separator != id.lastIndexOf(':')) {
                throw new IllegalStateException("Invalid item registry ID in " + RESOURCE + ": " + id);
            }
            if (!id.equals(id.toLowerCase(java.util.Locale.ROOT))) {
                throw new IllegalStateException("In-dev item registry ID must be lowercase: " + id);
            }
            if (!unique.add(id)) {
                throw new IllegalStateException("Duplicate in-dev item registry ID: " + id);
            }
        }

        Set<String> registered = new LinkedHashSet<>();
        NativeContent.items().forEach(entry -> registered.add(NativeContent.NAMESPACE + ":" + entry.id()));
        Set<String> unknown = new LinkedHashSet<>(unique);
        unknown.removeAll(registered);
        if (!unknown.isEmpty()) throw new IllegalStateException("Unknown development IDs: " + unknown);

        // Validate against the independent catalogue, not the tab partition.
        Set<String> hidden = new LinkedHashSet<>(unique);
        hidden.removeIf(id -> CreativeVisibility.isVisible(NativeContent.NAMESPACE,
                id.substring(id.indexOf(':') + 1)));
        if (!hidden.isEmpty()) throw new IllegalStateException("Hidden development IDs: " + hidden);
    }

    private static final class InDevManifest {
        private List<String> items;
    }

    private InDevContent() {
    }
}
