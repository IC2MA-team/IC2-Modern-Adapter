package com.shipovskijkorp.ic2modernadapter.resource;

import com.shipovskijkorp.ic2modernadapter.machine.LegacyMachineRecipeCompiler;
import com.shipovskijkorp.ic2modernadapter.machine.LegacyMachineRecipeRegistry;
import com.shipovskijkorp.ic2modernadapter.recipe.LegacyRecipeCompiler;
import com.shipovskijkorp.ic2modernadapter.recipe.RecipeLoadTracker;
import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Server data preparation does not invoke the client resource compiler. */
final class RuntimeRecipeImport {
    record Prepared(LegacyRecipeCompiler.Result workstation, LegacyMachineRecipeCompiler.Result machines) {}

    static CompiledIc2ResourcePack compile(Path gameDirectory, boolean singularRecipes) throws IOException {
        try (OriginalIc2Archive archive = OriginalIc2Locator.open(gameDirectory, RuntimePackDomain.SERVER_DATA)) {
            var prepared = RecipeLoadTracker.prepare(() -> new Prepared(
                    LegacyRecipeCompiler.compile(archive), LegacyMachineRecipeCompiler.compile(archive)));
            // Publish only the directory used by this target. The neutral recipe compiler remains unchanged.
            String prefix = singularRecipes ? "recipe/" : "recipes/";
            Map<String, byte[]> resources = new LinkedHashMap<>();
            prepared.value().workstation().resources().forEach((path, bytes) -> {
                if (path.startsWith(prefix)) resources.put(path, bytes);
            });
            if (resources.size() != prepared.value().workstation().recipes()) {
                throw new IOException("Incomplete target-specific runtime recipe pack");
            }
            resources.putAll(LegacyChestLootCompiler.compile(archive, singularRecipes));
            CompiledIc2ResourcePack pack = new CompiledIc2ResourcePack(archive.path(), RuntimePackDomain.SERVER_DATA, resources);
            LegacyMachineRecipeRegistry.replaceAll(prepared.value().machines().byMachine());
            RecipeLoadTracker.publish(prepared.files());
            return pack;
        }
    }

    private RuntimeRecipeImport() {}
}
