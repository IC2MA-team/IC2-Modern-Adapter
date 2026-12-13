package com.shipovskijkorp.ic2modernadapter.resource;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Converts the supported local archive's chest tables; no table contents are bundled. */
final class LegacyChestLootCompiler {
    private static final String INPUT = "loot_tables/chests/";
    private static final List<String> TABLES = List.of("abandoned_mineshaft", "desert_pyramid", "end_city_treasure",
            "igloo_chest", "jungle_temple", "nether_bridge", "simple_dungeon", "spawn_bonus_chest",
            "stronghold_corridor", "stronghold_crossing", "stronghold_library", "village_blacksmith");
    private static final Set<String> SIMPLE_ITEMS = Set.of("bronze_pickaxe", "bronze_sword", "bronze_helmet",
            "bronze_chestplate", "bronze_leggings", "bronze_boots", "filled_tin_can", "treetap");

    static Set<String> inputs() {
        return TABLES.stream().map(name -> INPUT + name + ".json").collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    static boolean acceptsOutput(String path) {
        return TABLES.stream().anyMatch(name -> path.equals(outputPath(name, false)) || path.equals(outputPath(name, true)));
    }

    private static String outputPath(String name, boolean singular) {
        String modern = name.equals("village_blacksmith") ? "village/village_weaponsmith" : name;
        return (singular ? "loot_table/chests/" : "loot_tables/chests/") + modern + ".json";
    }

    static Map<String, byte[]> compile(RuntimeAssetSource archive, boolean singular) throws IOException {
        Map<String, byte[]> result = new LinkedHashMap<>();
        for (String name : TABLES) {
            String path = INPUT + name + ".json";
            try {
                result.put(outputPath(name, singular), convert(archive.readAsset(path)));
            } catch (IOException invalid) {
                throw new IOException("Unable to convert supported chest table " + path, invalid);
            }
        }
        return result;
    }

    static byte[] convert(byte[] bytes) throws IOException {
        Map<?, ?> root = ArchiveResourceValidation.parseObject(bytes);
        requireKeys(root, Set.of("pools"), Set.of());
        List<?> pools = array(root.get("pools"));
        if (pools.size() != 1) throw invalid();
        Map<?, ?> pool = object(pools.get(0));
        requireKeys(pool, Set.of("name", "rolls", "entries"), Set.of());
        if (!"ic2".equals(pool.get("name"))) throw invalid();
        StringBuilder json = new StringBuilder("{\"type\":\"minecraft:chest\",\"pools\":[{\"rolls\":");
        json.append(numberProvider(pool.get("rolls"))).append(",\"entries\":[");
        List<?> entries = array(pool.get("entries"));
        if (entries.isEmpty() || entries.size() > 64) throw invalid();
        boolean first = true;
        for (Object value : entries) {
            if (!first) json.append(',');
            first = false;
            json.append(entry(object(value)));
        }
        return json.append("]}]}").toString().getBytes(StandardCharsets.UTF_8);
    }

    private static String entry(Map<?, ?> entry) throws IOException {
        String type = string(entry.get("type"));
        int weight = integer(entry.get("weight"), 1, 10000);
        if (type.equals("empty")) {
            requireKeys(entry, Set.of("type", "weight"), Set.of());
            return "{\"type\":\"minecraft:empty\",\"weight\":" + weight + "}";
        }
        if (!type.equals("item")) throw invalid();
        requireKeys(entry, Set.of("type", "name", "weight"), Set.of("entryName", "functions"));
        Integer metadata = null;
        String count = null;
        if (entry.containsKey("functions")) {
            for (Object value : array(entry.get("functions"))) {
                Map<?, ?> function = object(value);
                switch (string(function.get("function"))) {
                    case "set_data" -> {
                        requireKeys(function, Set.of("function", "data"), Set.of());
                        if (metadata != null) throw invalid();
                        metadata = integer(function.get("data"), 0, 32767);
                    }
                    case "set_count" -> {
                        requireKeys(function, Set.of("function", "count"), Set.of());
                        if (count != null) throw invalid();
                        count = numberProvider(function.get("count"));
                    }
                    default -> throw invalid();
                }
            }
        }
        String item = modernItem(string(entry.get("name")), metadata);
        return "{\"type\":\"minecraft:item\",\"weight\":" + weight + ",\"name\":\"" + item + "\""
                + (count == null ? "" : ",\"functions\":[{\"function\":\"minecraft:set_count\",\"count\":" + count + "}]") + "}";
    }

    private static String modernItem(String old, Integer metadata) throws IOException {
        if (metadata != null) {
            if (old.equals("ic2:ingot")) return switch (metadata) {
                case 1 -> "ic2ma:bronze_ingot";
                case 2 -> "minecraft:copper_ingot";
                case 6 -> "ic2ma:tin_ingot";
                default -> throw invalid();
            };
            if (old.equals("ic2:misc_resource")) return switch (metadata) {
                case 1 -> "ic2ma:iridium_ore";
                case 2 -> "ic2ma:iridium_shard";
                default -> throw invalid();
            };
            throw invalid();
        }
        if (old.equals("ic2:sapling")) return "ic2ma:rubber_sapling";
        if (old.startsWith("ic2:") && SIMPLE_ITEMS.contains(old.substring(4))) return "ic2ma:" + old.substring(4);
        throw invalid();
    }

    private static String numberProvider(Object value) throws IOException {
        if (value instanceof BigDecimal) return Integer.toString(integer(value, 0, 10000));
        Map<?, ?> range = object(value);
        requireKeys(range, Set.of("min", "max"), Set.of());
        int min = integer(range.get("min"), 0, 10000), max = integer(range.get("max"), min, 10000);
        return "{\"type\":\"minecraft:uniform\",\"min\":" + min + ",\"max\":" + max + "}";
    }

    private static void requireKeys(Map<?, ?> object, Set<String> required, Set<String> optional) throws IOException {
        if (!object.keySet().containsAll(required)) throw invalid();
        for (Object key : object.keySet()) if (!required.contains(key) && !optional.contains(key)) throw invalid();
    }
    private static Map<?, ?> object(Object value) throws IOException { if (value instanceof Map<?, ?> map) return map; throw invalid(); }
    private static List<?> array(Object value) throws IOException { if (value instanceof List<?> list) return list; throw invalid(); }
    private static String string(Object value) throws IOException { if (value instanceof String text) return text; throw invalid(); }
    private static int integer(Object value, int min, int max) throws IOException {
        if (!(value instanceof BigDecimal number) || number.compareTo(BigDecimal.valueOf(min)) < 0
                || number.compareTo(BigDecimal.valueOf(max)) > 0) throw invalid();
        try {
            int result = number.intValueExact();
            if (result < min || result > max) throw invalid();
            return result;
        } catch (ArithmeticException wrong) { throw invalid(); }
    }
    private static IOException invalid() { return new IOException("Unsupported legacy chest-table structure"); }
    private LegacyChestLootCompiler() {}
}
