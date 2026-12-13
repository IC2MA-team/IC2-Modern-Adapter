package com.shipovskijkorp.ic2modernadapter.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shipovskijkorp.ic2modernadapter.energy.cable.EuCableVariant;
import com.shipovskijkorp.ic2modernadapter.content.OriginalVisualColors;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class IC2RuntimeResourceCompilerTest {
    @Test
    void explosiveModelsRemainUprightForEverySavedFacing() {
        var manifest = com.shipovskijkorp.ic2modernadapter.content.OriginalContentManifest.get();
        JsonObject types = new JsonObject();
        for (var variant : manifest.stackVariants("te")) {
            String name = variant.key().substring("te/".length());
            JsonObject descriptor = new JsonObject();
            descriptor.addProperty("model", "ic2:" + (name.equals("nuke") || name.equals("itnt")
                    ? "explosive/" : "machine/") + name);
            types.add(name, descriptor);
        }
        JsonObject oldState = new JsonObject();
        JsonObject variants = new JsonObject();
        variants.add("type", types);
        variants.add("facing", JsonParser.parseString("""
                {"down":{"x":90},"up":{"x":270},"north":{"transform":"forge:default-block"},
                 "south":{"y":180},"west":{"y":270},"east":{"y":90}}
                """));
        oldState.add("variants", variants);
        JsonObject result = IC2RuntimeResourceCompiler.compileFacingVariants("te", oldState)
                .getAsJsonObject("variants");
        for (String name : java.util.List.of("nuke", "itnt", "solar_distiller")) {
            int index = manifest.stackVariantIndex("te/" + name);
            for (boolean active : new boolean[] {false, true}) {
                for (String facing : java.util.List.of("up", "down", "north", "south", "west", "east")) {
                    String key = "variant=" + index + ",facing=" + facing + ",active=" + active;
                    JsonObject model = result.getAsJsonObject(key);
                    assertTrue(model != null, key);
                    assertFalse(model.has("x"), key);
                    assertEquals(switch (facing) {
                        case "south" -> 180;
                        case "west" -> 270;
                        case "east" -> 90;
                        default -> 0;
                    }, model.has("y") ? model.get("y").getAsInt() : 0, key);
                    assertEquals("ic2:block/" + (name.equals("solar_distiller") ? "machine/" : "explosive/") + name,
                            model.get("model").getAsString(), key);
                }
            }
        }
        // A genuine six-way block must retain its vertical model rotations.
        int mfe = manifest.stackVariantIndex("te/mfe");
        assertEquals(90, result.getAsJsonObject("variant=" + mfe + ",facing=down,active=false").get("x").getAsInt());
        assertEquals(270, result.getAsJsonObject("variant=" + mfe + ",facing=up,active=false").get("x").getAsInt());
    }

    @Test
    void laserUsesOriginalModelWithoutBakedChargeBars() {
        Map<String, byte[]> output = new LinkedHashMap<>();
        String original = "models/item/tool/electric/mining_laser.json";
        byte[] source = "{\"parent\":\"minecraft:item/handheld\"}".getBytes(StandardCharsets.UTF_8);
        output.put(original, source);
        IC2RuntimeResourceCompiler.compileMiningLaserModel(output);

        org.junit.jupiter.api.Assertions.assertArrayEquals(source, output.get(original));
        JsonObject model = JsonParser.parseString(new String(output.get("models/item/mining_laser.json"),
                StandardCharsets.UTF_8)).getAsJsonObject();
        assertEquals("ic2:item/tool/electric/mining_laser", model.get("parent").getAsString());
        assertFalse(model.has("overrides"));
        assertFalse(model.has("textures"));
        assertEquals(2, output.size(), "No extra charge-gauge models or textures");
    }

    @Test
    void generatesFluidLevelModelsAndRuntimeBucketWithoutBundledAssets() throws java.io.IOException {
        var spec = com.shipovskijkorp.ic2modernadapter.fluid.Ic2FluidSpec.COOLANT;
        Map<String, byte[]> output = new LinkedHashMap<>();
        var image = new java.awt.image.BufferedImage(16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, 0xFF112233);
        var png = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(image, "png", png);
        for (String id : java.util.List.of(spec.stillTexture(), spec.flowTexture())) {
            String path = IC2RuntimeResourceCompiler.textureResourcePath(id);
            output.put(path, png.toByteArray());
            output.put(path + ".mcmeta", "{\"animation\":{}}".getBytes(StandardCharsets.UTF_8));
        }
        JsonObject levels = IC2RuntimeResourceCompiler.compileFluidBlock(spec.path(), output).getAsJsonObject("variants");
        assertEquals(8, levels.size());
        for (int level = 0; level < 8; level++) assertTrue(levels.has("level=" + level));
        assertFalse(output.containsKey("models/item/coolant.json"));
        FluidBucketModels.forge().compile(spec, output);
        var forge = JsonParser.parseString(new String(output.get("models/item/coolant_bucket.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        assertEquals("forge:fluid_container", forge.get("loader").getAsString());
        assertEquals("forge:item/bucket", forge.get("parent").getAsString());
        assertEquals("ic2:coolant", forge.get("fluid").getAsString());
        assertTrue(forge.get("flip_gas").getAsBoolean());
        FluidBucketModels.neoForge().compile(spec, output);
        var neo = JsonParser.parseString(new String(output.get("models/item/coolant_bucket.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        assertEquals("neoforge:fluid_container", neo.get("loader").getAsString());
        assertEquals("neoforge:item/bucket", neo.get("parent").getAsString());
        assertFalse(output.containsKey("textures/item/ic2ma_generated/fluid_bucket/coolant.png"));
    }

    @Test
    void rewritesLegacyPluralTextureIdsToModernAtlasPaths() {
        assertEquals("ic2:block/fence_iron",
                IC2RuntimeResourceCompiler.normalizeLegacyTextureId("ic2:blocks/fence_iron"));
        assertEquals("ic2:item/armor/advanced_batpack",
                IC2RuntimeResourceCompiler.normalizeLegacyTextureId("ic2:items/armor/advanced_batpack"));
    }

    @Test
    void mapsLegacyTextureFilesToModernAtlasDirectories() {
        assertEquals("textures/block/fluid/uu_matter_still.png",
                IC2RuntimeResourceCompiler.normalizeLegacyTexturePath(
                        "textures/blocks/fluid/uu_matter_still.png"));
        assertEquals("textures/item/armor/advanced_batpack.png",
                IC2RuntimeResourceCompiler.normalizeLegacyTexturePath(
                        "textures/items/armor/advanced_batpack.png"));
    }

    @Test
    void resolvesLegacyAndModernTextureIdsAgainstCompiledPaths() {
        assertEquals("textures/block/fluid/uu_matter_still.png",
                IC2RuntimeResourceCompiler.textureResourcePath(
                        "ic2:blocks/fluid/uu_matter_still"));
        assertEquals("textures/block/fluid/uu_matter_still.png",
                IC2RuntimeResourceCompiler.textureResourcePath(
                        "ic2:block/fluid/uu_matter_still"));
        assertEquals("textures/item/armor/advanced_batpack.png",
                IC2RuntimeResourceCompiler.textureResourcePath(
                        "ic2:items/armor/advanced_batpack"));
    }

    @Test
    void generatesModernReinforcedDoorModelsForEveryWorldState() {
        Map<String, byte[]> output = new LinkedHashMap<>();
        output.put("textures/block/reinforced_door_bottom.png", new byte[] {1});
        output.put("textures/block/reinforced_door_top.png", new byte[] {2});
        JsonObject variants = IC2RuntimeResourceCompiler.compileReinforcedDoor(output).getAsJsonObject("variants");
        assertEquals(32, variants.size());
        // Independent expected rotations, in east/south/west/north order, from vanilla doors.
        String[] facings = {"east", "south", "west", "north"};
        int[][] rotations = {{0, 90, 180, 270}, {90, 180, 270, 0},
                {0, 90, 180, 270}, {270, 0, 90, 180}};
        String[] hinges = {"left", "left", "right", "right"};
        boolean[] opens = {false, true, false, true};
        for (String half : java.util.List.of("lower", "upper")) {
            String part = half.equals("lower") ? "bottom" : "top";
            for (int i = 0; i < hinges.length; i++) {
                String suffix = part + "_" + hinges[i] + (opens[i] ? "_open" : "");
                String stem = "reinforced_door_" + suffix;
                JsonObject model = JsonParser.parseString(new String(output.get("models/block/" + stem + ".json"),
                        StandardCharsets.UTF_8)).getAsJsonObject();
                assertEquals("minecraft:block/door_" + suffix, model.get("parent").getAsString());
                assertEquals("minecraft:cutout", model.get("render_type").getAsString());
                assertEquals("ic2:block/reinforced_door_bottom", model.getAsJsonObject("textures").get("bottom").getAsString());
                assertEquals("ic2:block/reinforced_door_top", model.getAsJsonObject("textures").get("top").getAsString());
                for (int direction = 0; direction < facings.length; direction++) {
                    String key = "facing=" + facings[direction] + ",half=" + half + ",hinge=" + hinges[i] + ",open=" + opens[i];
                    JsonObject descriptor = variants.getAsJsonObject(key);
                    assertEquals("ic2:block/" + stem, descriptor.get("model").getAsString(), key);
                    assertEquals(rotations[i][direction], descriptor.has("y") ? descriptor.get("y").getAsInt() : 0, key);
                }
            }
        }
        assertEquals(10, output.size()); // Eight block models and two unchanged textures.
    }

    @Test
    void removesOnlyObsoleteDoorWorldModelsAndPreservesOriginalAssets() {
        Map<String, byte[]> output = new LinkedHashMap<>();
        byte[] bottom = {1, 2, 3}, top = {4, 5, 6}, item = {7, 8, 9}, other = {10};
        output.put("textures/block/reinforced_door_bottom.png", bottom);
        output.put("textures/block/reinforced_door_top.png", top);
        output.put("models/item/reinforced_door.json", item);
        output.put("models/block/reinforced_glass.json", other);
        for (String part : java.util.List.of("bottom", "top")) {
            output.put("models/block/reinforced_door_" + part + ".json", new byte[] {0});
            output.put("models/block/reinforced_door_" + part + "_rh.json", new byte[] {0});
        }
        IC2RuntimeResourceCompiler.compileReinforcedDoor(output);
        for (String part : java.util.List.of("bottom", "top")) {
            assertFalse(output.containsKey("models/block/reinforced_door_" + part + ".json"));
            assertFalse(output.containsKey("models/block/reinforced_door_" + part + "_rh.json"));
        }
        org.junit.jupiter.api.Assertions.assertArrayEquals(bottom, output.get("textures/block/reinforced_door_bottom.png"));
        org.junit.jupiter.api.Assertions.assertArrayEquals(top, output.get("textures/block/reinforced_door_top.png"));
        org.junit.jupiter.api.Assertions.assertArrayEquals(item, output.get("models/item/reinforced_door.json"));
        org.junit.jupiter.api.Assertions.assertArrayEquals(other, output.get("models/block/reinforced_glass.json"));
    }

    @Test
    void generatesCableMultipartModelsFromOriginalTextures() {
        Map<String, byte[]> output = new LinkedHashMap<>();
        for (EuCableVariant cable : EuCableVariant.values()) {
            for (boolean active : java.util.List.of(false, true)) {
                output.put(
                        "textures/block/wiring/cable/" + cable.blockModelStem(active) + ".png",
                        new byte[] {1});
            }
        }

        IC2RuntimeResourceCompiler.compileCableBlockstate(output);

        JsonObject blockstate = JsonParser.parseString(new String(
                        output.get("blockstates/cable.json"), StandardCharsets.UTF_8))
                .getAsJsonObject();
        assertFalse(blockstate.has("variants"));
        assertTrue(blockstate.has("multipart"));
        assertEquals(EuCableVariant.values().length * 2 * 7,
                blockstate.getAsJsonArray("multipart").size());
        assertTrue(output.containsKey(
                "models/block/ic2ma_generated/cable/0/idle/center.json"));
        assertTrue(output.containsKey(
                "models/block/ic2ma_generated/cable/13/active/east.json"));
    }

    @Test
    void usesVanillaBasaltForReservedResourceSlotWithoutMovingOtherModels() {
        var variants = com.shipovskijkorp.ic2modernadapter.content.OriginalContentManifest.get().stackVariants("resource");
        JsonObject types = new JsonObject();
        for (var variant : variants) {
            String name = variant.key().substring("resource/".length());
            if (name.equals("basalt")) continue; // The old asset must not be required.
            JsonObject descriptor = new JsonObject();
            descriptor.addProperty("model", "ic2:resource/" + name);
            types.add(name, descriptor);
        }
        JsonObject legacyVariants = new JsonObject(); legacyVariants.add("type", types);
        JsonObject oldState = new JsonObject(); oldState.add("variants", legacyVariants);
        var state = IC2RuntimeResourceCompiler.compileTypeVariants("resource", oldState).getAsJsonObject("variants");
        assertEquals("minecraft:block/basalt", state.getAsJsonObject("variant=0").get("model").getAsString());
        assertEquals("ic2:block/resource/lead_ore", state.getAsJsonObject("variant=1").get("model").getAsString());
        assertEquals("ic2:block/ic2ma_generated/silver_ore", state.getAsJsonObject("variant=14").get("model").getAsString());
        var item = IC2RuntimeResourceCompiler.compileVariantItemModel("resource", oldState, variants, new LinkedHashMap<>());
        assertEquals("minecraft:block/basalt", item.get("parent").getAsString());
        var overrides = item.getAsJsonArray("overrides");
        assertEquals("minecraft:block/basalt", overrides.get(0).getAsJsonObject().get("model").getAsString());
        assertEquals(2, overrides.get(1).getAsJsonObject().getAsJsonObject("predicate").get("custom_model_data").getAsInt());
        assertEquals("ic2:block/resource/lead_ore", overrides.get(1).getAsJsonObject().get("model").getAsString());
    }

    @Test
    void publishesSilverAsAnIc2ResourceBlockModel() throws java.io.IOException {
        Map<String, byte[]> output = new LinkedHashMap<>();
        IC2RuntimeResourceCompiler.compileSilverOreAssets(output);
        assertTrue(output.get("textures/block/ic2ma_generated/silver_ore.png").length > 0);
        JsonObject model = JsonParser.parseString(new String(
                output.get("models/block/ic2ma_generated/silver_ore.json"), StandardCharsets.UTF_8))
                .getAsJsonObject();
        assertEquals("ic2:block/ic2ma_generated/silver_ore",
                model.getAsJsonObject("textures").get("all").getAsString());
    }

    @Test
    void generatesAllRubberWoodResinStates() {
        JsonObject stateMap = new JsonObject();
        for (String axis : java.util.List.of("x", "y", "z")) {
            JsonObject descriptor = new JsonObject();
            descriptor.addProperty("model", "ic2:resource/rubber_wood");
            stateMap.add("plain_" + axis, descriptor);
        }
        for (String fill : java.util.List.of("dry", "wet")) {
            for (String direction : java.util.List.of("north", "south", "west", "east")) {
                JsonObject descriptor = new JsonObject();
                descriptor.addProperty("model", "ic2:resource/rubber_wood_" + fill);
                descriptor.addProperty("y", switch (direction) { case "east" -> 90; case "south" -> 180; case "west" -> 270; default -> 0; });
                stateMap.add(fill + "_" + direction, descriptor);
            }
        }
        JsonObject variants = new JsonObject(); variants.add("state", stateMap);
        JsonObject original = new JsonObject(); original.add("variants", variants);
        JsonObject output = IC2RuntimeResourceCompiler.compileRubberWood(original).getAsJsonObject("variants");
        assertEquals(11, output.size());
        assertTrue(output.has("axis=y,resin=plain"));
        assertEquals("ic2:block/resource/rubber_wood_wet", output.getAsJsonObject("resin=wet_east").get("model").getAsString());
        assertEquals(90, output.getAsJsonObject("resin=wet_east").get("y").getAsInt());
        assertEquals(270, output.getAsJsonObject("resin=dry_west").get("y").getAsInt());
    }

    @Test
    void normalizesVanillaLegacyTextureIds() {
        assertEquals("minecraft:block/white_wool",
                IC2RuntimeResourceCompiler.normalizeLegacyTextureId("blocks/wool_colored_white"));
        assertEquals("minecraft:block/white_wool",
                IC2RuntimeResourceCompiler.normalizeLegacyTextureId("minecraft:blocks/wool_colored_white"));
        assertEquals("minecraft:block/water_still",
                IC2RuntimeResourceCompiler.normalizeLegacyTextureId("minecraft:blocks/water_still"));
        assertEquals("minecraft:block/cauldron_side",
                IC2RuntimeResourceCompiler.normalizeLegacyTextureId("blocks/cauldron_side"));
    }

    @Test
    void repairsSheetTexturesWithoutChangingModelParents() {
        Map<String, byte[]> output = new LinkedHashMap<>();
        output.put("models/item/resource/water_sheet.json", """
                {"parent":"ic2:item/default","textures":{"layer0":"minecraft:blocks/water_still"}}
                """.getBytes(StandardCharsets.UTF_8));
        output.put("models/item/resource/lava_sheet.json", """
                {"parent":"ic2:item/default","textures":{"layer0":"minecraft:blocks/lava_still"}}
                """.getBytes(StandardCharsets.UTF_8));
        output.put("models/block/wool_sheet.json", """
                {"parent":"ic2:block/sheet_base","textures":{"texture":"blocks/wool_colored_white"}}
                """.getBytes(StandardCharsets.UTF_8));
        output.put("models/block/sheet_base.json", """
                {"textures":{"particle":"#texture"},"elements":[{"from":[0,0,0],"to":[16,2,16]}]}
                """.getBytes(StandardCharsets.UTF_8));
        byte[] originalGeometry = output.get("models/block/sheet_base.json");
        IC2RuntimeResourceCompiler.normalizeLegacyModelTextures(output);
        for (String liquid : java.util.List.of("water", "lava")) {
            JsonObject sheet = JsonParser.parseString(new String(
                    output.get("models/item/resource/" + liquid + "_sheet.json"), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("minecraft:block/" + liquid + "_flow",
                    sheet.getAsJsonObject("textures").get("layer0").getAsString());
            assertEquals("ic2:item/default", sheet.get("parent").getAsString());
            assertFalse(sheet.has("elements"));
        }
        JsonObject wool = JsonParser.parseString(new String(
                output.get("models/block/wool_sheet.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        assertEquals("minecraft:block/white_wool", wool.getAsJsonObject("textures").get("texture").getAsString());
        assertEquals("ic2:block/sheet_base", wool.get("parent").getAsString());
        org.junit.jupiter.api.Assertions.assertArrayEquals(originalGeometry, output.get("models/block/sheet_base.json"));
    }

    @Test
    void tintsOnlyTheWaterSheetLayer() {
        assertEquals(0xFF3F76E4, OriginalVisualColors.miscResource("water_sheet", 0));
        assertEquals(OriginalVisualColors.WHITE, OriginalVisualColors.miscResource("water_sheet", 1));
        assertEquals(OriginalVisualColors.WHITE, OriginalVisualColors.miscResource("lava_sheet", 0));
        assertEquals(OriginalVisualColors.WHITE, OriginalVisualColors.miscResource("iridium_ore", 0));
        assertEquals(OriginalVisualColors.WHITE, OriginalVisualColors.miscResource(null, 0));
    }

    @Test
    void leavesModernAndVariableTextureIdsUntouched() {
        assertEquals("minecraft:block/stone",
                IC2RuntimeResourceCompiler.normalizeLegacyTextureId("minecraft:block/stone"));
        assertEquals("#layer0", IC2RuntimeResourceCompiler.normalizeLegacyTextureId("#layer0"));
    }
}
