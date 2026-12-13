package com.shipovskijkorp.ic2modernadapter.content;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.shipovskijkorp.ic2modernadapter.worldgen.SilverOreVariant;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** Regression checks for worldgen/datapack identity and configured ore distribution. */
final class OreWorldgenParityTest {
    private static final String ROOT = "/data/ic2ma/";

    @Test
    void oreDistributionMatchesConfiguredProfile() {
        verifyOre("tin", 8, 28, -64, 96, "uniform");
        verifyOre("lead", 8, 20, -64, 64, "uniform");
        verifyOre("uranium", 6, 10, -64, 64, "uniform");
        verifyOre("silver", 9, 4, -64, 32, "trapezoid");
        JsonObject extra = json(ROOT + "worldgen/placed_feature/silver_ore_mountains.json");
        assertEquals("ic2ma:silver_ore", extra.get("feature").getAsString());
        assertEquals(7, extra.getAsJsonArray("placement").get(0).getAsJsonObject().get("count").getAsInt());
    }

    @Test
    void allNewOresHaveModelsLootTagsAndTextures() throws java.io.IOException {
        for (String path : new String[] {"silver_ore", "deepslate_silver_ore", "deepslate_tin_ore",
                "deepslate_lead_ore", "deepslate_uranium_ore"}) {
            json("/assets/ic2ma/blockstates/" + path + ".json");
            json("/assets/ic2ma/models/block/" + path + ".json");
            json("/assets/ic2ma/models/item/" + path + ".json");
            json(ROOT + "loot_table/blocks/" + path + ".json");
            json(ROOT + "loot_tables/blocks/" + path + ".json");
            try (InputStream texture = OreWorldgenParityTest.class.getResourceAsStream(
                    "/assets/ic2ma/textures/block/" + path + ".png")) {
                assertNotNull(texture, "Missing ore texture: " + path);
            }
        }
        for (String metal : new String[] {"silver", "tin", "lead", "uranium"}) {
            for (String namespace : new String[] {"c", "forge"}) {
                for (String folder : new String[] {"item", "items"}) {
                    JsonObject tag = json("/data/" + namespace + "/tags/" + folder + "/ores/" + metal + ".json");
                    JsonArray values = tag.getAsJsonArray("values");
                    assertTrue(values.contains(new JsonPrimitive("ic2ma:" + metal + "_ore")));
                    assertTrue(values.contains(new JsonPrimitive("ic2ma:deepslate_" + metal + "_ore")));
                    assertEquals(false, tag.get("replace").getAsBoolean());
                }
            }
        }
    }

    @Test
    void originalResourceOreDropsRetainVariantIdentityOnBothMcVersions() {
        Map<String, String> expected = Map.ofEntries(
                Map.entry("resource/basalt", "minecraft:basalt"),
                Map.entry("resource/lead_ore", "ic2ma:lead_ore"),
                Map.entry("resource/tin_ore", "ic2ma:tin_ore"),
                Map.entry("resource/uranium_ore", "ic2ma:uranium_ore"),
                Map.entry("resource/bronze_block", "ic2ma:bronze_block"),
                Map.entry("resource/lead_block", "ic2ma:lead_block"),
                Map.entry("resource/steel_block", "ic2ma:steel_block"),
                Map.entry("resource/tin_block", "ic2ma:tin_block"),
                Map.entry("resource/uranium_block", "ic2ma:uranium_block"),
                Map.entry("resource/reinforced_stone", "ic2ma:reinforced_stone"),
                Map.entry("resource/machine", "ic2ma:machine_casing"),
                Map.entry("resource/advanced_machine", "ic2ma:advanced_machine_casing"),
                Map.entry("resource/reactor_vessel", "ic2ma:reactor_vessel"),
                Map.entry("resource/silver_block", "ic2ma:silver_block"));
        Set<String> originalKeys = OriginalContentManifest.get().stackVariants("resource").stream()
                .map(OriginalContentManifest.StackVariant::key).collect(Collectors.toSet());
        assertEquals(expected.keySet(), originalKeys);
        for (var entry : expected.entrySet()) {
            String itemId = entry.getValue();
            assertEquals(itemId, ContentIds.itemId(entry.getKey()));
            if (VanillaBasalt.ITEM_ID.equals(itemId)) continue;
            String path = itemId.substring("ic2ma:".length());
            var nativeEntry = NativeContent.get(path);
            assertNotNull(nativeEntry, "Missing registered resource: " + itemId);
            assertTrue(nativeEntry.block());
            assertTrue(nativeEntry.item());
            assertSelfDrop(path);
        }
        assertEquals("ic2ma:silver_ore", ContentIds.itemId(SilverOreVariant.KEY));
        assertSelfDrop("silver_ore");
        for (String metal : new String[] {"tin", "lead", "uranium", "silver"}) {
            assertSelfDrop("deepslate_" + metal + "_ore");
        }
    }

    private static void assertSelfDrop(String path) {
        for (String folder : new String[] {"loot_tables", "loot_table"}) {
            JsonObject table = json(ROOT + folder + "/blocks/" + path + ".json");
            assertEquals("minecraft:block", table.get("type").getAsString());
            JsonArray pools = table.getAsJsonArray("pools");
            assertEquals(1, pools.size());
            JsonObject pool = pools.get(0).getAsJsonObject();
            assertEquals(1, pool.get("rolls").getAsInt());
            JsonArray entries = pool.getAsJsonArray("entries");
            assertEquals(1, entries.size());
            JsonObject drop = entries.get(0).getAsJsonObject();
            assertEquals("minecraft:item", drop.get("type").getAsString());
            assertEquals("ic2ma:" + path, drop.get("name").getAsString());
            assertFalse(drop.has("functions"), "Unexpected legacy variant data: " + path);
            assertEquals("minecraft:survives_explosion", pool.getAsJsonArray("conditions")
                    .get(0).getAsJsonObject().get("condition").getAsString());
        }
    }

    private static void verifyOre(String name, int size, int count, int min, int max,
                                  String distribution) {
        JsonObject config = json(ROOT + "worldgen/configured_feature/" + name + "_ore.json")
                .getAsJsonObject("config");
        assertEquals(size, config.get("size").getAsInt());
        JsonArray targets = config.getAsJsonArray("targets");
        assertEquals(2, targets.size());
        JsonObject stoneState = targets.get(0).getAsJsonObject().getAsJsonObject("state");
        assertEquals("ic2ma:" + name + "_ore", stoneState.get("Name").getAsString());
        assertFalse(stoneState.has("Properties"));
        assertEquals("minecraft:stone_ore_replaceables", targets.get(0).getAsJsonObject()
                .getAsJsonObject("target").get("tag").getAsString());
        assertEquals("minecraft:deepslate_ore_replaceables", targets.get(1).getAsJsonObject()
                .getAsJsonObject("target").get("tag").getAsString());
        assertEquals("ic2ma:deepslate_" + name + "_ore",
                targets.get(1).getAsJsonObject().getAsJsonObject("state").get("Name").getAsString());
        JsonObject placed = json(ROOT + "worldgen/placed_feature/" + name + "_ore.json");
        assertEquals("ic2ma:" + name + "_ore", placed.get("feature").getAsString());
        JsonArray placement = placed.getAsJsonArray("placement");
        assertEquals(count, placement.get(0).getAsJsonObject().get("count").getAsInt());
        JsonObject height = placement.get(2).getAsJsonObject().getAsJsonObject("height");
        assertEquals("minecraft:" + distribution, height.get("type").getAsString());
        assertEquals(min, height.getAsJsonObject("min_inclusive").get("absolute").getAsInt());
        assertEquals(max, height.getAsJsonObject("max_inclusive").get("absolute").getAsInt());
    }

    private static JsonObject json(String path) {
        try (InputStream stream = OreWorldgenParityTest.class.getResourceAsStream(path)) {
            assertNotNull(stream, "Missing datapack resource: " + path);
            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                JsonElement parsed = JsonParser.parseReader(reader);
                return parsed.getAsJsonObject();
            }
        } catch (java.io.IOException exception) {
            throw new AssertionError("Failed to read " + path, exception);
        }
    }
}
