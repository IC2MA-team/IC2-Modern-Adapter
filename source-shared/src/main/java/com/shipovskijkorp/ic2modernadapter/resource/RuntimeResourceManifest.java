package com.shipovskijkorp.ic2modernadapter.resource;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Explicit consumer policy for the pinned reference. Raw inputs are never pack entries. */
final class RuntimeResourceManifest {
    static final List<String> LEGACY_BLOCKSTATES = List.of(
            "te", "resource", "leaves", "rubber_wood", "sapling", "scaffold", "foam",
            "fence", "sheet", "glass", "wall", "mining_pipe", "reinforced_door",
            "dynamite", "refractory_bricks", "fluid");
    private static final Set<String> RECIPE_INPUTS = Set.of(
            "config/shaped_recipes.ini", "config/shapeless_recipes.ini", "config/furnace.ini",
            "config/macerator.ini", "config/compressor.ini", "config/extractor.ini",
            "config/metal_former_extruding.ini", "config/metal_former_rolling.ini",
            "config/metal_former_cutting.ini", "config/ore_washer.ini", "config/thermal_centrifuge.ini", "config/blast_furnace.ini");
    private static final Set<String> BLOCKSTATE_INPUTS = LEGACY_BLOCKSTATES.stream()
            .map(name -> "blockstates/" + name + ".json").collect(Collectors.toUnmodifiableSet());
    private static final Set<String> GUI_ALIASES = Set.of("guisolardestiller.png", "guifluidheatgenerator.png", "guisolidheatgenerator.png",
            "guirtheatgenerator.png", "guielectricheatgenerator.png", "guistirlingkineticgenerator.png", "guinuke.png");
    private static final Set<String> SOUND_ALIASES = Set.of("tools/odscanner", "tools/mininglaser/mininglaser",
            "tools/mininglaser/mininglaserlowfocus", "tools/mininglaser/mininglaserlongrange",
            "tools/mininglaser/mininglaserscatter", "tools/mininglaser/mininglaserexplosive", "tools/jetpack/jetpackloop");

    static Set<String> requiredInputs(RuntimePackDomain domain) {
        return domain == RuntimePackDomain.SERVER_DATA ? Stream.concat(RECIPE_INPUTS.stream(), LegacyChestLootCompiler.inputs().stream())
                .collect(Collectors.toUnmodifiableSet()) :
                Stream.concat(BLOCKSTATE_INPUTS.stream(), Stream.of("lang_ic2/en_us.properties"))
                        .collect(Collectors.toUnmodifiableSet());
    }

    static boolean acceptsInput(RuntimePackDomain domain, String path) {
        if (domain == RuntimePackDomain.SERVER_DATA) return RECIPE_INPUTS.contains(path) || LegacyChestLootCompiler.inputs().contains(path);
        if (BLOCKSTATE_INPUTS.contains(path) || path.matches("lang_ic2/[a-zA-Z0-9_]+\\.properties")) return true;
        String lower = path.toLowerCase(Locale.ROOT);
        if (lower.startsWith("textures/gui/") && GUI_ALIASES.contains(lower.substring("textures/gui/".length()))) return true;
        if (lower.startsWith("sounds/") && lower.endsWith(".ogg")
                && SOUND_ALIASES.contains(lower.substring(7, lower.length() - 4))) return true;
        return directClientInput(path);
    }

    /** Keep compatible model parents and texture families conservatively: renderers may construct IDs at runtime. */
    static boolean directClientInput(String path) {
        if (!CompiledIc2ResourcePack.isValidResourcePath(path)) return false;
        return (path.startsWith("models/block/") || path.startsWith("models/item/")) && path.endsWith(".json")
                || (path.startsWith("textures/blocks/") || path.startsWith("textures/items/")
                    || path.startsWith("textures/gui/") || path.startsWith("textures/armor/")
                    || path.startsWith("textures/models/")) && (path.endsWith(".png") || path.endsWith(".png.mcmeta"))
                || path.startsWith("sounds/") && path.endsWith(".ogg") || path.equals("sounds.json");
    }

    static boolean acceptsOutput(RuntimePackDomain domain, String path) {
        if (!CompiledIc2ResourcePack.isValidResourcePath(path)) return false;
        if (domain == RuntimePackDomain.SERVER_DATA) {
            return ((path.startsWith("recipes/ic2ma_original/") || path.startsWith("recipe/ic2ma_original/")) && path.endsWith(".json"))
                    || LegacyChestLootCompiler.acceptsOutput(path);
        }
        return (path.startsWith("models/") || path.startsWith("blockstates/") || path.startsWith("lang/")) && path.endsWith(".json")
                || path.startsWith("textures/") && (path.endsWith(".png") || path.endsWith(".png.mcmeta"))
                || path.startsWith("sounds/") && path.endsWith(".ogg") || path.equals("sounds.json");
    }

    private RuntimeResourceManifest() {}
}
