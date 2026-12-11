package com.shipovskijkorp.ic2modernadapter.recipe;


import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.reactor.ReactorStacks;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntFunction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Loader-neutral matching/result logic for recipes compiled from IC2's original ini files.
 *
 * <p>The version-specific recipe classes only adapt Minecraft's changing Recipe API. Native item matching, OreDictionary compatibility, shaped mirroring, tool remainders and the deliberate
 * vanilla-copper substitution live here so Forge, NeoForge and Fabric behave identically.</p>
 */
public final class LegacyRecipeRuntime {

    public static boolean matchesCrafting(
            LegacyRecipeDefinition definition,
            int gridWidth,
            int gridHeight,
            IntFunction<ItemStack> slot) {
        return switch (definition.kind()) {
            case SHAPED -> matchesShaped(definition, gridWidth, gridHeight, slot);
            case SHAPELESS -> matchesShapeless(definition, gridWidth * gridHeight, slot);
            case FILLER -> matchesFiller(definition, gridWidth * gridHeight, slot);
            case SMELTING -> false;
        };
    }

    public static ItemStack assembleCrafting(
            LegacyRecipeDefinition definition,
            int gridSize,
            IntFunction<ItemStack> slot) {
        if (definition.kind() == LegacyRecipeDefinition.Kind.FILLER) {
            ItemStack target = findFillerTarget(definition, gridSize, slot);
            if (target.isEmpty()) {
                return ItemStack.EMPTY;
            }
            int fillers = countFillerMaterials(definition, gridSize, slot);
            if (fillers <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack result = target.copy();
            result.setCount(1);
            var reactorComponent = com.shipovskijkorp.ic2modernadapter.reactor.ReactorStacks.spec(result);
            if (reactorComponent != null && reactorComponent.kind() == com.shipovskijkorp.ic2modernadapter.reactor.ReactorComponent.Kind.CONDENSATOR) {
                long repaired = (long) definition.fillerAmount() * fillers;
                int damage = com.shipovskijkorp.ic2modernadapter.reactor.ReactorStacks.damage(result);
                com.shipovskijkorp.ic2modernadapter.reactor.ReactorStacks.setDamage(result, (int)Math.max(0L, damage - repaired));
            } else if (result.isDamageableItem()) {
                long repaired = (long) definition.fillerAmount() * fillers;
                int newDamage = (int) Math.max(0L, (long) result.getDamageValue() - repaired);
                result.setDamageValue(newDamage);
            }
            return result;
        }
        ItemStack result = createResult(definition.output(), definition.outputCount());
        // AdvRecipe/AdvShapelessRecipe sum charge from one consumed item per occupied slot.
        if (EuItemManager.electric(result) != null && result.getCount() == 1) {
            long remaining = EuItemManager.capacity(result);
            for (int i = 0; i < gridSize && remaining > 0; i++) {
                remaining -= EuItemManager.charge(result, Math.min(remaining, EuItemManager.stored(slot.apply(i))),
                        Integer.MAX_VALUE, true, false);
            }
        }
        return result;
    }

    public static boolean matchesSmelting(
            LegacyRecipeDefinition definition, ItemStack input) {
        return definition.kind() == LegacyRecipeDefinition.Kind.SMELTING
                && !input.isEmpty()
                && matchesIngredient(definition.ingredients().get(0), input);
    }

    public static ItemStack createResult(
            String normalizedToken, int count) {
        ItemStack result;
        if (normalizedToken.startsWith("damage:")) {
            DamageToken damage = parseDamageToken(normalizedToken);
            result = stackForItemId(damage.itemId());
            if (!result.isEmpty()) {
                if (com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel.isPack(result)) {
                    // The original empty craft output uses metadata 27, not 27 points of armor wear.
                    com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel.set(result, com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackRules.fuelForRecipeDamage(damage.damage()));
                } else if (result.getItem() instanceof com.shipovskijkorp.ic2modernadapter.content.item.armor.FoamPackItem) {
                    int capacity = com.shipovskijkorp.ic2modernadapter.content.item.FoamRules.PACK_CAPACITY;
                    int amount = damage.damage() >= 26 ? 0 : (26 - Math.max(1, damage.damage())) * capacity / 25;
                    com.shipovskijkorp.ic2modernadapter.content.item.FoamCharge.set(result, amount);
                } else ReactorStacks.setRecipeDamage(result, damage.damage());
            }
        } else if (normalizedToken.startsWith("item:")) {
            result = stackForItemId(normalizedToken.substring("item:".length()));
        } else {
            throw new IllegalArgumentException("Unsupported IC2 recipe output token: " + normalizedToken);
        }
        if (result.isEmpty()) {
            throw new IllegalStateException("IC2 recipe output resolved to an empty stack: " + normalizedToken);
        }
        result.setCount(count);
        return result;
    }

    /** Returns a display/recipe-book approximation. Runtime matching remains exact. */
    public static Ingredient representativeIngredient(String token) {
        List<ItemStack> representatives = new ArrayList<>();
        for (String alternative : splitAlternatives(token)) {
            ItemStack representative = representativeStack(alternative);
            if (!representative.isEmpty()) {
                representatives.add(representative);
            }
        }
        return representatives.isEmpty() ? Ingredient.EMPTY : Ingredient.of(representatives.stream());
    }

    public static NonNullList<Ingredient> representativeCraftingIngredients(
            LegacyRecipeDefinition definition) {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        if (definition.kind() == LegacyRecipeDefinition.Kind.SHAPED) {
            for (String token : definition.ingredients()) {
                ingredients.add(token.isEmpty() ? Ingredient.EMPTY : representativeIngredient(token));
            }
        } else if (definition.kind() == LegacyRecipeDefinition.Kind.SHAPELESS) {
            for (String token : definition.ingredients()) {
                ingredients.add(representativeIngredient(token));
            }
        } else if (definition.kind() == LegacyRecipeDefinition.Kind.FILLER) {
            ingredients.add(representativeIngredient(definition.output()));
            ingredients.add(representativeIngredient(definition.ingredients().get(0)));
        }
        return ingredients;
    }

    public static NonNullList<ItemStack> craftingRemainders(
            LegacyRecipeDefinition definition,
            int size,
            IntFunction<ItemStack> slot) {
        NonNullList<ItemStack> result = NonNullList.withSize(size, ItemStack.EMPTY);
        if (definition.consuming()) {
            return result;
        }
        for (int index = 0; index < size; index++) {
            ItemStack input = slot.apply(index);
            if (input == null || input.isEmpty()) {
                continue;
            }
            result.set(index, craftingRemainder(input));
        }
        return result;
    }

    /** IC2 crafting tools are container items: each craft damages them instead of consuming them. */
    public static ItemStack craftingRemainder(ItemStack input) {
        String id = itemId(input);
        if ("ic2ma:cutter".equals(id) || "ic2ma:forge_hammer".equals(id)) {
            return damagedCopy(input, 1);
        }
        if ("minecraft:water_bucket".equals(id)
                || "minecraft:lava_bucket".equals(id)
                || "minecraft:milk_bucket".equals(id)) {
            return stackForItemId("minecraft:bucket");
        }
        if (input.getItem() instanceof com.shipovskijkorp.ic2modernadapter.content.item.FoamSprayerItem
                && com.shipovskijkorp.ic2modernadapter.content.item.FoamCharge.get(input) > 0) {
            ItemStack empty = input.copyWithCount(1);
            com.shipovskijkorp.ic2modernadapter.content.item.FoamCharge.set(empty, 0);
            return empty;
        }
        String path = com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.itemPath(input);
        if (com.shipovskijkorp.ic2modernadapter.content.NativeContent.inGroup(path,
                com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.FLUID_CELL)
                && !com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData.read(input).isEmpty()) {
            return com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData.withContents(input, net.minecraft.world.level.material.Fluids.EMPTY, 0);
        }
        return ItemStack.EMPTY;
    }

    /**
     * Damages a one-count copy and returns empty when the final use breaks the tool. The registered
     * cutter/hammer max damage equals their original 60/80 use counts.
     */
    public static ItemStack damagedCopy(ItemStack input, int damage) {
        ItemStack copy = input.copy();
        copy.setCount(1);
        if (!copy.isDamageableItem() || damage <= 0) {
            return copy;
        }
        int next = copy.getDamageValue() + damage;
        if (next >= copy.getMaxDamage()) {
            return ItemStack.EMPTY;
        }
        copy.setDamageValue(next);
        return copy;
    }

    public static boolean matchesIngredient(String token, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        for (String alternative : splitAlternatives(token)) {
            if (matchesSingle(alternative, stack)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesShaped(
            LegacyRecipeDefinition definition,
            int gridWidth,
            int gridHeight,
            IntFunction<ItemStack> slot) {
        if (definition.width() > gridWidth || definition.height() > gridHeight) {
            return false;
        }
        for (int offsetY = 0; offsetY <= gridHeight - definition.height(); offsetY++) {
            for (int offsetX = 0; offsetX <= gridWidth - definition.width(); offsetX++) {
                if (matchesShapedAt(definition, gridWidth, gridHeight, slot, offsetX, offsetY, false)
                        || matchesShapedAt(definition, gridWidth, gridHeight, slot, offsetX, offsetY, true)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean matchesShapedAt(
            LegacyRecipeDefinition definition,
            int gridWidth,
            int gridHeight,
            IntFunction<ItemStack> slot,
            int offsetX,
            int offsetY,
            boolean mirrored) {
        for (int y = 0; y < gridHeight; y++) {
            for (int x = 0; x < gridWidth; x++) {
                String requested = "";
                int patternX = x - offsetX;
                int patternY = y - offsetY;
                if (patternX >= 0 && patternY >= 0
                        && patternX < definition.width() && patternY < definition.height()) {
                    int sourceX = mirrored ? definition.width() - patternX - 1 : patternX;
                    requested = definition.ingredients().get(patternY * definition.width() + sourceX);
                }
                ItemStack offered = slot.apply(y * gridWidth + x);
                if (requested.isEmpty()) {
                    if (offered != null && !offered.isEmpty()) {
                        return false;
                    }
                } else if (!matchesIngredient(requested, offered)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean matchesShapeless(
            LegacyRecipeDefinition definition,
            int gridSize,
            IntFunction<ItemStack> slot) {
        List<String> unmatched = new ArrayList<>(definition.ingredients());
        for (int index = 0; index < gridSize; index++) {
            ItemStack offered = slot.apply(index);
            if (offered == null || offered.isEmpty()) {
                continue;
            }
            int match = -1;
            for (int ingredient = 0; ingredient < unmatched.size(); ingredient++) {
                if (matchesIngredient(unmatched.get(ingredient), offered)) {
                    match = ingredient;
                    break;
                }
            }
            if (match < 0) {
                return false;
            }
            unmatched.remove(match);
        }
        return unmatched.isEmpty();
    }

    private static boolean matchesFiller(
            LegacyRecipeDefinition definition,
            int gridSize,
            IntFunction<ItemStack> slot) {
        return !findFillerTarget(definition, gridSize, slot).isEmpty()
                && countFillerMaterials(definition, gridSize, slot) > 0
                && fillerGridContainsOnlyKnownInputs(definition, gridSize, slot);
    }

    private static ItemStack findFillerTarget(
            LegacyRecipeDefinition definition,
            int gridSize,
            IntFunction<ItemStack> slot) {
        ItemStack target = ItemStack.EMPTY;
        for (int index = 0; index < gridSize; index++) {
            ItemStack offered = slot.apply(index);
            if (offered == null || offered.isEmpty()) {
                continue;
            }
            if (matchesIngredient(definition.output(), offered)) {
                if (!target.isEmpty()) {
                    return ItemStack.EMPTY;
                }
                target = offered;
            }
        }
        return target;
    }

    private static int countFillerMaterials(
            LegacyRecipeDefinition definition,
            int gridSize,
            IntFunction<ItemStack> slot) {
        int fillers = 0;
        for (int index = 0; index < gridSize; index++) {
            ItemStack offered = slot.apply(index);
            if (offered == null || offered.isEmpty() || matchesIngredient(definition.output(), offered)) {
                continue;
            }
            if (matchesAny(definition.ingredients(), offered)) {
                fillers++;
            }
        }
        return fillers;
    }

    private static boolean fillerGridContainsOnlyKnownInputs(
            LegacyRecipeDefinition definition,
            int gridSize,
            IntFunction<ItemStack> slot) {
        for (int index = 0; index < gridSize; index++) {
            ItemStack offered = slot.apply(index);
            if (offered == null || offered.isEmpty()) {
                continue;
            }
            if (!matchesIngredient(definition.output(), offered)
                    && !matchesAny(definition.ingredients(), offered)) {
                return false;
            }
        }
        return true;
    }

    private static boolean matchesAny(List<String> ingredients, ItemStack stack) {
        for (String ingredient : ingredients) {
            if (matchesIngredient(ingredient, stack)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesSingle(String token, ItemStack stack) {
        if (token.startsWith("item:")) {
            return token.substring("item:".length()).equals(itemId(stack));
        }
        if (token.startsWith("damage:")) {
            DamageToken damage = parseDamageToken(token);
            if (stack.getItem() instanceof com.shipovskijkorp.ic2modernadapter.content.item.armor.FoamPackItem) {
                int amount = com.shipovskijkorp.ic2modernadapter.content.item.FoamCharge.get(stack);
                int actual = amount == 0 ? 27 : 26 - (25 * amount / com.shipovskijkorp.ic2modernadapter.content.item.FoamRules.PACK_CAPACITY);
                return damage.itemId().equals(itemId(stack)) && actual == damage.damage();
            }
            return damage.itemId().equals(itemId(stack)) && (com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel.isPack(stack)
                    ? com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel.legacyDamage(stack) : ReactorStacks.recipeDamage(stack)) == damage.damage();
        }
        if (token.startsWith("tag:")) {
            return matchesTag(stack, token.substring("tag:".length()));
        }
        if (token.startsWith("ore:")) {
            return matchesOre(token.substring("ore:".length()), stack);
        }
        if (token.startsWith("fluid:")) {
            return matchesFluid(token.substring("fluid:".length()), stack);
        }
        return false;
    }

    private static boolean matchesOre(String ore, ItemStack stack) {
        return switch (ore) {
            case "blockBronze" -> matchesItemOrCommonTag(stack, "ic2ma:bronze_block", "storage_blocks/bronze");
            case "blockSteel" -> matchesItemOrCommonTag(stack, "ic2ma:steel_block", "storage_blocks/steel");
            case "chestWood" -> matchesIdOrTags(stack,
                    List.of("minecraft:chest", "minecraft:trapped_chest"),
                    List.of("forge:chests/wooden", "c:chests/wooden"));
            case "circuitAdvanced" -> matchesItemId(stack, "ic2ma:advanced_electronic_circuit");
            case "circuitBasic" -> matchesItemId(stack, "ic2ma:electronic_circuit");
            case "craftingToolForgeHammer" -> "ic2ma:forge_hammer".equals(itemId(stack));
            case "craftingToolWireCutter" -> "ic2ma:cutter".equals(itemId(stack));
            case "crushedCopper" -> matchesItemOrCommonTag(stack, "ic2ma:crushed_copper_ore", "crushed_ores/copper");
            case "crushedGold" -> matchesItemOrCommonTag(stack, "ic2ma:crushed_gold_ore", "crushed_ores/gold");
            case "crushedIron" -> matchesItemOrCommonTag(stack, "ic2ma:crushed_iron_ore", "crushed_ores/iron");
            case "crushedLead" -> matchesItemOrCommonTag(stack, "ic2ma:crushed_lead_ore", "crushed_ores/lead");
            case "crushedSilver" -> matchesItemOrCommonTag(stack, "ic2ma:crushed_silver_ore", "crushed_ores/silver");
            case "crushedTin" -> matchesItemOrCommonTag(stack, "ic2ma:crushed_tin_ore", "crushed_ores/tin");
            case "crushedUranium" -> matchesItemOrCommonTag(stack, "ic2ma:crushed_uranium_ore", "crushed_ores/uranium");
            case "dustClay" -> matchesItemOrCommonTag(stack, "ic2ma:clay_dust", "dusts/clay");
            case "itemSlag" -> matchesItemOrCommonTag(stack, "ic2ma:slag", "slag");
            case "crushedPurifiedCopper" -> matchesItemOrCommonTag(stack, "ic2ma:purified_crushed_copper_ore", "purified_ores/copper");
            case "crushedPurifiedGold" -> matchesItemOrCommonTag(stack, "ic2ma:purified_crushed_gold_ore", "purified_ores/gold");
            case "crushedPurifiedIron" -> matchesItemOrCommonTag(stack, "ic2ma:purified_crushed_iron_ore", "purified_ores/iron");
            case "crushedPurifiedLead" -> matchesItemOrCommonTag(stack, "ic2ma:purified_crushed_lead_ore", "purified_ores/lead");
            case "crushedPurifiedSilver" -> matchesItemOrCommonTag(stack, "ic2ma:purified_crushed_silver_ore", "purified_ores/silver");
            case "crushedPurifiedTin" -> matchesItemOrCommonTag(stack, "ic2ma:purified_crushed_tin_ore", "purified_ores/tin");
            case "crushedPurifiedUranium" -> matchesItemOrCommonTag(stack, "ic2ma:purified_crushed_uranium_ore", "purified_ores/uranium");
            case "dustCoal" -> matchesItemOrCommonTag(stack, "ic2ma:coal_dust", "dusts/coal");
            case "dustCopper" -> matchesItemOrCommonTag(stack, "ic2ma:copper_dust", "dusts/copper");
            case "dustDiamond" -> matchesItemOrCommonTag(stack, "ic2ma:diamond_dust", "dusts/diamond");
            case "dustGold" -> matchesItemOrCommonTag(stack, "ic2ma:gold_dust", "dusts/gold");
            case "dustHydratedCoal" -> matchesItemId(stack, "ic2ma:coal_fuel_dust");
            case "dustLapis" -> matchesItemOrCommonTag(stack, "ic2ma:lapis_dust", "dusts/lapis");
            case "dustLead" -> matchesItemOrCommonTag(stack, "ic2ma:lead_dust", "dusts/lead");
            case "dustObsidian" -> matchesItemOrCommonTag(stack, "ic2ma:obsidian_dust", "dusts/obsidian");
            case "dustSiliconDioxide" -> matchesItemId(stack, "ic2ma:silicon_dioxide_dust");
            case "dustSilver" -> matchesItemOrCommonTag(stack, "ic2ma:silver_dust", "dusts/silver");
            case "dustStone" -> matchesItemId(stack, "ic2ma:stone_dust");
            case "dustSulfur" -> matchesItemOrCommonTag(stack, "ic2ma:sulfur_dust", "dusts/sulfur");
            case "dustTin" -> matchesItemOrCommonTag(stack, "ic2ma:tin_dust", "dusts/tin");
            case "dyeBlack" -> matchesDye(stack, "black");
            case "dyeBlue" -> matchesDye(stack, "blue");
            case "dyeBrown" -> matchesDye(stack, "brown");
            case "dyeCyan" -> matchesDye(stack, "cyan");
            case "dyeGray" -> matchesDye(stack, "gray");
            case "dyeGreen" -> matchesDye(stack, "green");
            case "dyeLightBlue" -> matchesDye(stack, "light_blue");
            case "dyeLightGray" -> matchesDye(stack, "light_gray");
            case "dyeLime" -> matchesDye(stack, "lime");
            case "dyeMagenta" -> matchesDye(stack, "magenta");
            case "dyeOrange" -> matchesDye(stack, "orange");
            case "dyePink" -> matchesDye(stack, "pink");
            case "dyePurple" -> matchesDye(stack, "purple");
            case "dyeRed" -> matchesDye(stack, "red");
            case "dyeWhite" -> matchesDye(stack, "white");
            case "dyeYellow" -> matchesDye(stack, "yellow");
            case "gemDiamond" -> matchesIdsOrCommonTag(
                    stack, "minecraft:diamond", "ic2ma:industrial_diamond", "gems/diamond");
            case "gemEmerald" -> "minecraft:emerald".equals(itemId(stack)) || matchesCommonTag(stack, "gems/emerald");
            case "gemIridium" -> matchesItemOrCommonTag(stack, "ic2ma:iridium_ore", "gems/iridium");
            case "ingotBronze" -> matchesItemOrCommonTag(stack, "ic2ma:bronze_ingot", "ingots/bronze");
            case "ingotCopper" -> "minecraft:copper_ingot".equals(itemId(stack));
            case "ingotIron" -> "minecraft:iron_ingot".equals(itemId(stack));
            case "ingotLead" -> matchesItemOrCommonTag(stack, "ic2ma:lead_ingot", "ingots/lead");
            case "ingotPlutonium" -> matchesItemOrCommonTag(stack, "ic2ma:plutonium", "ingots/plutonium");
            case "ingotSilver" -> matchesItemOrCommonTag(stack, "ic2ma:silver_ingot", "ingots/silver");
            case "ingotSteel" -> matchesItemOrCommonTag(stack, "ic2ma:steel_ingot", "ingots/steel");
            case "ingotTin" -> matchesItemOrCommonTag(stack, "ic2ma:tin_ingot", "ingots/tin");
            case "ingotUranium" -> matchesItemOrCommonTag(stack, "ic2ma:uranium_ingot", "ingots/uranium");
            case "itemRubber" -> matchesItemId(stack, "ic2ma:rubber")
                    || matchesCommonTag(stack, "rubber");
            case "woodRubber" -> "ic2ma:rubber_wood".equals(itemId(stack));
            case "logWood" -> matchesTag(stack, "minecraft:logs");
            case "materialScrap" -> matchesItemId(stack, "ic2ma:scrap");
            case "nuggetIridium" -> matchesItemOrCommonTag(stack, "ic2ma:iridium_shard", "nuggets/iridium");
            case "nuggetUranium235" -> matchesItemOrCommonTag(stack, "ic2ma:small_uranium_235", "nuggets/uranium_235");
            case "plankWood" -> matchesTag(stack, "minecraft:planks");
            case "plateBronze" -> matchesItemOrCommonTag(stack, "ic2ma:bronze_plate", "plates/bronze");
            case "plateCopper" -> matchesItemOrCommonTag(stack, "ic2ma:copper_plate", "plates/copper");
            case "oreGold" -> matchesOreBlock(stack, "minecraft", "gold");
            case "oreIron" -> matchesOreBlock(stack, "minecraft", "iron");
            case "oreCopper" -> matchesOreBlock(stack, "minecraft", "copper");
            case "oreTin" -> matchesOreBlock(stack, "ic2ma", "tin");
            case "oreLead" -> matchesOreBlock(stack, "ic2ma", "lead");
            case "oreSilver" -> matchesOreBlock(stack, "ic2ma", "silver");
            case "oreUranium" -> matchesOreBlock(stack, "ic2ma", "uranium");
            case "enderpearl" -> "minecraft:ender_pearl".equals(itemId(stack)) || matchesCommonTag(stack, "ender_pearls");
            case "plateDenseBronze" -> matchesItemId(stack, "ic2ma:dense_bronze_plate");
            case "plateDenseCopper" -> matchesItemId(stack, "ic2ma:dense_copper_plate");
            case "plateDenseGold" -> matchesItemId(stack, "ic2ma:dense_gold_plate");
            case "plateDenseIron" -> matchesItemId(stack, "ic2ma:dense_iron_plate");
            case "plateDenseLapis" -> matchesItemId(stack, "ic2ma:dense_lapis_plate");
            case "plateDenseLead" -> matchesItemId(stack, "ic2ma:dense_lead_plate");
            case "plateDenseObsidian" -> matchesItemId(stack, "ic2ma:dense_obsidian_plate");
            case "plateDenseSteel" -> matchesItemId(stack, "ic2ma:dense_steel_plate");
            case "plateDenseTin" -> matchesItemId(stack, "ic2ma:dense_tin_plate");
            case "plateGold" -> matchesItemOrCommonTag(stack, "ic2ma:gold_plate", "plates/gold");
            case "plateIron" -> matchesItemOrCommonTag(stack, "ic2ma:iron_plate", "plates/iron");
            case "plateObsidian" -> matchesItemOrCommonTag(stack, "ic2ma:obsidian_plate", "plates/obsidian");
            case "plateLapis" -> matchesItemOrCommonTag(stack, "ic2ma:lapis_plate", "plates/lapis");
            case "plateLead" -> matchesItemOrCommonTag(stack, "ic2ma:lead_plate", "plates/lead");
            case "plateSteel" -> matchesItemOrCommonTag(stack, "ic2ma:steel_plate", "plates/steel");
            case "plateTin" -> matchesItemOrCommonTag(stack, "ic2ma:tin_plate", "plates/tin");
            case "stickWood" -> "minecraft:stick".equals(itemId(stack)) || matchesCommonTag(stack, "rods/wooden");
            case "treeLeaves" -> matchesTag(stack, "minecraft:leaves") || "ic2ma:rubber_leaves".equals(itemId(stack));
            case "treeSapling" -> matchesTag(stack, "minecraft:saplings") || "ic2ma:rubber_sapling".equals(itemId(stack));
            default -> false;
        };
    }

    private static boolean matchesFluid(String fluid, ItemStack stack) {
        String id = itemId(stack);
        if (("water".equals(fluid) && "minecraft:water_bucket".equals(id))
                || ("lava".equals(fluid) && "minecraft:lava_bucket".equals(id))
                || ("milk".equals(fluid) && "minecraft:milk_bucket".equals(id))) return true;
        if (id.equals("ic2ma:" + fluid + "_bucket")) return true;

        var contents = com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData.read(stack);
        if (contents.isEmpty() || contents.amountMillibuckets() < 1_000) return false;
        var fluidId = com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData.fluidId(contents.fluid());
        if (fluidId == null) return false;
        if ("water".equals(fluid)) return fluidId.equals(net.minecraft.resources.ResourceLocation.tryParse("minecraft:water"));
        if ("lava".equals(fluid)) return fluidId.equals(net.minecraft.resources.ResourceLocation.tryParse("minecraft:lava"));
        return fluidId.equals(net.minecraft.resources.ResourceLocation.tryParse("ic2ma:" + fluid));
    }


    private static ItemStack representativeStack(String token) {
        if (token.startsWith("item:")) {
            return stackForItemId(token.substring("item:".length()));
        }
        if (token.startsWith("damage:")) {
            try {
                return createResult(token, 1);
            } catch (RuntimeException ignored) {
                return ItemStack.EMPTY;
            }
        }
        if (token.startsWith("ore:")) {
            return representativeOre(token.substring("ore:".length()));
        }
        if (token.startsWith("fluid:")) {
            String fluid = token.substring("fluid:".length());
            if ("water".equals(fluid)) {
                return stackForItemId("minecraft:water_bucket");
            }
            if ("lava".equals(fluid)) {
                return stackForItemId("minecraft:lava_bucket");
            }
            try {
                return stackForItemId("ic2ma:" + fluid + "_fluid_cell");
            } catch (RuntimeException ignored) {
                return ItemStack.EMPTY;
            }
        }
        if (token.startsWith("tag:")) {
            // A representative is only a visual aid. Known vanilla tags used by the reference
            // recipes have deterministic canonical members.
            return switch (token.substring("tag:".length())) {
                case "minecraft:wool" -> stackForItemId("minecraft:white_wool");
                case "minecraft:wool_carpets" -> stackForItemId("minecraft:white_carpet");
                case "minecraft:logs" -> stackForItemId("minecraft:oak_log");
                case "minecraft:planks" -> stackForItemId("minecraft:oak_planks");
                case "minecraft:leaves" -> stackForItemId("minecraft:oak_leaves");
                case "minecraft:saplings" -> stackForItemId("minecraft:oak_sapling");
                default -> ItemStack.EMPTY;
            };
        }
        return ItemStack.EMPTY;
    }

    private static DamageToken parseDamageToken(String token) {
        String value = token.substring("damage:".length());
        int slash = value.lastIndexOf('/');
        if (slash <= 0 || slash == value.length() - 1) {
            throw new IllegalArgumentException("Invalid legacy damage token: " + token);
        }
        try {
            return new DamageToken(value.substring(0, slash), Integer.parseInt(value.substring(slash + 1)));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid legacy damage token: " + token, e);
        }
    }

    private record DamageToken(String itemId, int damage) {
    }

    private static ItemStack representativeOre(String ore) {
        String variant = switch (ore) {
            case "circuitAdvanced" -> "ic2ma:advanced_electronic_circuit";
            case "circuitBasic" -> "ic2ma:electronic_circuit";
            case "blockBronze" -> "ic2ma:bronze_block";
            case "blockSteel" -> "ic2ma:steel_block";
            case "crushedCopper" -> "ic2ma:crushed_copper_ore";
            case "crushedGold" -> "ic2ma:crushed_gold_ore";
            case "crushedIron" -> "ic2ma:crushed_iron_ore";
            case "crushedLead" -> "ic2ma:crushed_lead_ore";
            case "crushedSilver" -> "ic2ma:crushed_silver_ore";
            case "crushedTin" -> "ic2ma:crushed_tin_ore";
            case "crushedUranium" -> "ic2ma:crushed_uranium_ore";
            case "dustClay" -> "ic2ma:clay_dust";
            case "itemSlag" -> "ic2ma:slag";
            case "crushedPurifiedCopper" -> "ic2ma:purified_crushed_copper_ore";
            case "crushedPurifiedGold" -> "ic2ma:purified_crushed_gold_ore";
            case "crushedPurifiedIron" -> "ic2ma:purified_crushed_iron_ore";
            case "crushedPurifiedLead" -> "ic2ma:purified_crushed_lead_ore";
            case "crushedPurifiedSilver" -> "ic2ma:purified_crushed_silver_ore";
            case "crushedPurifiedTin" -> "ic2ma:purified_crushed_tin_ore";
            case "crushedPurifiedUranium" -> "ic2ma:purified_crushed_uranium_ore";
            case "dustCoal" -> "ic2ma:coal_dust";
            case "dustCopper" -> "ic2ma:copper_dust";
            case "dustDiamond" -> "ic2ma:diamond_dust";
            case "dustGold" -> "ic2ma:gold_dust";
            case "dustHydratedCoal" -> "ic2ma:coal_fuel_dust";
            case "dustLapis" -> "ic2ma:lapis_dust";
            case "dustLead" -> "ic2ma:lead_dust";
            case "dustObsidian" -> "ic2ma:obsidian_dust";
            case "dustSiliconDioxide" -> "ic2ma:silicon_dioxide_dust";
            case "dustSilver" -> "ic2ma:silver_dust";
            case "dustStone" -> "ic2ma:stone_dust";
            case "dustSulfur" -> "ic2ma:sulfur_dust";
            case "dustTin" -> "ic2ma:tin_dust";
            case "gemIridium" -> "ic2ma:iridium_ore";
            case "oreTin" -> "ic2ma:tin_ore";
            case "oreLead" -> "ic2ma:lead_ore";
            case "oreUranium" -> "ic2ma:uranium_ore";
            case "ingotBronze" -> "ic2ma:bronze_ingot";
            case "ingotLead" -> "ic2ma:lead_ingot";
            case "ingotPlutonium" -> "ic2ma:plutonium";
            case "ingotSilver" -> "ic2ma:silver_ingot";
            case "ingotSteel" -> "ic2ma:steel_ingot";
            case "ingotTin" -> "ic2ma:tin_ingot";
            case "ingotUranium" -> "ic2ma:uranium_ingot";
            case "itemRubber" -> "ic2ma:rubber";
            case "materialScrap" -> "ic2ma:scrap";
            case "nuggetIridium" -> "ic2ma:iridium_shard";
            case "nuggetUranium235" -> "ic2ma:small_uranium_235";
            case "plateBronze" -> "ic2ma:bronze_plate";
            case "plateCopper" -> "ic2ma:copper_plate";
            case "plateDenseBronze" -> "ic2ma:dense_bronze_plate";
            case "plateDenseCopper" -> "ic2ma:dense_copper_plate";
            case "plateDenseGold" -> "ic2ma:dense_gold_plate";
            case "plateDenseIron" -> "ic2ma:dense_iron_plate";
            case "plateDenseLapis" -> "ic2ma:dense_lapis_plate";
            case "plateDenseLead" -> "ic2ma:dense_lead_plate";
            case "plateDenseObsidian" -> "ic2ma:dense_obsidian_plate";
            case "plateDenseSteel" -> "ic2ma:dense_steel_plate";
            case "plateDenseTin" -> "ic2ma:dense_tin_plate";
            case "plateGold" -> "ic2ma:gold_plate";
            case "plateIron" -> "ic2ma:iron_plate";
            case "plateObsidian" -> "ic2ma:obsidian_plate";
            case "plateLapis" -> "ic2ma:lapis_plate";
            case "plateLead" -> "ic2ma:lead_plate";
            case "plateSteel" -> "ic2ma:steel_plate";
            case "plateTin" -> "ic2ma:tin_plate";
            default -> null;
        };
        if (variant != null) {
            try {
                return stackForItemId(variant);
            } catch (RuntimeException ignored) {
                return ItemStack.EMPTY;
            }
        }
        return switch (ore) {
            case "craftingToolForgeHammer" -> stackForItemId("ic2ma:forge_hammer");
            case "craftingToolWireCutter" -> stackForItemId("ic2ma:cutter");
            case "gemDiamond" -> stackForItemId("minecraft:diamond");
            case "gemEmerald" -> stackForItemId("minecraft:emerald");
            case "oreGold" -> stackForItemId("minecraft:gold_ore");
            case "oreIron" -> stackForItemId("minecraft:iron_ore");
            case "oreCopper" -> stackForItemId("minecraft:copper_ore");
            case "oreSilver" -> stackForItemId("ic2ma:silver_ore");
            case "enderpearl" -> stackForItemId("minecraft:ender_pearl");
            case "ingotCopper" -> stackForItemId("minecraft:copper_ingot");
            case "ingotIron" -> stackForItemId("minecraft:iron_ingot");
            case "woodRubber" -> stackForItemId("ic2ma:rubber_wood");
            case "logWood" -> stackForItemId("minecraft:oak_log");
            case "plankWood" -> stackForItemId("minecraft:oak_planks");
            case "stickWood" -> stackForItemId("minecraft:stick");
            case "treeLeaves" -> stackForItemId("minecraft:oak_leaves");
            case "treeSapling" -> stackForItemId("minecraft:oak_sapling");
            case "chestWood" -> stackForItemId("minecraft:chest");
            default -> {
                if (ore.startsWith("dye")) {
                    String color = camelToSnake(ore.substring("dye".length()));
                    yield stackForItemId("minecraft:" + color + "_dye");
                }
                yield ItemStack.EMPTY;
            }
        };
    }

    private static boolean matchesItemId(ItemStack stack, String key) {
        return key.equals(itemId(stack));
    }

    private static boolean matchesItemOrCommonTag(
            ItemStack stack, String variant, String commonPath) {
        return matchesItemId(stack, variant) || matchesCommonTag(stack, commonPath);
    }

    private static boolean matchesIdsOrCommonTag(
            ItemStack stack, String id, String variant, String commonPath) {
        return id.equals(itemId(stack))
                || matchesItemId(stack, variant)
                || matchesCommonTag(stack, commonPath);
    }

    private static boolean matchesDye(ItemStack stack, String color) {
        return ("minecraft:" + color + "_dye").equals(itemId(stack))
                || matchesTag(stack, "c:dyes/" + color)
                || matchesTag(stack, "forge:dyes/" + color);
    }

    private static boolean matchesOreBlock(ItemStack stack, String namespace, String metal) {
        String id = itemId(stack);
        return id.equals(namespace + ":" + metal + "_ore")
                || id.equals(namespace + ":deepslate_" + metal + "_ore")
                || matchesTag(stack, "ic2ma:ores/" + metal)
                || matchesCommonTag(stack, "ores/" + metal);
    }

    private static boolean matchesCommonTag(ItemStack stack, String path) {
        return matchesTag(stack, "c:" + path) || matchesTag(stack, "forge:" + path);
    }

    private static boolean matchesIdOrTags(ItemStack stack, List<String> ids, List<String> tags) {
        if (matchesAnyId(stack, ids)) {
            return true;
        }
        for (String tag : tags) {
            if (matchesTag(stack, tag)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesAnyId(ItemStack stack, List<String> ids) {
        String id = itemId(stack);
        return ids.contains(id);
    }

    private static boolean matchesTag(ItemStack stack, String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location != null && stack.is(TagKey.create(Registries.ITEM, location));
    }

    private static String itemId(ItemStack stack) {
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return key == null ? "minecraft:air" : key.toString();
    }

    public static ItemStack stackForItemId(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.getOptional(location).orElse(null);
        if (item == null || BuiltInRegistries.ITEM.getKey(item).toString().equals("minecraft:air")
                && !"minecraft:air".equals(id)) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item);
    }

    private static List<String> splitAlternatives(String token) {
        if (token.indexOf('|') < 0) {
            return List.of(token);
        }
        return List.of(token.split("\\|"));
    }


    /** 1.12 wool and carpet block metadata (NOT dye item metadata). */

    private static String camelToSnake(String value) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (Character.isUpperCase(c) && i > 0) {
                out.append('_');
            }
            out.append(Character.toLowerCase(c));
        }
        return out.toString().toLowerCase(Locale.ROOT);
    }

    private LegacyRecipeRuntime() {
    }
}
