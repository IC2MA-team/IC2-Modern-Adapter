package com.shipovskijkorp.ic2modernadapter.resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;

/** Tests use synthetic tables or a separately supplied verified archive; never embed reference content. */
public final class LegacyChestLootChecks {
    private static byte[] utf8(String value) { return value.getBytes(StandardCharsets.UTF_8); }
    private static void require(boolean value) { if (!value) throw new AssertionError("Unexpected conversion result"); }
    private static void rejected(String source) throws Exception {
        try { LegacyChestLootCompiler.convert(utf8(source)); }
        catch (IOException expected) { return; }
        throw new AssertionError("Unsupported table accepted");
    }
    static void synthetic() throws Exception {
        String entry = "{\"type\":\"item\",\"name\":\"ic2:ingot\",\"weight\":3,\"functions\":[{\"function\":\"set_data\",\"data\":2}]}";
        String input = "{\"pools\":[{\"name\":\"ic2\",\"rolls\":2,\"entries\":[" + entry + "]}]}";
        String output = new String(LegacyChestLootCompiler.convert(utf8(input)), StandardCharsets.UTF_8);
        require(output.contains("minecraft:copper_ingot") && output.contains("\"rolls\":2") && output.contains("\"weight\":3"));
        rejected(input.replace("\"data\":2", "\"data\":999"));
        rejected(input.replace("\"weight\":3", "\"weight\":-1"));
        rejected(input.replace("\"weight\":3", "\"weight\":3,\"weight\":4"));
        rejected(input.replace("set_data", "unsupported"));
        rejected(input.replace("\"name\":\"ic2:ingot\"", "\"name\":\"unknown:item\""));
        rejected(input.replace("\"rolls\":2", "\"rolls\":1.5"));
        rejected(input.replace("\"rolls\":2", "\"rolls\":2,\"conditions\":[]"));
        require(LegacyChestLootCompiler.inputs().size() == 12);
        require(!LegacyChestLootCompiler.acceptsOutput("loot_tables/chests/unrelated.json"));
        require(!RuntimeResourceManifest.acceptsInput(RuntimePackDomain.CLIENT, "loot_tables/chests/spawn_bonus_chest.json"));
    }
    static void reference(Path path) throws Exception {
        try (var archive = OriginalIc2Archive.open(path, RuntimePackDomain.SERVER_DATA)) {
            var old = LegacyChestLootCompiler.compile(archive, false);
            var modern = LegacyChestLootCompiler.compile(archive, true);
            require(old.size() == 12 && modern.size() == 12);
            for (var entry : new TreeMap<>(old).entrySet()) {
                byte[] converted = entry.getValue();
                ArchiveResourceValidation.validate(entry.getKey(), converted);
                require(java.util.Arrays.equals(converted, modern.get(entry.getKey().replace("loot_tables/", "loot_table/"))));
                // Print only hashes, never transformed original data.
                System.out.println(entry.getKey() + "\t" + HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(converted)));
            }
        }
    }
    public static void main(String[] args) throws Exception {
        synthetic();
        System.out.println("PASS: bounded loot conversion and invalid input rejection");
        if (args.length > 0) reference(Path.of(args[0]));
    }
}
