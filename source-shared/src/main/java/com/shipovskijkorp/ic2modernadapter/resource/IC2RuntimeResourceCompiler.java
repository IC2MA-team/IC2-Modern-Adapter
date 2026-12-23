package com.shipovskijkorp.ic2modernadapter.resource;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shipovskijkorp.ic2modernadapter.content.OriginalContentManifest;
import com.shipovskijkorp.ic2modernadapter.content.ContentIds;
import com.shipovskijkorp.ic2modernadapter.content.VanillaBasalt;
import com.shipovskijkorp.ic2modernadapter.content.OriginalItemModels;
import com.shipovskijkorp.ic2modernadapter.content.OriginalTranslationKeys;
import com.shipovskijkorp.ic2modernadapter.energy.cable.EuCableVariant;
import com.shipovskijkorp.ic2modernadapter.explosive.ExplosiveKind;
import com.shipovskijkorp.ic2modernadapter.worldgen.SilverOreVariant;
import com.shipovskijkorp.ic2modernadapter.fluid.Ic2FluidSpec;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * Compiles the original IC2 1.12 resource tree into a modern in-memory client pack.
 *
 * <p>Original textures, model JSON, sound files and other already-compatible client assets are
 * selected by the client manifest and converted in memory. Legacy Forge-marker blockstates are replaced with ordinary
 * modern blockstates generated from the reference content manifest and the original model mapping.
 * This compiler constructs an in-memory pack and does not itself write the converted resources
 * to disk or load original IC2 classes. Server recipes are prepared by RuntimeRecipeImport.</p>
 */
public final class IC2RuntimeResourceCompiler {
    private static final int LEGACY_MAX_BLOCK_VARIANT = 105;
    private static final String SILVER_MODEL = "ic2:block/ic2ma_generated/silver_ore";
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();
    private static final OriginalContentManifest MANIFEST = OriginalContentManifest.get();
    public static CompiledIc2ResourcePack compileClient(Path gameDirectory, FluidBucketModels bucketModels) throws IOException {
        try (OriginalIc2Archive archive = OriginalIc2Locator.open(gameDirectory, RuntimePackDomain.CLIENT)) {
            return compile(archive, bucketModels);
        }
    }

    static CompiledIc2ResourcePack compile(OriginalIc2Archive archive, FluidBucketModels bucketModels) throws IOException {
        Map<String, byte[]> resources = new LinkedHashMap<>();

        // Only direct visual assets are published; raw legacy states/languages are conversion inputs.
        for (String asset : archive.listAssets()) {
            if (RuntimeResourceManifest.directClientInput(asset)) {
                resources.put(asset, archive.readAsset(asset));
            }
        }

        // The original 1.12 ResourceLocation normalized case; modern resource packs do not.
        for (String gui : List.of("guisolardestiller.png", "guifluidheatgenerator.png", "guisolidheatgenerator.png",
                "guirtheatgenerator.png", "guielectricheatgenerator.png", "guistirlingkineticgenerator.png", "guinuke.png")) {
            String path = "textures/gui/" + gui;
            if (!resources.containsKey(path)) {
                for (String asset : archive.listAssets()) {
                    if (asset.equalsIgnoreCase(path)) {
                        resources.put(path, archive.readAsset(asset));
                        break;
                    }
                }
            }
        }
        compileMiningToolSounds(archive, resources);
        normalizeLegacyTextureLayout(resources);
        resources.remove("models/block/resource/basalt.json");
        resources.remove("textures/block/resource/basalt.png");
        normalizeLegacyArmorTextures(resources);
        for (String boat : List.of("rubber","carbon","electric")) {
            byte[] texture=resources.get("textures/models/boat_"+boat+".png");
            if(texture!=null) resources.put("textures/models/ic2ma_boat_"+boat+".png",BoatTexture.convert(texture));
        }
        normalizeLegacyModelTextures(resources);
        compileSilverOreAssets(resources);
        compileLanguages(archive, resources);

        Map<String, JsonObject> legacyBlockstates = loadLegacyBlockstates(archive);
        compileBlockstates(resources, legacyBlockstates);
        for (Ic2FluidSpec spec : Ic2FluidSpec.values()) bucketModels.compile(spec, resources);
        compileCableBlockstate(resources);
        compileBlockItemModels(resources, legacyBlockstates);
        compileStandaloneItemModels(resources);
        assignCutoutRenderTypes(resources);
        validateOutput(resources);
        flattenContentResources(resources);
        CropVisuals.compile(resources);

        return new CompiledIc2ResourcePack(archive.path(), RuntimePackDomain.CLIENT, resources);
    }

    /** The old IC2 audio manager used direct OGG paths (including upper-case path components).
     * Publish modern sound events without distributing the original audio, and keep source-only
     * archives usable when the optional audio tracks are absent. */
    private static void compileMiningToolSounds(OriginalIc2Archive archive, Map<String, byte[]> output) throws IOException {
        Map<String,String> paths = new LinkedHashMap<>();
        for (String asset : archive.listAssets()) if (asset.toLowerCase(Locale.ROOT).endsWith(".ogg"))
            paths.putIfAbsent(asset.toLowerCase(Locale.ROOT), asset);
        JsonObject events = output.containsKey("sounds.json") ? parseJsonObject(output.get("sounds.json"), "sounds.json") : new JsonObject();
        String[][] sounds = {
            {"ore_scanner", "tools/odscanner", "block.note_block.pling"},
            {"laser_mining", "tools/mininglaser/mininglaser", "entity.firework_rocket.shoot"},
            {"laser_low_focus", "tools/mininglaser/mininglaserlowfocus", "entity.arrow.shoot"},
            {"laser_long_range", "tools/mininglaser/mininglaserlongrange", "entity.firework_rocket.shoot"},
            {"laser_scatter", "tools/mininglaser/mininglaserscatter", "entity.firework_rocket.shoot"},
            {"laser_explosive", "tools/mininglaser/mininglaserexplosive", "entity.firework_rocket.shoot"}
        };
        for (String[] sound : sounds) {
            JsonObject entry = new JsonObject();
            JsonArray variants = new JsonArray();
            String asset = paths.get("sounds/" + sound[1] + ".ogg");
            if (asset != null) {
                String target = "tools/" + sound[0];
                output.put("sounds/" + target + ".ogg", archive.readAsset(asset));
                variants.add("ic2ma:" + target);
            } else {
                JsonObject fallback = new JsonObject();
                fallback.addProperty("name", "minecraft:" + sound[2]);
                fallback.addProperty("type", "event");
                variants.add(fallback);
            }
            entry.add("sounds", variants);
            events.add(sound[0], entry);
        }
        // Source-only archives may not contain the audio track; omit the event in that case.
        String jetpackAsset = paths.get("sounds/tools/jetpack/jetpackloop.ogg");
        if (jetpackAsset != null) {
            output.put("sounds/tools/jetpack_loop.ogg", archive.readAsset(jetpackAsset));
            JsonObject entry = new JsonObject();
            JsonArray variants = new JsonArray();
            variants.add("ic2ma:tools/jetpack_loop");
            entry.add("sounds", variants);
            events.add("jetpack_loop", entry);
        }
        putJson(output, "sounds.json", events);
    }

    /**
     * Moves the old 1.12 texture directories onto the modern item/block atlas layout. Modern
     * Minecraft's atlases discover textures under textures/item and textures/block; IC2 1.12 used
     * the plural textures/items and textures/blocks paths. Keeping the old paths byte-for-byte is
     * therefore not enough even though the PNG files themselves are valid.
     */
    private static void normalizeLegacyTextureLayout(Map<String, byte[]> resources) {
        Map<String, byte[]> moved = new LinkedHashMap<>();
        for (Map.Entry<String, byte[]> entry : List.copyOf(resources.entrySet())) {
            String normalized = normalizeLegacyTexturePath(entry.getKey());
            if (normalized.equals(entry.getKey())) {
                continue;
            }
            moved.put(normalized, entry.getValue());
            resources.remove(entry.getKey());
        }
        moved.forEach(resources::putIfAbsent);
    }

    static String normalizeLegacyTexturePath(String path) {
        if (path.startsWith("textures/blocks/")) {
            return "textures/block/" + path.substring("textures/blocks/".length());
        }
        if (path.startsWith("textures/items/")) {
            return "textures/item/" + path.substring("textures/items/".length());
        }
        return path;
    }


    /** Publishes IC2 1.12 worn-armor layers at the vanilla modern armor texture paths. */
    private static void normalizeLegacyArmorTextures(Map<String, byte[]> resources) throws IOException {
        Map<String, String> layers = Map.ofEntries(
                Map.entry("textures/armor/bronze_1.png", "textures/models/armor/bronze_layer_1.png"),
                Map.entry("textures/armor/bronze_2.png", "textures/models/armor/bronze_layer_2.png"),
                Map.entry("textures/armor/alloy_1.png", "textures/models/armor/alloy_layer_1.png"),
                Map.entry("textures/armor/hazmat_1.png", "textures/models/armor/hazmat_layer_1.png"),
                Map.entry("textures/armor/hazmat_2.png", "textures/models/armor/hazmat_layer_2.png"),
                Map.entry("textures/armor/rubber_1.png", "textures/models/armor/rubber_layer_1.png"));
        for (String name : List.of("advbatpack", "batpack", "energypack", "jetpack", "lappack", "nano", "nightvision", "quantum", "solar")) {
            for (int layer = 1; layer <= 2; layer++) {
                byte[] bytes = resources.get("textures/armor/" + name + "_" + layer + ".png");
                if (bytes != null) resources.putIfAbsent("textures/models/armor/" + name + "_layer_" + layer + ".png", bytes);
            }
        }
        byte[] jetpack = resources.get("textures/models/armor/jetpack_layer_1.png");
        if (jetpack != null) {
            resources.put("textures/models/armor/jetpack_biogas_layer_1.png", JetpackArmorTexture.biogas(jetpack));
        }
        for (int layer = 1; layer <= 2; layer++) {
            byte[] overlay = resources.get("textures/armor/quantum_" + layer + "_overlay.png");
            if (overlay != null) resources.putIfAbsent("textures/models/armor/quantum_layer_" + layer + "_overlay.png", overlay);
        }
        for (Map.Entry<String, String> entry : layers.entrySet()) {
            byte[] data = resources.get(entry.getKey());
            if (data != null) {
                resources.putIfAbsent(entry.getValue(), data);
            }
        }
    }

    /** Rewrites legacy atlas paths and adapts the two liquid sheet sprites. */
    static void normalizeLegacyModelTextures(Map<String, byte[]> resources) {
        List<String> modelPaths = resources.keySet().stream()
                .filter(path -> path.startsWith("models/") && path.endsWith(".json"))
                .toList();
        for (String modelPath : modelPaths) {
            JsonObject model = parseJsonObject(resources.get(modelPath), modelPath);
            boolean changed = rewriteLegacyTextureReferences(model);
            // Liquid sheets are generated item models, not thin block models. Use the vanilla
            // animated flowing sprites while preserving the original parent and item transforms.
            String sheetTexture = switch (modelPath) {
                case "models/item/resource/water_sheet.json" -> "minecraft:block/water_flow";
                case "models/item/resource/lava_sheet.json" -> "minecraft:block/lava_flow";
                default -> null;
            };
            if (sheetTexture != null) {
                requireObject(model, "textures").addProperty("layer0", sheetTexture);
                changed = true;
            }
            if (changed) {
                putJson(resources, modelPath, model);
            }
        }
    }

    private static boolean rewriteLegacyTextureReferences(JsonElement element) {
        boolean changed = false;
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                changed |= rewriteLegacyTextureReferences(child);
            }
            return changed;
        }
        if (!element.isJsonObject()) {
            return false;
        }
        JsonObject object = element.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : List.copyOf(object.entrySet())) {
            JsonElement value = entry.getValue();
            if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                String oldValue = value.getAsString();
                String newValue = normalizeLegacyTextureId(oldValue);
                if (!newValue.equals(oldValue)) {
                    object.addProperty(entry.getKey(), newValue);
                    changed = true;
                }
            } else {
                changed |= rewriteLegacyTextureReferences(value);
            }
        }
        return changed;
    }

    static String normalizeLegacyTextureId(String id) {
        if (id.startsWith("ic2:blocks/")) {
            return "ic2:block/" + id.substring("ic2:blocks/".length());
        }
        if (id.startsWith("ic2:items/")) {
            return "ic2:item/" + id.substring("ic2:items/".length());
        }
        // Vanilla moved to singular atlas directories as well. The wool sprite was also
        // renamed during the flattening; unqualified texture ids use the minecraft namespace.
        if (id.equals("blocks/wool_colored_white") || id.equals("minecraft:blocks/wool_colored_white")) {
            return "minecraft:block/white_wool";
        }
        if (id.startsWith("minecraft:blocks/")) {
            return "minecraft:block/" + id.substring("minecraft:blocks/".length());
        }
        if (id.startsWith("blocks/")) {
            return "minecraft:block/" + id.substring("blocks/".length());
        }
        return id;
    }

    /** The extension model shares the original ic2:resource registry identity. */
    static void compileSilverOreAssets(Map<String, byte[]> output) throws IOException {
        String source = "/assets/ic2ma/textures/block/silver_ore.png";
        try (InputStream stream = IC2RuntimeResourceCompiler.class.getResourceAsStream(source)) {
            if (stream == null) throw new IOException("Silver ore texture is missing: " + source);
            output.put("textures/block/ic2ma_generated/silver_ore.png", stream.readAllBytes());
        }
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cube_all");
        JsonObject textures = new JsonObject();
        textures.addProperty("all", "ic2:block/ic2ma_generated/silver_ore");
        model.add("textures", textures);
        putJson(output, "models/block/ic2ma_generated/silver_ore.json", model);
    }

    /** Converts IC2's custom UTF-8 property bundles into modern Minecraft language JSON. */
    private static void compileLanguages(OriginalIc2Archive archive, Map<String, byte[]> output) throws IOException {
        int converted = 0;
        for (String asset : archive.listAssets()) {
            if (!asset.startsWith("lang_ic2/") || !asset.endsWith(".properties")) {
                continue;
            }

            String fileName = asset.substring("lang_ic2/".length(), asset.length() - ".properties".length());
            String locale = fileName.toLowerCase(Locale.ROOT);
            Properties properties = new Properties();
            try (InputStreamReader reader = new InputStreamReader(
                    new ByteArrayInputStream(archive.readAsset(asset)), StandardCharsets.UTF_8)) {
                properties.load(reader);
            }

            JsonObject language = new JsonObject();
            properties.stringPropertyNames().stream().sorted().forEach(key ->
                    language.addProperty(qualifyLegacyLanguageKey(key), properties.getProperty(key)));

            // A few old IC2 names were generated directly in Java rather than stored in the
            // language bundle. Add compatibility keys only for those cases; ordinary content is
            // always sourced from the user's original language file.
            OriginalTranslationKeys.generatedCompatibilityTranslations()
                    .forEach((key, value) -> language.addProperty(key, value));
            if ("ru_ru".equals(locale)) language.addProperty("ic2.resource.silver_ore", "Серебряная руда");
            if ("en_us".equals(locale)) language.addProperty("ic2.resource.silver_ore", "Silver Ore");
            language.addProperty("message.ic2ma.laser.steep", "ru_ru".equals(locale) ? "Слишком крутой угол наведения лазера" : "Mining laser aiming angle too steep");
            boolean russian = "ru_ru".equals(locale);
            language.addProperty("message.ic2ma.frequency_transmitter.selected", russian ? "Телепортер выбран" : "Teleporter selected");
            language.addProperty("message.ic2ma.frequency_transmitter.linked", russian ? "Телепортеры связаны" : "Teleporters linked");
            language.addProperty("message.ic2ma.frequency_transmitter.unlinked", russian ? "Выбор сброшен" : "Selection cleared");
            language.addProperty("message.ic2ma.frequency_transmitter.self", russian ? "Нельзя связать телепортер с самим собой" : "Cannot link a teleporter to itself");
            language.addProperty("message.ic2ma.frequency_transmitter.unavailable", russian ? "Телепортер недоступен" : "Teleporter unavailable");
            language.addProperty("message.ic2ma.frequency_transmitter.unchanged", russian ? "Телепортеры уже связаны" : "Teleporters already linked");
            language.addProperty("message.ic2ma.teleporter.unlinked", russian ? "Телепортер не связан" : "Teleporter is not linked");
            language.addProperty("message.ic2ma.teleporter.unavailable", russian ? "Телепортер назначения недоступен" : "Destination teleporter unavailable");
            language.addProperty("message.ic2ma.teleporter.no_power", russian ? "Недостаточно EU: нужно %s, в соседних энергохранилищах %s" : "Not enough EU: need %s, adjacent storages contain %s");
            language.addProperty("message.ic2ma.teleporter.blocked", russian ? "Место назначения заблокировано" : "Destination obstructed");
            language.addProperty("message.ic2ma.teleporter.failed", russian ? "Телепортация отменена" : "Teleportation cancelled");
            language.addProperty("ic2ma.jei.special_crafting", russian ? "Особые рецепты IC2" : "IC2 special crafting");
            // No tritium name was shipped in the reference language bundle.
            if (!language.has("ic2.tritium_fuel_rod")) language.addProperty("ic2.tritium_fuel_rod",
                    "ru_ru".equals(locale) ? "\u0422\u043e\u043f\u043b\u0438\u0432\u043d\u044b\u0439 \u0441\u0442\u0435\u0440\u0436\u0435\u043d\u044c (\u0442\u0440\u0438\u0442\u0438\u0439)" : "Fuel Rod (Tritium)");

            for (Ic2FluidSpec spec : Ic2FluidSpec.values()) {
                if (language.has("ic2." + spec.path())) {
                    String name = language.get("ic2." + spec.path()).getAsString();
                    String bucket = "en_us".equals(locale) ? "Bucket of " + name
                            : "ru_ru".equals(locale) ? "\u0412\u0435\u0434\u0440\u043e: " + name : name + " (1000 mB)";
                    language.addProperty("item.ic2." + spec.bucketPath(), bucket);
                }
            }
            putJson(output, "lang/" + locale + ".json", language);
            converted++;
        }

        if (converted == 0) {
            throw new IOException("Reference IC2 archive contains no lang_ic2/*.properties files");
        }
        requireOutput(output, "lang/en_us.json");
        validateItemTranslationCoverage(parseJsonObject(
                output.get("lang/en_us.json"), "lang/en_us.json"));
    }

    private static String qualifyLegacyLanguageKey(String key) {
        // This is the exact prefixing rule used by IC2's old Localization.loadLocalization().
        if (key.startsWith("achievement.") || key.startsWith("itemGroup.") || key.startsWith("death.")) {
            return key;
        }
        return "ic2." + key;
    }

    private static void validateItemTranslationCoverage(JsonObject enUs) {
        for (String itemPath : MANIFEST.registries().items()) {
            requireTranslation(enUs, OriginalTranslationKeys.itemDescriptionId(itemPath, null),
                    "item ic2:" + itemPath);
        }
        for (OriginalContentManifest.StackVariant variant : MANIFEST.stackVariants()) {
            requireTranslation(enUs,
                    OriginalTranslationKeys.itemDescriptionId(variant.item(), variant.key()),
                    "variant " + variant.key());
        }
    }

    private static void requireTranslation(JsonObject language, String key, String content) {
        if (!language.has(key)) {
            throw new IllegalStateException(
                    "Original IC2 en_us localization is missing " + key + " for " + content);
        }
    }

    private static Map<String, JsonObject> loadLegacyBlockstates(OriginalIc2Archive archive) throws IOException {
        Map<String, JsonObject> result = new LinkedHashMap<>();
        for (String name : RuntimeResourceManifest.LEGACY_BLOCKSTATES) {
            String path = "blockstates/" + name + ".json";
            if (!archive.hasAsset(path)) {
                throw new IOException("Reference IC2 archive is missing " + path);
            }
            String json = new String(archive.readAsset(path), StandardCharsets.UTF_8);
            result.put(name, JsonParser.parseString(json).getAsJsonObject());
        }
        return result;
    }

    private static void compileBlockstates(
            Map<String, byte[]> output, Map<String, JsonObject> oldStates) {
        for (String blockPath : MANIFEST.registries().blocks()) {
            JsonObject modern;
            if (isFluidBlock(blockPath)) {
                modern = compileFluidBlock(blockPath, output);
            } else {
                modern = switch (blockPath) {
                    case "te" -> compileFacingVariants(blockPath, oldStates.get("te"));
                    case "leaves" -> compileLeaves(oldStates.get("leaves"), output);
                    case "rubber_wood" -> compileRubberWood(oldStates.get("rubber_wood"));
                    case "reinforced_door" -> compileReinforcedDoor(output);
                    case "fence", "dynamite" -> normalizeDirectBlockstate(oldStates.get(blockPath));
                    case "refractory_bricks" -> compileSingleNamedVariant(
                            oldStates.get("refractory_bricks"), "refractory_bricks");
                    case "sapling" -> compileSingleNamedVariant(oldStates.get("sapling"), "normal");
                    default -> compileTypeVariants(blockPath, oldStates.get(blockPath));
                };
            }
            putJson(output, "blockstates/" + blockPath + ".json", modern);
        }
    }

    /**
     * Generates a modern multipart blockstate for the internal {@code ic2:cable} carrier block.
     * The textures remain sourced from the original IC2 archive; only the thin center/arm geometry
     * is synthesized at runtime because the 1.12 cable used a custom baked model.
     */
    static void compileCableBlockstate(Map<String, byte[]> output) {
        com.google.gson.JsonArray multipart = new com.google.gson.JsonArray();

        for (EuCableVariant cable : EuCableVariant.values()) {
            for (boolean active : List.of(false, true)) {
                String generatedRoot = "ic2ma_generated/cable/" + ContentIds.get(cable.contentPath()).originalIndex()
                        + "/" + (active ? "active" : "idle");
                String textureStem = cable.blockModelStem(active);
                String textureId = "ic2:block/wiring/cable/" + textureStem;
                requireOutput(output, "textures/block/wiring/cable/" + textureStem + ".png");

                putJson(output,
                        "models/block/" + generatedRoot + "/center.json",
                        cablePartModel(cable.visualWidth(), null, textureId));

                JsonObject centerWhen = new JsonObject();
                centerWhen.addProperty("variant", Integer.toString(ContentIds.get(cable.contentPath()).originalIndex()));
                centerWhen.addProperty("active", Boolean.toString(active));
                JsonObject centerApply = new JsonObject();
                centerApply.addProperty("model", "ic2:block/" + generatedRoot + "/center");
                JsonObject centerPart = new JsonObject();
                centerPart.add("when", centerWhen);
                centerPart.add("apply", centerApply);
                multipart.add(centerPart);

                for (String directionName : List.of("down", "up", "north", "south", "west", "east")) {
                    putJson(output,
                            "models/block/" + generatedRoot + "/" + directionName + ".json",
                            cablePartModel(cable.visualWidth(), directionName, textureId));

                    JsonObject when = new JsonObject();
                    when.addProperty("variant", Integer.toString(ContentIds.get(cable.contentPath()).originalIndex()));
                    when.addProperty("active", Boolean.toString(active));
                    when.addProperty(directionName, "true");

                    JsonObject apply = new JsonObject();
                    apply.addProperty("model", "ic2:block/" + generatedRoot + "/" + directionName);

                    JsonObject part = new JsonObject();
                    part.add("when", when);
                    part.add("apply", apply);
                    multipart.add(part);
                }
            }
        }

        JsonObject blockstate = new JsonObject();
        blockstate.add("multipart", multipart);
        putJson(output, "blockstates/cable.json", blockstate);
    }

    private static JsonObject cablePartModel(float width, String directionName, String textureId) {
        double min = 8.0D - width * 8.0D;
        double max = 8.0D + width * 8.0D;

        double x1 = min;
        double y1 = min;
        double z1 = min;
        double x2 = max;
        double y2 = max;
        double z2 = max;

        if (directionName != null) {
            switch (directionName) {
                case "down" -> y1 = 0.0D;
                case "up" -> y2 = 16.0D;
                case "north" -> z1 = 0.0D;
                case "south" -> z2 = 16.0D;
                case "west" -> x1 = 0.0D;
                case "east" -> x2 = 16.0D;
                default -> throw new IllegalArgumentException("Unknown cable direction: " + directionName);
            }
            switch (directionName) {
                case "down" -> y2 = min;
                case "up" -> y1 = max;
                case "north" -> z2 = min;
                case "south" -> z1 = max;
                case "west" -> x2 = min;
                case "east" -> x1 = max;
                default -> {
                }
            }
        }

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/block");
        model.addProperty("ambientocclusion", false);

        JsonObject textures = new JsonObject();
        textures.addProperty("cable", textureId);
        textures.addProperty("particle", textureId);
        model.add("textures", textures);

        JsonObject element = new JsonObject();
        element.add("from", jsonVector(x1, y1, z1));
        element.add("to", jsonVector(x2, y2, z2));

        JsonObject faces = new JsonObject();
        for (String faceName : List.of("down", "up", "north", "south", "west", "east")) {
            JsonObject face = new JsonObject();
            face.addProperty("texture", "#cable");
            faces.add(faceName, face);
        }
        element.add("faces", faces);

        com.google.gson.JsonArray elements = new com.google.gson.JsonArray();
        elements.add(element);
        model.add("elements", elements);
        return model;
    }

    private static com.google.gson.JsonArray jsonVector(double x, double y, double z) {
        com.google.gson.JsonArray vector = new com.google.gson.JsonArray();
        vector.add(x);
        vector.add(y);
        vector.add(z);
        return vector;
    }

    static JsonObject compileTypeVariants(String blockPath, JsonObject oldState) {
        JsonObject typeMap = requireObject(requireObject(oldState, "variants"), "type");
        List<OriginalContentManifest.StackVariant> variants = MANIFEST.stackVariants(blockPath);

        JsonObject modernVariants = new JsonObject();
        if (variants.size() <= 1) {
            String sourceName = variants.isEmpty() ? firstKey(typeMap) : suffix(variants.get(0).key());
            modernVariants.add("", normalizeModelDescriptor(requireElement(typeMap, sourceName)));
        } else {
            JsonElement fallback;
            if ("resource".equals(blockPath)) {
                JsonObject basalt = new JsonObject();
                basalt.addProperty("model", VanillaBasalt.BLOCK_MODEL);
                fallback = basalt;
            } else {
                fallback = normalizeModelDescriptor(requireElement(typeMap, suffix(variants.get(0).key())));
            }
            for (int index = 0; index <= LEGACY_MAX_BLOCK_VARIANT; index++) {
                JsonElement descriptor;
                if (VanillaBasalt.isLegacyState(blockPath, index)) {
                    descriptor = fallback.deepCopy();
                } else if ("resource".equals(blockPath) && index == SilverOreVariant.INDEX) {
                    JsonObject silver = new JsonObject();
                    silver.addProperty("model", SILVER_MODEL);
                    descriptor = silver;
                } else {
                    descriptor = index < variants.size()
                            ? normalizeModelDescriptor(requireElement(typeMap, suffix(variants.get(index).key())))
                            : fallback.deepCopy();
                }
                modernVariants.add("variant=" + index, descriptor);
            }
        }

        JsonObject result = new JsonObject();
        result.add("variants", modernVariants);
        return result;
    }

    static JsonObject compileFacingVariants(String blockPath, JsonObject oldState) {
        JsonObject variantsNode = requireObject(oldState, "variants");
        JsonObject typeMap = requireObject(variantsNode, "type");
        JsonObject facingMap = requireObject(variantsNode, "facing");
        List<OriginalContentManifest.StackVariant> variants = MANIFEST.stackVariants(blockPath);

        JsonObject modernVariants = new JsonObject();
        String fallbackName = suffix(variants.get(0).key());
        JsonObject fallback = normalizeModelDescriptor(requireElement(typeMap, fallbackName)).getAsJsonObject();
        for (int index = 0; index <= LEGACY_MAX_BLOCK_VARIANT; index++) {
            String sourceName = index < variants.size() ? suffix(variants.get(index).key()) : fallbackName;
            JsonObject inactive = index < variants.size()
                    ? normalizeModelDescriptor(requireElement(typeMap, sourceName)).getAsJsonObject()
                    : fallback;
            JsonObject active = typeMap.has(sourceName + "_active")
                    ? normalizeModelDescriptor(requireElement(typeMap, sourceName + "_active")).getAsJsonObject()
                    : inactive;

            for (String facing : List.of("down", "up", "north", "south", "west", "east")) {
                // Preserve the six-direction state schema for existing worlds, but never
                // tilt models whose original blocks only support horizontal placement.
                boolean horizontalOnly = sourceName.equals("solar_distiller") || ExplosiveKind.find(sourceName) != null;
                String modelFacing = horizontalOnly && (facing.equals("up") || facing.equals("down")) ? "north" : facing;
                JsonElement facingTransform = requireElement(facingMap, modelFacing);
                JsonObject inactiveDescriptor = inactive.deepCopy();
                mergeModelTransform(inactiveDescriptor, facingTransform);
                modernVariants.add(
                        "variant=" + index + ",facing=" + facing + ",active=false",
                        inactiveDescriptor);

                JsonObject activeDescriptor = active.deepCopy();
                mergeModelTransform(activeDescriptor, facingTransform);
                modernVariants.add(
                        "variant=" + index + ",facing=" + facing + ",active=true",
                        activeDescriptor);
            }
        }

        JsonObject result = new JsonObject();
        result.add("variants", modernVariants);
        return result;
    }

    private static JsonObject compileLeaves(JsonObject oldState, Map<String, byte[]> output) {
        JsonObject typeMap = requireObject(requireObject(oldState, "variants"), "type");
        JsonElement originalDescriptor = normalizeModelDescriptor(requireElement(typeMap, "rubber"));
        String originalModel = modelId(originalDescriptor);

        JsonObject wrapper = new JsonObject();
        wrapper.addProperty("parent", originalModel);
        wrapper.addProperty("render_type", "minecraft:cutout_mipped");
        putJson(output, "models/block/ic2ma_generated/leaves/rubber.json", wrapper);

        JsonObject descriptor = new JsonObject();
        descriptor.addProperty("model", "ic2:block/ic2ma_generated/leaves/rubber");
        JsonObject variants = new JsonObject();
        variants.add("", descriptor);
        JsonObject result = new JsonObject();
        result.add("variants", variants);
        return result;
    }

    static JsonObject compileRubberWood(JsonObject oldState) {
        JsonObject stateMap = requireObject(requireObject(oldState, "variants"), "state");
        JsonObject variants = new JsonObject();
        for (String axis : List.of("x", "y", "z")) {
            variants.add("axis=" + axis + ",resin=plain", normalizeModelDescriptor(requireElement(stateMap, "plain_" + axis)));
        }
        for (String fill : List.of("dry", "wet")) {
            for (String face : List.of("north", "south", "west", "east")) {
                String key = fill + "_" + face;
                variants.add("resin=" + key, normalizeModelDescriptor(requireElement(stateMap, key)));
            }
        }
        JsonObject result = new JsonObject();
        result.add("variants", variants);
        return result;
    }

    private static JsonObject compileSingleNamedVariant(JsonObject oldState, String sourceName) {
        JsonObject variants = new JsonObject();
        variants.add("", normalizeModelDescriptor(requireElement(requireObject(oldState, "variants"), sourceName)));
        JsonObject result = new JsonObject();
        result.add("variants", variants);
        return result;
    }

    private static JsonObject normalizeDirectBlockstate(JsonObject oldState) {
        JsonObject copy = oldState.deepCopy();
        copy.remove("forge_marker");
        copy.remove("defaults");
        rewriteModelReferences(copy);
        return copy;
    }

    /** Replaces the removed 1.12 door_bottom/door_top(_rh) parents with the modern door
     * templates, including the separate open models. The original sprites are retained. */
    static JsonObject compileReinforcedDoor(Map<String, byte[]> output) {
        String bottom = "ic2:block/reinforced_door_bottom";
        String top = "ic2:block/reinforced_door_top";
        requireOutput(output, textureResourcePath(bottom));
        requireOutput(output, textureResourcePath(top));

        JsonObject variants = new JsonObject();
        List<String> facings = List.of("east", "south", "west", "north");
        for (String half : List.of("lower", "upper")) {
            String part = half.equals("lower") ? "bottom" : "top";
            for (String hinge : List.of("left", "right")) {
                for (boolean open : List.of(false, true)) {
                    String template = "door_" + part + "_" + hinge + (open ? "_open" : "");
                    String stem = "reinforced_" + template;
                    JsonObject model = new JsonObject();
                    model.addProperty("parent", "minecraft:block/" + template);
                    model.addProperty("render_type", "minecraft:cutout");
                    JsonObject textures = new JsonObject();
                    textures.addProperty("bottom", bottom);
                    textures.addProperty("top", top);
                    model.add("textures", textures);
                    putJson(output, "models/block/" + stem + ".json", model);

                    for (int facing = 0; facing < facings.size(); facing++) {
                        // Match vanilla DoorBlock's orientation and hinge-dependent open shape.
                        int rotation = (facing * 90 + (open ? (hinge.equals("left") ? 90 : 270) : 0)) % 360;
                        JsonObject descriptor = new JsonObject();
                        descriptor.addProperty("model", "ic2:block/" + stem);
                        if (rotation != 0) descriptor.addProperty("y", rotation);
                        // Powered does not change the visual model independently of open.
                        variants.add("facing=" + facings.get(facing) + ",half=" + half
                                + ",hinge=" + hinge + ",open=" + open, descriptor);
                    }
                }
            }
        }
        // These four legacy models cannot be baked in supported Minecraft versions.
        for (String part : List.of("bottom", "top")) {
            output.remove("models/block/reinforced_door_" + part + ".json");
            output.remove("models/block/reinforced_door_" + part + "_rh.json");
        }
        JsonObject state = new JsonObject();
        state.add("variants", variants);
        return state;
    }

    static JsonObject compileFluidBlock(String blockPath, Map<String, byte[]> output) {
        Ic2FluidSpec spec = Ic2FluidSpec.require(blockPath);
        for (String id : Set.copyOf(List.of(spec.stillTexture(), spec.flowTexture()))) {
            String texture = textureResourcePath(id);
            requireOutput(output, texture);
            requireOutput(output, texture + ".mcmeta");
        }
        String modelPath = "models/block/ic2ma_generated/fluid/" + blockPath + ".json";
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/block");
        model.addProperty("render_type", "minecraft:translucent");
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", spec.stillTexture());
        model.add("textures", textures);
        putJson(output, modelPath, model);
        JsonObject variants = new JsonObject();
        for (int level = 0; level < 8; level++) {
            JsonObject descriptor = new JsonObject();
            descriptor.addProperty("model", "ic2:block/ic2ma_generated/fluid/" + blockPath);
            variants.add("level=" + level, descriptor);
        }
        JsonObject state = new JsonObject();
        state.add("variants", variants);
        return state;
    }

    private static void compileBlockItemModels(
            Map<String, byte[]> output, Map<String, JsonObject> oldStates) {
        for (String blockPath : MANIFEST.registries().runtimeBlockItems()) {
            List<OriginalContentManifest.StackVariant> variants = MANIFEST.stackVariants(blockPath);
            if (variants.size() > 1) {
                putJson(output, "models/item/" + blockPath + ".json",
                        compileVariantItemModel(blockPath, oldStates.get(blockPath), variants, output));
                continue;
            }

            // Keep a dedicated original item model when IC2 supplied one (notably the reinforced
            // door and refractory bricks). Otherwise synthesize a simple item view from the block.
            String itemModelPath = "models/item/" + blockPath + ".json";
            if (output.containsKey(itemModelPath)) {
                continue;
            }

            JsonObject itemModel = new JsonObject();
            String parent = modelForBlockItem(blockPath, oldStates, variants, output);
            itemModel.addProperty("parent", parent);
            putJson(output, itemModelPath, itemModel);
        }
    }

    static JsonObject compileVariantItemModel(
            String blockPath,
            JsonObject oldState,
            List<OriginalContentManifest.StackVariant> variants,
            Map<String, byte[]> output) {
        JsonObject result = new JsonObject();
        JsonArray overrides = new JsonArray();

        for (int index = 0; index < variants.size(); index++) {
            String model = itemModelForLegacyVariant(
                    blockPath, oldState, suffix(variants.get(index).key()), output);
            if (index == 0) {
                result.addProperty("parent", model);
            }
            JsonObject override = new JsonObject();
            JsonObject predicate = new JsonObject();
            predicate.addProperty("custom_model_data", index + 1);
            override.add("predicate", predicate);
            override.addProperty("model", model);
            overrides.add(override);
        }
        if ("resource".equals(blockPath)) {
            JsonObject silver = new JsonObject();
            JsonObject predicate = new JsonObject();
            predicate.addProperty("custom_model_data", SilverOreVariant.MODEL_DATA);
            silver.add("predicate", predicate);
            silver.addProperty("model", SILVER_MODEL);
            overrides.add(silver);
        }
        result.add("overrides", overrides);
        return result;
    }

    private static String modelForBlockItem(
            String blockPath,
            Map<String, JsonObject> oldStates,
            List<OriginalContentManifest.StackVariant> variants,
            Map<String, byte[]> output) {
        if (blockPath.equals("leaves")) {
            return "ic2:block/ic2ma_generated/leaves/rubber";
        }
        if (blockPath.equals("rubber_wood")) {
            return modelId(requireElement(
                    requireObject(requireObject(oldStates.get("rubber_wood"), "variants"), "state"), "plain_y"));
        }
        if (blockPath.equals("fence")) {
            requireItemModel(output, "fence/iron", blockPath);
            return "ic2:item/fence/iron";
        }
        if (blockPath.equals("sapling")) {
            return modelId(requireElement(requireObject(oldStates.get("sapling"), "variants"), "normal"));
        }
        if (blockPath.equals("refractory_bricks")) {
            return modelId(requireElement(
                    requireObject(oldStates.get("refractory_bricks"), "variants"), "refractory_bricks"));
        }
        if (!variants.isEmpty()) {
            return itemModelForLegacyVariant(blockPath, oldStates.get(blockPath), suffix(variants.get(0).key()), output);
        }
        throw new IllegalStateException("No block item model mapping for ic2:" + blockPath);
    }

    private static String itemModelForLegacyVariant(
            String blockPath, JsonObject oldState, String variantName, Map<String, byte[]> output) {
        if (blockPath.equals("fence")) {
            requireItemModel(output, "fence/iron", blockPath + "/" + variantName);
            return "ic2:item/fence/iron";
        }
        String model = modelForLegacyVariant(blockPath, oldState, variantName);
        if (requiresWrappedBlockItemModel(blockPath)) {
            return ensureWrappedBlockItemModel(blockPath, variantName, model, output);
        }
        return model;
    }

    private static String modelForLegacyVariant(String blockPath, JsonObject oldState, String variantName) {
        if ("resource".equals(blockPath) && "basalt".equals(variantName)) {
            return VanillaBasalt.BLOCK_MODEL;
        }
        JsonObject variantsNode = requireObject(oldState, "variants");
        JsonObject typeMap = requireObject(variantsNode, "type");
        return modelId(requireElement(typeMap, variantName));
    }

    private static boolean requiresWrappedBlockItemModel(String blockPath) {
        return blockPath.equals("te") || blockPath.equals("sheet");
    }

    private static String ensureWrappedBlockItemModel(
            String blockPath, String variantName, String parentModel, Map<String, byte[]> output) {
        String modelPath = "models/item/ic2ma_generated/block_item/" + blockPath + "/" + variantName + ".json";
        if (!output.containsKey(modelPath)) {
            JsonObject model = new JsonObject();
            model.addProperty("parent", parentModel);
            model.add("display", defaultBlockItemDisplay());
            putJson(output, modelPath, model);
        }
        return "ic2:item/ic2ma_generated/block_item/" + blockPath + "/" + variantName;
    }

    private static JsonObject defaultBlockItemDisplay() {
        JsonObject display = new JsonObject();
        display.add("thirdperson_righthand", transformJson(75, 45, 0, 0, 2.5, 0, 0.375, 0.375, 0.375));
        display.add("thirdperson_lefthand", transformJson(75, 45, 0, 0, 2.5, 0, 0.375, 0.375, 0.375));
        display.add("firstperson_righthand", transformJson(0, 45, 0, 0, 0, 0, 0.4, 0.4, 0.4));
        display.add("firstperson_lefthand", transformJson(0, 225, 0, 0, 0, 0, 0.4, 0.4, 0.4));
        display.add("gui", transformJson(30, 225, 0, 0, 0, 0, 0.625, 0.625, 0.625));
        display.add("ground", transformJson(0, 0, 0, 0, 3, 0, 0.25, 0.25, 0.25));
        display.add("fixed", transformJson(0, 0, 0, 0, 0, 0, 0.5, 0.5, 0.5));
        return display;
    }

    private static JsonObject transformJson(
            double rotX,
            double rotY,
            double rotZ,
            double transX,
            double transY,
            double transZ,
            double scaleX,
            double scaleY,
            double scaleZ) {
        JsonObject transform = new JsonObject();
        transform.add("rotation", triple(rotX, rotY, rotZ));
        transform.add("translation", triple(transX, transY, transZ));
        transform.add("scale", triple(scaleX, scaleY, scaleZ));
        return transform;
    }

    private static JsonArray triple(double x, double y, double z) {
        JsonArray values = new JsonArray();
        values.add(x);
        values.add(y);
        values.add(z);
        return values;
    }

    /**
     * Recreates the code-side item model registration that IC2 1.12 performed through
     * ModelLoader.setCustomModelResourceLocation / custom mesh definitions. Merely copying the
     * original nested JSON files is insufficient on modern Minecraft: registry id
     * ic2:advanced_batpack is looked up as models/item/advanced_batpack.json, while IC2 stored the
     * actual model at models/item/armor/advanced_batpack.json and connected the two in Java.
     */
    private static void compileStandaloneItemModels(Map<String, byte[]> output) {
        Set<String> blockItems = Set.copyOf(MANIFEST.registries().runtimeBlockItems());
        Map<String, String> uniqueModelsByBasename = indexUniqueOriginalItemModels(output);

        for (String itemPath : MANIFEST.registries().runtimeItems()) {
            if (blockItems.contains(itemPath)) {
                continue;
            }

            String rootPath = "models/item/" + itemPath + ".json";
            List<OriginalContentManifest.StackVariant> variants = MANIFEST.stackVariants(itemPath);
            if (!variants.isEmpty()) {
                putJson(output, rootPath, compileFiniteStandaloneItemModel(itemPath, variants, output));
                continue;
            }

            var electric = com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec.fromItemPath(itemPath);
            if (electric != null && electric.isBattery()) {
                JsonObject model = aliasItemModel("battery/" + itemPath + "_0");
                JsonArray overrides = new JsonArray();
                for (int level = 0; level <= 4; level++) {
                    String original = "battery/" + itemPath + "_" + level;
                    requireItemModel(output, original, itemPath);
                    if (level == 0) continue;
                    JsonObject predicate = new JsonObject();
                    predicate.addProperty("ic2:charge_level", level / 4.0F);
                    JsonObject override = new JsonObject();
                    override.add("predicate", predicate);
                    override.addProperty("model", "ic2:item/" + original);
                    overrides.add(override);
                }
                model.add("overrides", overrides);
                putJson(output, rootPath, model);
                continue;
            }

            if ("mining_laser".equals(itemPath)) {
                compileMiningLaserModel(output);
                continue;
            }

            if ("nano_saber".equals(itemPath)) {
                String inactive = "tool/electric/nano_saber";
                String active = "tool/electric/nano_saber_active";
                requireItemModel(output, inactive, itemPath);
                requireItemModel(output, active, itemPath);
                JsonObject model = aliasItemModel(inactive);
                JsonObject predicate = new JsonObject(); predicate.addProperty("ic2:saber_active", 1);
                JsonObject override = new JsonObject(); override.add("predicate", predicate);
                override.addProperty("model", "ic2:item/" + active);
                JsonArray overrides = new JsonArray(); overrides.add(override); model.add("overrides", overrides);
                putJson(output, rootPath, model);
                continue;
            }

            // Some root items already had a top-level model in the original resource pack.
            if (output.containsKey(rootPath)) {
                continue;
            }

            String originalModel = uniqueModelsByBasename.get(itemPath);
            if (originalModel == null) {
                originalModel = resolveFolderedRootItemModel(output, itemPath);
            }
            if (originalModel == null) {
                originalModel = OriginalItemModels.dynamicDefaultModel(itemPath);
            }
            if (originalModel == null) {
                throw new IllegalStateException("No original item model mapping for ic2:" + itemPath);
            }
            requireItemModel(output, originalModel, itemPath);
            putJson(output, rootPath, aliasItemModel(originalModel));
        }
        compileGenericFilledFluidCellModel(output);
    }

    private static void compileGenericFilledFluidCellModel(Map<String, byte[]> output) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "ic2:item/cell/fluid_cell_case");
        JsonObject textures = new JsonObject();
        textures.addProperty("layer1", "ic2:item/cell/fluid_cell_window");
        model.add("textures", textures);

        JsonArray overrides = new JsonArray();
        Ic2FluidSpec[] fluids = Ic2FluidSpec.values();
        for (int index = 0; index < fluids.length; index++) {
            Ic2FluidSpec fluid = fluids[index];
            String modelId = "ic2:item/ic2ma_generated/fluid_cell/" + fluid.path();
            JsonObject predicate = new JsonObject();
            predicate.addProperty("ic2ma:fluid", (index + 1.0F) / 32.0F);
            JsonObject override = new JsonObject();
            override.add("predicate", predicate);
            override.addProperty("model", modelId);
            overrides.add(override);
        }
        // Vanilla and external fluids use the tinted window fallback. The last override
        // resets the >= predicate range after the IC2 still-texture entries.
        JsonObject fallback = model.deepCopy();
        String fallbackId = "ic2:item/ic2ma_generated/fluid_cell/tinted";
        putJson(output, "models/item/ic2ma_generated/fluid_cell/tinted.json", fallback);
        JsonObject predicate = new JsonObject(); predicate.addProperty("ic2ma:fluid", 19.0F / 32.0F);
        JsonObject override = new JsonObject(); override.add("predicate", predicate); override.addProperty("model", fallbackId);
        overrides.add(override);
        model.add("overrides", overrides);
        putJson(output, "models/item/ic2ma_generated/fluid_cell/generic_filled.json", model);
    }

    private static JsonObject compileFiniteStandaloneItemModel(
            String itemPath,
            List<OriginalContentManifest.StackVariant> variants,
            Map<String, byte[]> output) {
        JsonObject result = new JsonObject();
        JsonArray overrides = new JsonArray();

        for (int index = 0; index < variants.size(); index++) {
            OriginalContentManifest.StackVariant variant = variants.get(index);
            String originalModel = OriginalItemModels.finiteVariantModel(itemPath, variant.key());
            requireItemModel(output, originalModel, variant.key());
            String modelId = "ic2:item/" + originalModel;
            if ("fluid_cell".equals(itemPath)) {
                String fluidPath = variant.key().substring("fluid_cell/".length());
                Ic2FluidSpec fluid = Ic2FluidSpec.find(fluidPath);
                if (fluid != null) modelId = compileFilledFluidCell(fluid, originalModel, output);
            }
            if (index == 0) {
                result.addProperty("parent", modelId);
            }

            JsonObject override = new JsonObject();
            JsonObject predicate = new JsonObject();
            predicate.addProperty("custom_model_data", index + 1);
            override.add("predicate", predicate);
            override.addProperty("model", modelId);
            overrides.add(override);
        }
        result.add("overrides", overrides);
        return result;
    }

    /** Rebuilds the legacy cell's liquid window from the original mask and still sprite. */
    private static String compileFilledFluidCell(Ic2FluidSpec spec, String caseModel, Map<String, byte[]> output) {
        String id = "ic2ma_generated/fluid_cell/" + spec.path();
        String maskPath = "textures/item/cell/fluid_cell_window.png";
        requireOutput(output, maskPath);
        try {
            BufferedImage mask = MemoryPngCodec.decode(output.get(maskPath));
            BufferedImage still = MemoryPngCodec.decode(output.get(textureResourcePath(spec.stillTexture())));
            if (mask == null || still == null) throw new IOException("Invalid fluid cell texture");
            int frame = Math.min(still.getWidth(), still.getHeight());
            int count = still.getHeight() / frame;
            int w = mask.getWidth(), h = mask.getHeight();
            BufferedImage image = new BufferedImage(w, h*count, BufferedImage.TYPE_INT_ARGB);
            for (int f=0; f<count; f++) for (int y=0; y<h; y++) for (int x=0; x<w; x++) {
                int alpha = mask.getRGB(x,y) >>> 24;
                if (alpha == 0) continue;
                int color = still.getRGB(x*frame/w, f*frame+y*frame/h);
                alpha = alpha*(color >>> 24)/255;
                image.setRGB(x, f*h+y, (alpha << 24) | (color & 0xFFFFFF));
            }
            byte[] png = MemoryPngCodec.encode(image);
            String texture = "textures/item/" + id + ".png";
            output.put(texture, png);
            byte[] animationBytes = output.get(textureResourcePath(spec.stillTexture()) + ".mcmeta");
            if (count > 1 && animationBytes != null) {
                JsonObject metadata = parseJsonObject(animationBytes, spec.stillTexture());
                JsonObject animation = metadata.getAsJsonObject("animation");
                if (animation != null) {
                    animation.addProperty("width", w);
                    animation.addProperty("height", h);
                    putJson(output, texture + ".mcmeta", metadata);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to derive fluid cell window for " + spec.path(), e);
        }
        JsonObject model = new JsonObject();
        model.addProperty("parent", "ic2:item/" + caseModel);
        JsonObject textures = new JsonObject();
        textures.addProperty("layer1", "ic2:item/" + id);
        model.add("textures", textures);
        putJson(output, "models/item/" + id + ".json", model);
        return "ic2:item/" + id;
    }

    /** The mining laser uses the same original model at every charge level.
     * Minecraft's item decorations display its actual EU charge independently. */
    static void compileMiningLaserModel(Map<String, byte[]> output) {
        String original = "tool/electric/mining_laser";
        requireItemModel(output, original, "mining_laser");
        putJson(output, "models/item/mining_laser.json", aliasItemModel(original));
    }

    private static JsonObject aliasItemModel(String originalModel) {
        JsonObject alias = new JsonObject();
        alias.addProperty("parent", "ic2:item/" + originalModel);
        return alias;
    }

    private static String resolveFolderedRootItemModel(Map<String, byte[]> output, String itemPath) {
        String match = null;
        for (String candidate : OriginalItemModels.rootModelCandidates(itemPath)) {
            if (!output.containsKey("models/item/" + candidate + ".json")) {
                continue;
            }
            if (match != null && !match.equals(candidate)) {
                throw new IllegalStateException(
                        "Ambiguous original IC2 item model mapping for ic2:" + itemPath
                                + ": " + match + " and " + candidate);
            }
            match = candidate;
        }
        return match;
    }

    private static Map<String, String> indexUniqueOriginalItemModels(Map<String, byte[]> output) {
        Map<String, String> result = new LinkedHashMap<>();
        Set<String> duplicates = new HashSet<>();
        for (String path : output.keySet()) {
            if (!path.startsWith("models/item/") || !path.endsWith(".json")) {
                continue;
            }
            String model = path.substring("models/item/".length(), path.length() - ".json".length());
            String basename = model.substring(model.lastIndexOf('/') + 1);
            String previous = result.putIfAbsent(basename, model);
            if (previous != null && !previous.equals(model)) {
                duplicates.add(basename);
            }
        }
        duplicates.forEach(result::remove);
        return result;
    }

    private static void requireItemModel(Map<String, byte[]> output, String modelPath, String content) {
        String resourcePath = "models/item/" + modelPath + ".json";
        if (!output.containsKey(resourcePath)) {
            throw new IllegalStateException(
                    "Original IC2 item model " + resourcePath + " is missing for " + content);
        }
    }

    /**
     * Reproduces the old IC2 CUTOUT decision for block models using the original PNG alpha. Fluid
     * placeholders are generated explicitly as TRANSLUCENT and rubber leaves use CUTOUT_MIPPED.
     * This keeps the runtime pack data-driven instead of maintaining a second hand-written list of
     * transparent IC2 models.
     */
    private static void assignCutoutRenderTypes(Map<String, byte[]> resources) {
        List<String> modelPaths = resources.keySet().stream()
                .filter(path -> path.startsWith("models/block/") && path.endsWith(".json"))
                .toList();
        Map<String, Boolean> alphaCache = new LinkedHashMap<>();

        for (String modelPath : modelPaths) {
            JsonObject model = parseJsonObject(resources.get(modelPath), modelPath);
            if (model.has("render_type")) {
                continue;
            }
            if (modelUsesTransparentIc2Texture(modelPath, resources, alphaCache, new HashSet<>())) {
                model.addProperty("render_type", "minecraft:cutout");
                putJson(resources, modelPath, model);
            }
        }
    }

    private static boolean modelUsesTransparentIc2Texture(
            String modelPath,
            Map<String, byte[]> resources,
            Map<String, Boolean> alphaCache,
            Set<String> visiting) {
        if (!visiting.add(modelPath)) {
            return false;
        }
        byte[] modelBytes = resources.get(modelPath);
        if (modelBytes == null) {
            return false;
        }

        JsonObject model = parseJsonObject(modelBytes, modelPath);
        JsonObject textures = model.has("textures") && model.get("textures").isJsonObject()
                ? model.getAsJsonObject("textures")
                : null;
        if (textures != null) {
            for (Map.Entry<String, JsonElement> texture : textures.entrySet()) {
                if (!texture.getValue().isJsonPrimitive()) {
                    continue;
                }
                String textureId = texture.getValue().getAsString();
                if (textureId.startsWith("#") || !textureId.startsWith("ic2:")) {
                    continue;
                }
                String texturePath = "textures/" + textureId.substring("ic2:".length()) + ".png";
                if (textureHasTransparency(texturePath, resources, alphaCache)) {
                    return true;
                }
            }
        }

        JsonElement parent = model.get("parent");
        if (parent != null && parent.isJsonPrimitive()) {
            String parentId = parent.getAsString();
            if (parentId.startsWith("ic2:block/")) {
                String parentPath = "models/block/" + parentId.substring("ic2:block/".length()) + ".json";
                return modelUsesTransparentIc2Texture(parentPath, resources, alphaCache, visiting);
            }
        }
        return false;
    }

    private static boolean textureHasTransparency(
            String texturePath, Map<String, byte[]> resources, Map<String, Boolean> cache) {
        Boolean cached = cache.get(texturePath);
        if (cached != null) {
            return cached;
        }
        byte[] png = resources.get(texturePath);
        if (png == null) {
            cache.put(texturePath, false);
            return false;
        }
        try {
            BufferedImage image = MemoryPngCodec.decode(png);
            if (image == null || !image.getColorModel().hasAlpha()) {
                cache.put(texturePath, false);
                return false;
            }
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    if ((image.getRGB(x, y) >>> 24) != 0xFF) {
                        cache.put(texturePath, true);
                        return true;
                    }
                }
            }
            cache.put(texturePath, false);
            return false;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to inspect original IC2 texture " + texturePath, e);
        }
    }

    private static JsonObject parseJsonObject(byte[] bytes, String path) {
        try {
            return JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (RuntimeException e) {
            throw new IllegalStateException("Invalid JSON in compiled IC2 resource " + path, e);
        }
    }

    private static JsonElement normalizeModelDescriptor(JsonElement source) {
        JsonElement copy = source.deepCopy();
        rewriteModelReferences(copy);
        if (copy.isJsonObject()) {
            copy.getAsJsonObject().remove("transform");
        }
        return copy;
    }

    private static void mergeModelTransform(JsonObject target, JsonElement source) {
        if (!source.isJsonObject()) {
            return;
        }
        for (Map.Entry<String, JsonElement> entry : source.getAsJsonObject().entrySet()) {
            if (entry.getKey().equals("transform") || entry.getKey().equals("model")) {
                continue;
            }
            target.add(entry.getKey(), entry.getValue().deepCopy());
        }
    }

    private static void rewriteModelReferences(JsonElement element) {
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                rewriteModelReferences(child);
            }
            return;
        }
        if (!element.isJsonObject()) {
            return;
        }
        JsonObject object = element.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : List.copyOf(object.entrySet())) {
            if (entry.getKey().equals("model") && entry.getValue().isJsonPrimitive()) {
                object.addProperty("model", normalizeModelId(entry.getValue().getAsString()));
            } else {
                rewriteModelReferences(entry.getValue());
            }
        }
    }

    private static String modelId(JsonElement descriptor) {
        JsonObject normalized = normalizeModelDescriptor(descriptor).getAsJsonObject();
        JsonElement model = normalized.get("model");
        if (model == null) {
            throw new IllegalStateException("IC2 model descriptor has no model: " + descriptor);
        }
        return model.getAsString();
    }

    private static String normalizeModelId(String model) {
        if (model.startsWith("ic2:block/")) {
            return model;
        }
        if (model.startsWith("ic2:")) {
            return "ic2:block/" + model.substring("ic2:".length());
        }
        if (!model.contains(":")) {
            return "minecraft:block/" + model;
        }
        return model;
    }

    private static boolean isFluidBlock(String blockPath) {
        return MANIFEST.registries().fluidPaths().contains(blockPath);
    }

    private static String suffix(String variantKey) {
        int slash = variantKey.indexOf('/');
        return slash < 0 ? variantKey : variantKey.substring(slash + 1);
    }

    private static JsonObject requireObject(JsonObject parent, String key) {
        JsonElement element = requireElement(parent, key);
        if (!element.isJsonObject()) {
            throw new IllegalStateException("Expected IC2 JSON object '" + key + "'");
        }
        return element.getAsJsonObject();
    }

    private static JsonElement requireElement(JsonObject parent, String key) {
        if (parent == null) {
            throw new IllegalStateException("Missing source IC2 blockstate while looking for '" + key + "'");
        }
        JsonElement element = parent.get(key);
        if (element == null) {
            throw new IllegalStateException("Missing IC2 JSON entry '" + key + "' in " + parent);
        }
        return element;
    }

    private static String firstKey(JsonObject object) {
        return object.keySet().stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("Empty IC2 model variant map"));
    }

    private static void putJson(Map<String, byte[]> output, String path, JsonObject json) {
        output.put(path, GSON.toJson(json).getBytes(StandardCharsets.UTF_8));
    }

    private static JsonObject personalSafeItemModel() {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cube");
        JsonObject textures = new JsonObject();
        for (String face : List.of("particle", "down", "up", "north", "south", "west", "east")) {
            String texture = switch (face) {
                case "down" -> "bottom";
                case "up" -> "top";
                case "north" -> "front";
                default -> "leftrightback";
            };
            textures.addProperty(face, "ic2ma:block/personal/personal_chest_" + texture);
        }
        model.add("textures", textures);
        return model;
    }

    /** The input models are normalized using their original keys, then published under flat IDs. */
    private static void flattenContentResources(Map<String, byte[]> output) {
        Map<String, byte[]> flat = new LinkedHashMap<>();
        for (ContentIds.Entry entry : ContentIds.entries()) {
            String root = entry.originalRoot();
            String id = entry.id();
            int index = entry.originalIndex();
            if (entry.block()) {
                String source = "blockstates/" + root + ".json";
                JsonObject old = parseJsonObject(output.get(source), source);
                JsonObject state = old.deepCopy();
                if (root.equals("cable")) {
                    JsonArray parts = new JsonArray();
                    for (JsonElement element : old.getAsJsonArray("multipart")) {
                        JsonObject part = element.getAsJsonObject().deepCopy();
                        JsonObject when = part.getAsJsonObject("when");
                        if (when.get("variant").getAsInt() != index) continue;
                        when.remove("variant");
                        when.addProperty("foam", "0");
                        parts.add(part);
                    }
                    String[] foamColors = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
                    for (int coating = 1; coating <= 17; coating++) {
                        JsonObject part = new JsonObject(), when = new JsonObject(), apply = new JsonObject();
                        when.addProperty("foam", Integer.toString(coating));
                        apply.addProperty("model", "ic2:block/cf/" + (coating == 1 ? "foam" : "wall_" + foamColors[coating - 2]));
                        part.add("when", when); part.add("apply", apply); parts.add(part);
                    }
                    state.add("multipart", parts);
                } else if (old.has("variants")) {
                    JsonObject variants = new JsonObject();
                    for (var pair : old.getAsJsonObject("variants").entrySet()) {
                        String key = pair.getKey();
                        if (key.startsWith("variant=")) {
                            String prefix = "variant=" + index;
                            if (!key.equals(prefix) && !key.startsWith(prefix + ",")) continue;
                            key = key.equals(prefix) ? "" : key.substring(prefix.length() + 1);
                        }
                        variants.add(key, pair.getValue().deepCopy());
                    }
                    if (variants.size() == 0) throw new IllegalStateException("No state model for " + id);
                    state.add("variants", variants);
                }
                putJson(flat, "blockstates/" + id + ".json", state);
            }
            if (entry.item()) {
                String source = "models/item/" + root + ".json";
                JsonObject old = parseJsonObject(output.get(source), source);
                JsonObject model = old.deepCopy();
                if (root.equals("mug")) {
                    model = aliasItemModel("brewing/mug_" + entry.originalKey().substring("mug/".length()));
                } else if (entry.originalKey() != null && old.has("overrides")) {
                    String parent = null;
                    for (JsonElement element : old.getAsJsonArray("overrides")) {
                        JsonObject override = element.getAsJsonObject();
                        JsonObject predicate = override.getAsJsonObject("predicate");
                        if (predicate.has("custom_model_data") && predicate.get("custom_model_data").getAsInt() == index + 1) {
                            parent = override.get("model").getAsString();
                            break;
                        }
                    }
                    if (parent == null && index < 0 && root.equals("fluid_cell")) {
                        parent = switch (entry.id()) {
                            case "water_fluid_cell", "lava_fluid_cell", "filled_fluid_cell" ->
                                    "ic2:item/ic2ma_generated/fluid_cell/generic_filled";
                            default -> old.get("parent").getAsString();
                        };
                    }
                    if (parent == null) throw new IllegalStateException("No finite item model for " + id);
                    model = new JsonObject();
                    model.addProperty("parent", parent);
                    if ("filled_fluid_cell".equals(id)) {
                        model = parseJsonObject(output.get("models/item/ic2ma_generated/fluid_cell/generic_filled.json"), id).deepCopy();
                    } else if ("water_fluid_cell".equals(id) || "lava_fluid_cell".equals(id)) {
                        model.addProperty("parent", "ic2:item/ic2ma_generated/fluid_cell/tinted");
                    }
                }
                if ("personal_chest".equals(id)) {
                    model = personalSafeItemModel();
                }
                if (root.equals("upgrade")) {
                    var kind = com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeKind.of(id);
                    if (kind != null && kind.directional()) {
                        String[] sides = {"down", "up", "north", "south", "west", "east"};
                        String original = entry.originalKey();
                        JsonArray directional = new JsonArray();
                        for (int d = 0; d < sides.length; d++) {
                            String target = original + "_" + sides[d];
                            requireItemModel(output, target, id);
                            JsonObject predicate = new JsonObject();
                            predicate.addProperty("ic2ma:upgrade_direction", (d + 1) / 8.0F);
                            JsonObject override = new JsonObject();
                            override.add("predicate", predicate);
                            override.addProperty("model", "ic2:item/" + target);
                            directional.add(override);
                        }
                        model.add("overrides", directional);
                    }
                }
                putJson(flat, "models/item/" + id + ".json", model);
            }
        }
        // Replace the original multiplexed blockstates with flat registry-specific states.
        for (String root : MANIFEST.registries().blocks()) output.remove("blockstates/" + root + ".json");
        output.remove("blockstates/cable.json");
        // Only the canonical state/item names are exposed. Nested original model resources are retained
        // as private runtime parents; their JSON references are rewritten into our namespace below.
        flat.forEach(output::put);
        for (String path : List.copyOf(output.keySet())) {
            if (path.startsWith("lang/") && path.endsWith(".json")) {
                JsonObject old = parseJsonObject(output.get(path), path);
                for (ContentIds.Entry entry : ContentIds.entries()) {
                    String key = entry.originalRoot().equals("mug") ? "ic2.mug." + entry.originalKey().substring("mug/".length())
                            : OriginalTranslationKeys.itemDescriptionId(entry.originalRoot(), entry.originalKey());
                    if (old.has(key)) {
                        old.add("item.ic2ma." + entry.id(), old.get(key).deepCopy());
                        if (entry.block()) old.add("block.ic2ma." + entry.id(), old.get(key).deepCopy());
                    }
                }
                putJson(output, path, old);
            }
            if (path.endsWith(".json") || path.endsWith(".mcmeta")) {
                String text = new String(output.get(path), StandardCharsets.UTF_8);
                output.put(path, text.replace("ic2:", "ic2ma:").replace("\"ic2.", "\"ic2ma.")
                        .replace(".ic2.", ".ic2ma.").getBytes(StandardCharsets.UTF_8));
            }
        }
    }

    private static void validateOutput(Map<String, byte[]> resources) {
        for (String resourcePath : resources.keySet()) {
            if (!CompiledIc2ResourcePack.isValidResourcePath(resourcePath)) {
                throw new IllegalStateException(
                        "Compiled IC2 runtime pack contains an invalid modern resource path: " + resourcePath);
            }
        }

        Set<String> modelIds = new java.util.LinkedHashSet<>();
        requireOutput(resources, "blockstates/cable.json");
        collectModelIds(parseJsonObject(resources.get("blockstates/cable.json"), "blockstates/cable.json"), modelIds);
        for (String block : MANIFEST.registries().blocks()) {
            String statePath = "blockstates/" + block + ".json";
            requireOutput(resources, statePath);
            collectModelIds(parseJsonObject(resources.get(statePath), statePath), modelIds);
        }
        for (String item : MANIFEST.registries().runtimeItems()) {
            String itemModelPath = "models/item/" + item + ".json";
            requireOutput(resources, itemModelPath);
            modelIds.add("ic2:item/" + item);
            collectModelIds(parseJsonObject(resources.get(itemModelPath), itemModelPath), modelIds);
        }

        for (Ic2FluidSpec spec : Ic2FluidSpec.values()) {
            modelIds.add("ic2:item/" + spec.bucketPath());
            requireOutput(resources, textureResourcePath(spec.stillTexture()));
            requireOutput(resources, textureResourcePath(spec.flowTexture()));
        }
        Set<String> validatedModels = new HashSet<>();
        for (String modelId : modelIds) {
            validateIc2Model(modelId, resources, validatedModels);
        }
        requireOutput(resources, "models/block/machine/processing/basic/macerator.json");
        requireOutput(resources, "textures/block/machine/processing/basic/macerator_front.png");
    }

    private static void collectModelIds(JsonElement element, Set<String> output) {
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                collectModelIds(child, output);
            }
            return;
        }
        if (!element.isJsonObject()) {
            return;
        }
        for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
            if ("model".equals(entry.getKey()) && entry.getValue().isJsonPrimitive()) {
                output.add(entry.getValue().getAsString());
            } else {
                collectModelIds(entry.getValue(), output);
            }
        }
    }

    private static void validateIc2Model(
            String modelId, Map<String, byte[]> resources, Set<String> validatedModels) {
        String path;
        if (modelId.startsWith("ic2:block/")) {
            path = "models/block/" + modelId.substring("ic2:block/".length()) + ".json";
        } else if (modelId.startsWith("ic2:item/")) {
            path = "models/item/" + modelId.substring("ic2:item/".length()) + ".json";
        } else {
            return;
        }
        if (!validatedModels.add(path)) {
            return;
        }
        requireOutput(resources, path);
        JsonObject model = parseJsonObject(resources.get(path), path);

        JsonElement parent = model.get("parent");
        if (parent != null && parent.isJsonPrimitive()) {
            validateIc2Model(parent.getAsString(), resources, validatedModels);
        }

        JsonObject textures = model.has("textures") && model.get("textures").isJsonObject()
                ? model.getAsJsonObject("textures")
                : null;
        if (textures != null) {
            for (Map.Entry<String, JsonElement> textureEntry : textures.entrySet()) {
                JsonElement texture = textureEntry.getValue();
                if (!texture.isJsonPrimitive()) {
                    continue;
                }
                String textureId = texture.getAsString();
                if (textureId.startsWith("#") || !textureId.startsWith("ic2:")) {
                    continue;
                }
                requireOutput(resources, textureResourcePath(textureId));
            }
        }
    }

    /** Resolves an IC2 model texture id to the path exposed by the compiled modern pack. */
    static String textureResourcePath(String textureId) {
        String normalized = normalizeLegacyTextureId(textureId.replace("ic2ma:", "ic2:"));
        if (normalized.startsWith("ic2:block/")) {
            return "textures/block/" + normalized.substring("ic2:block/".length()) + ".png";
        }
        if (normalized.startsWith("ic2:item/")) {
            return "textures/item/" + normalized.substring("ic2:item/".length()) + ".png";
        }
        if (normalized.startsWith("ic2:")) {
            return "textures/" + normalized.substring("ic2:".length()) + ".png";
        }
        throw new IllegalArgumentException("Not an IC2 texture id: " + textureId);
    }


    private static void requireOutput(Map<String, byte[]> resources, String path) {
        if (!resources.containsKey(path)) {
            throw new IllegalStateException("Compiled IC2 resource pack is missing " + path);
        }
    }

    private IC2RuntimeResourceCompiler() {
    }
}
