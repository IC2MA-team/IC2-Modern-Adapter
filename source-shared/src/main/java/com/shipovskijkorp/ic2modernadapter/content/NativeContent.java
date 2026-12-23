package com.shipovskijkorp.ic2modernadapter.content;

import java.util.*;

/** Authoritative IC2MA registry catalogue. No archive IDs, metadata or manifest dependency. */
public final class NativeContent {
    public static final String NAMESPACE = "ic2ma";
    public enum Group { CABLE, COVER, DYNAMITE, FLUID, FLUID_CELL, FOAM, FOAM_WALL, IRON_FENCE, MACHINE, MATERIAL, MINING_PIPE, NUCLEAR_MATERIAL, PAINTER, PLAIN, REINFORCED_DOOR, REINFORCED_GLASS, RESOURCE_BLOCK, RUBBER_LEAVES, RUBBER_SAPLING, RUBBER_WOOD, SCAFFOLD, SHEET, TRANSPORT_PIPE, UPGRADE }
    public record Entry(String id, Group group, boolean block, boolean item) {}
    private static final Map<String, Entry> ENTRIES = new LinkedHashMap<>();
    static {
        add(Group.MACHINE, true, true,
                "itnt", "nuke", "generator", "geo_generator", "kinetic_generator", "rt_generator",
                "semifluid_generator", "solar_generator", "stirling_generator", "water_generator", "wind_generator", "electric_heat_generator",
                "fluid_heat_generator", "rt_heat_generator", "solid_heat_generator", "electric_kinetic_generator", "manual_kinetic_generator", "steam_kinetic_generator",
                "stirling_kinetic_generator", "water_kinetic_generator", "wind_kinetic_generator", "nuclear_reactor", "reactor_access_hatch", "reactor_chamber",
                "reactor_fluid_port", "reactor_redstone_port", "condenser", "fluid_bottler", "fluid_distributor", "fluid_regulator",
                "liquid_heat_exchanger", "pump", "solar_distiller", "steam_generator", "item_buffer", "luminator",
                "magnetizer", "sorting_machine", "teleporter", "terraformer", "tesla_coil", "canner",
                "compressor", "electric_furnace", "extractor", "iron_furnace", "macerator", "recycler",
                "solid_canner", "blast_furnace", "block_cutter", "centrifuge", "fermenter", "induction_furnace",
                "metal_former", "ore_washing_plant", "advanced_miner", "crop_harvester", "cropmatron", "miner",
                "mass_fabricator", "uu_assembly_bench", "matter_generator", "pattern_storage", "replicator", "matter_scanner",
                "energy_o_mat", "personal_chest", "trade_o_mat", "trading_terminal", "chargepad_batbox", "chargepad_cesu",
                "chargepad_mfe", "chargepad_mfsu", "batbox", "cesu", "mfe", "mfsu",
                "electrolyzer", "lv_transformer", "mv_transformer", "hv_transformer", "ev_transformer", "tank",
                "chunk_loader", "item_buffer_2", "creative_generator", "steam_repressurizer", "weighted_fluid_distributor", "weighted_item_distributor",
                "rci_rsh", "rci_lzh", "industrial_workbench", "batch_crafter", "coke_kiln", "coke_kiln_hatch",
                "coke_kiln_grate", "wooden_storage_box", "iron_storage_box", "bronze_storage_box", "steel_storage_box", "iridium_storage_box",
                "bronze_tank", "iron_tank", "steel_tank", "iridium_tank");
        add(Group.RESOURCE_BLOCK, true, true,
                "lead_ore", "tin_ore", "uranium_ore", "bronze_block", "lead_block", "steel_block",
                "tin_block", "uranium_block", "reinforced_stone", "machine_casing", "advanced_machine_casing", "reactor_vessel",
                "silver_block", "silver_ore");
        add(Group.RUBBER_LEAVES, true, true,
                "rubber_leaves");
        add(Group.RUBBER_WOOD, true, true,
                "rubber_wood");
        add(Group.RUBBER_SAPLING, true, true,
                "rubber_sapling");
        add(Group.SCAFFOLD, true, true,
                "wood_scaffold", "reinforced_wood_scaffold", "iron_scaffold", "reinforced_iron_scaffold");
        add(Group.FOAM, true, true,
                "foam", "reinforced_foam");
        add(Group.IRON_FENCE, true, true,
                "iron_fence");
        add(Group.SHEET, true, true,
                "resin_sheet", "rubber_sheet", "wool_sheet");
        add(Group.REINFORCED_GLASS, true, true,
                "reinforced_glass");
        add(Group.FOAM_WALL, true, true,
                "black_construction_foam_wall", "blue_construction_foam_wall", "brown_construction_foam_wall", "cyan_construction_foam_wall", "gray_construction_foam_wall", "green_construction_foam_wall",
                "light_blue_construction_foam_wall", "light_gray_construction_foam_wall", "lime_construction_foam_wall", "magenta_construction_foam_wall", "orange_construction_foam_wall", "pink_construction_foam_wall",
                "purple_construction_foam_wall", "red_construction_foam_wall", "white_construction_foam_wall", "yellow_construction_foam_wall");
        add(Group.MINING_PIPE, true, true,
                "mining_pipe", "mining_pipe_tip");
        add(Group.REINFORCED_DOOR, true, true,
                "reinforced_door");
        add(Group.DYNAMITE, true, true,
                "dynamite");
        add(Group.PLAIN, true, true,
                "refractory_bricks");
        add(Group.PLAIN, true, false, "crop");
        add(Group.FLUID, true, false,
                "uu_matter", "construction_foam", "coolant", "creosote", "hot_coolant", "pahoehoe_lava",
                "biomass", "biogas", "distilled_water", "superheated_steam", "steam", "hot_water",
                "weed_ex", "air", "hydrogen", "oxygen", "heavy_water", "milk");
        add(Group.PLAIN, false, true,
                "broken_rubber_boat", "rubber_boat", "carbon_boat", "electric_boat", "crushed_copper_ore", "crushed_gold_ore",
                "crushed_iron_ore", "crushed_lead_ore", "crushed_silver_ore", "crushed_tin_ore", "crushed_uranium_ore", "purified_crushed_copper_ore",
                "purified_crushed_gold_ore", "purified_crushed_iron_ore", "purified_crushed_lead_ore", "purified_crushed_silver_ore", "purified_crushed_tin_ore", "purified_crushed_uranium_ore",
                "bronze_dust", "clay_dust", "coal_dust", "coal_fuel_dust", "copper_dust", "diamond_dust",
                "energium_dust", "gold_dust", "iron_dust", "lapis_dust", "lead_dust", "lithium_dust",
                "obsidian_dust", "silicon_dioxide_dust", "silver_dust", "stone_dust", "sulfur_dust", "tin_dust",
                "small_bronze_dust", "small_copper_dust", "small_gold_dust", "small_iron_dust", "small_lapis_dust", "small_lead_dust",
                "small_lithium_dust", "small_obsidian_dust", "small_silver_dust", "small_sulfur_dust", "small_tin_dust", "tin_hydrated_dust",
                "netherrack_dust", "ender_pearl_dust", "ender_eye_dust", "milk_dust", "emerald_dust", "small_emerald_dust",
                "small_diamond_dust", "alloy_ingot", "bronze_ingot", "lead_ingot", "silver_ingot", "steel_ingot",
                "tin_ingot", "refined_iron_ingot", "uranium_ingot", "bronze_plate", "copper_plate", "gold_plate",
                "iron_plate", "lapis_plate", "lead_plate", "obsidian_plate", "steel_plate", "tin_plate",
                "dense_bronze_plate", "dense_copper_plate", "dense_gold_plate", "dense_iron_plate", "dense_lapis_plate", "dense_lead_plate",
                "dense_obsidian_plate", "dense_steel_plate", "dense_tin_plate", "bronze_casing", "copper_casing", "gold_casing",
                "iron_casing", "lead_casing", "steel_casing", "tin_casing", "iron_block_cutting_blade", "steel_block_cutting_blade",
                "diamond_block_cutting_blade", "rubber", "electronic_circuit", "advanced_electronic_circuit", "mixed_metal_ingot", "iridium_plate",
                "coil", "electric_motor", "heat_conductor", "copper_boiler", "empty_fuel_rod", "tin_can",
                "small_power_unit", "power_unit", "carbon_fibre", "carbon_mesh", "carbon_plate", "coal_ball",
                "coal_block", "coal_chunk", "industrial_diamond", "plant_ball", "compressed_plants", "bio_chaff",
                "compressed_hydrated_coal", "scrap", "scrap_box", "cf_powder", "pellet", "raw_crystal_memory",
                "iron_shaft", "steel_shaft", "wood_rotor_blade", "iron_rotor_blade", "steel_rotor_blade", "carbon_rotor_blade",
                "steam_turbine_blade", "steam_turbine", "jetpack_attachment_plate", "coin", "empty_fuel_can", "bronze_rotor_blade",
                "bronze_shaft", "crystal_memory", "mfsu_upgrade_kit", "coffee_beans", "coffee_powder", "fertilizer",
                "grin_powder", "hops", "weed", "milk_wart", "oil_berry", "bobs_yer_uncle_ranks_berry",
                "terra_wart", "re_battery", "advanced_re_battery", "energy_crystal", "lapotron_crystal", "single_use_battery",
                "charging_re_battery", "advanced_charging_re_battery", "charging_energy_crystal", "charging_lapotron_crystal", "heat_storage", "tri_heat_storage",
                "hex_heat_storage", "plating", "heat_plating", "containment_plating", "heat_exchanger", "reactor_heat_exchanger",
                "component_heat_exchanger", "advanced_heat_exchanger", "heat_vent", "reactor_heat_vent", "overclocked_heat_vent", "component_heat_vent",
                "advanced_heat_vent", "neutron_reflector", "thick_neutron_reflector", "iridium_reflector", "rsh_condensator", "lzh_condensator",
                "heatpack", "uranium_fuel_rod", "dual_uranium_fuel_rod", "quad_uranium_fuel_rod", "mox_fuel_rod", "dual_mox_fuel_rod",
                "quad_mox_fuel_rod", "lithium_fuel_rod", "depleted_isotope_fuel_rod", "blank_terraformer_blueprint", "chilling_terraformer_blueprint", "cultivation_terraformer_blueprint",
                "desertification_terraformer_blueprint", "flatification_terraformer_blueprint", "irrigation_terraformer_blueprint", "mushroom_terraformer_blueprint", "bronze_axe", "bronze_hoe",
                "bronze_pickaxe", "bronze_shovel", "bronze_sword", "containment_box", "cutter", "debug_item",
                "foam_sprayer", "forge_hammer", "frequency_transmitter", "meter", "remote", "tool_box",
                "treetap", "wrench", "wrench_new", "crowbar", "barrel", "booze_mug",
                "mug", "cold_coffee_mug", "dark_coffee_mug", "coffee_mug", "crop_stick", "cropnalyzer",
                "crop_seed_bag", "weeding_trowel", "advanced_scanner", "chainsaw", "diamond_drill", "drill",
                "electric_hoe", "electric_treetap", "electric_wrench", "iridium_drill", "mining_laser", "nano_saber",
                "obscurator", "scanner", "wind_meter", "empty_cell", "water_cell", "lava_cell",
                "air_cell", "electrolyzed_water_cell", "biofuel_cell", "coalfuel_cell", "bio_cell", "hydrated_coal_cell",
                "weed_ex_cell", "hydration_cell", "advanced_batpack", "alloy_chestplate", "batpack", "bronze_boots",
                "bronze_chestplate", "bronze_helmet", "bronze_leggings", "cf_pack", "energy_pack", "hazmat_chestplate",
                "hazmat_helmet", "hazmat_leggings", "jetpack", "jetpack_electric", "lappack", "nano_boots",
                "nano_chestplate", "nano_helmet", "nano_leggings", "nightvision_goggles", "quantum_boots", "quantum_chestplate",
                "quantum_helmet", "quantum_leggings", "rubber_boots", "solar_helmet", "static_boots", "filled_tin_can",
                "filled_fuel_can", "iodine_tablet", "rotor_wood", "rotor_bronze", "rotor_iron", "rotor_carbon",
                "rotor_steel", "dynamite_sticky", "coke", "tritium_fuel_rod");
        add(Group.NUCLEAR_MATERIAL, false, true,
                "enriched_uranium", "uranium_235", "uranium_238", "plutonium", "mox_fuel", "small_uranium_235",
                "small_uranium_238", "small_plutonium", "uranium_pellet", "mox_pellet", "rtg_pellet", "depleted_uranium_fuel_rod",
                "depleted_dual_uranium_fuel_rod", "depleted_quad_uranium_fuel_rod", "depleted_mox_fuel_rod", "depleted_dual_mox_fuel_rod", "depleted_quad_mox_fuel_rod", "near_depleted_uranium_fuel_rod",
                "re_enriched_uranium_fuel_rod");
        add(Group.MATERIAL, false, true,
                "ashes", "iridium_ore", "iridium_shard", "matter", "resin", "slag",
                "iodine", "water_sheet", "lava_sheet");
        add(Group.PAINTER, false, true,
                "painter", "black_painter", "blue_painter", "brown_painter", "cyan_painter", "gray_painter",
                "green_painter", "light_blue_painter", "light_gray_painter", "lime_painter", "magenta_painter", "orange_painter",
                "pink_painter", "purple_painter", "red_painter", "white_painter", "yellow_painter");
        add(Group.FLUID_CELL, false, true,
                "empty_fluid_cell", "uu_matter_fluid_cell", "construction_foam_fluid_cell", "coolant_fluid_cell", "creosote_fluid_cell", "hot_coolant_fluid_cell",
                "pahoehoe_lava_fluid_cell", "biomass_fluid_cell", "biogas_fluid_cell", "distilled_water_fluid_cell", "superheated_steam_fluid_cell", "steam_fluid_cell",
                "hot_water_fluid_cell", "weed_ex_fluid_cell", "air_fluid_cell", "hydrogen_fluid_cell", "oxygen_fluid_cell", "heavy_water_fluid_cell",
                "milk_fluid_cell", "water_fluid_cell", "lava_fluid_cell", "filled_fluid_cell");
        add(Group.CABLE, true, true,
                "copper_cable", "insulated_copper_cable", "glass_cable", "gold_cable", "insulated_gold_cable", "double_insulated_gold_cable",
                "iron_cable", "insulated_iron_cable", "double_insulated_iron_cable", "triple_insulated_iron_cable", "tin_cable", "insulated_tin_cable",
                "detector_cable", "splitter_cable");
        add(Group.UPGRADE, false, true,
                "overclocker_upgrade", "transformer_upgrade", "energy_storage_upgrade", "redstone_inverter_upgrade", "ejector_upgrade", "advanced_ejector_upgrade",
                "pulling_upgrade", "advanced_pulling_upgrade", "fluid_ejector_upgrade", "fluid_pulling_upgrade", "remote_interface_upgrade");
        add(Group.TRANSPORT_PIPE, false, true,
                "tiny_bronze_pipe", "small_bronze_pipe", "medium_bronze_pipe", "large_bronze_pipe", "tiny_steel_pipe", "small_steel_pipe",
                "medium_steel_pipe", "large_steel_pipe");
        add(Group.COVER, false, true,
                "pump_lv_cover", "pump_mv_cover");
    }
    private static void add(Group group, boolean block, boolean item, String... ids) {
        for (String id : ids) {
            if (ENTRIES.putIfAbsent(id, new Entry(id, group, block, item)) != null)
                throw new IllegalStateException("Duplicate IC2MA ID: " + id);
        }
    }
    public static List<Entry> entries() { return List.copyOf(ENTRIES.values()); }
    public static List<Entry> blocks() { return entries().stream().filter(Entry::block).toList(); }
    public static List<Entry> items() { return entries().stream().filter(Entry::item).toList(); }
    public static List<Entry> group(Group group) { return entries().stream().filter(e -> e.group() == group).toList(); }
    public static Entry get(String id) { return ENTRIES.get(id); }
    public static boolean inGroup(String id, Group group) { Entry e = get(id); return e != null && e.group() == group; }
    public static final List<String> BLOCK_ENTITIES = List.of(
            "barrel", "wall", "itnt", "nuke", "generator",
            "geo_generator", "kinetic_generator", "rt_generator", "semifluid_generator", "solar_generator",
            "stirling_generator", "water_generator", "wind_generator", "electric_heat_generator", "fluid_heat_generator",
            "rt_heat_generator", "solid_heat_generator", "electric_kinetic_generator", "manual_kinetic_generator", "steam_kinetic_generator",
            "stirling_kinetic_generator", "water_kinetic_generator", "wind_kinetic_generator", "nuclear_reactor", "reactor_access_hatch",
            "reactor_chamber", "reactor_fluid_port", "reactor_redstone_port", "condenser", "fluid_bottler",
            "fluid_distributor", "fluid_regulator", "liquid_heat_exchanger", "pump", "solar_distiller",
            "steam_generator", "item_buffer", "luminator", "magnetizer", "sorting_machine",
            "teleporter", "terraformer", "tesla_coil", "canner", "compressor",
            "electric_furnace", "extractor", "iron_furnace", "macerator", "recycler",
            "solid_canner", "blast_furnace", "block_cutter", "centrifuge", "fermenter",
            "induction_furnace", "metal_former", "ore_washing_plant", "advanced_miner", "crop_harvester",
            "cropmatron", "miner", "mass_fabricator", "uu_assembly_bench", "matter_generator",
            "pattern_storage", "replicator", "matter_scanner", "energy_o_mat", "personal_chest",
            "trade_o_mat", "trading_terminal", "cable", "detector_cable", "splitter_cable",
            "chargepad_batbox", "chargepad_cesu", "chargepad_mfe", "chargepad_mfsu", "batbox",
            "cesu", "mfe", "mfsu", "electrolyzer", "lv_transformer",
            "mv_transformer", "hv_transformer", "ev_transformer", "tank", "chunk_loader",
            "item_buffer_2", "creative_generator", "steam_repressurizer", "weighted_fluid_distributor", "weighted_item_distributor",
            "rci_rsh", "rci_lzh", "crop", "industrial_workbench", "batch_crafter",
            "fluid_pipe", "coke_kiln", "coke_kiln_hatch", "coke_kiln_grate", "wooden_storage_box",
            "iron_storage_box", "bronze_storage_box", "steel_storage_box", "iridium_storage_box", "bronze_tank",
            "iron_tank", "steel_tank", "iridium_tank");
    public static final List<String> ENTITIES = List.of(
            "mining_laser", "dynamite", "sticky_dynamite", "itnt", "nuke",
            "carbon_boat", "rubber_boat", "electric_boat", "particle", "fireproof_item");
    public static final List<String> EFFECTS = List.of(
            "radiation");
    public static final List<String> FLUIDS = List.of(
            "uu_matter", "construction_foam", "coolant", "creosote", "hot_coolant",
            "pahoehoe_lava", "biomass", "biogas", "distilled_water", "superheated_steam",
            "steam", "hot_water", "weed_ex", "air", "hydrogen",
            "oxygen", "heavy_water", "milk");
    /**
     * Static native creative allowlist for the original Experimental tab, before In Dev partitioning.
     * Lappack is an intentional IC2MA visibility exception. The two legacy isotope-cycle
     * products (near-depleted and re-enriched rods) are intentionally hidden in IC2MA,
     * even though the reference enum enumerates them. Refined Iron and Refined Uranium
     * are also intentionally hidden. All four items remain registered above.
     * Registration does not imply visibility. Dynamic cells, fluid buckets and ore variants are
     * supplied separately; the original only exposes crop seed bags with actual crop data.
     */
    public static final List<String> CREATIVE_ITEMS = List.of(
            "itnt", "nuke", "generator", "geo_generator", "kinetic_generator",
            "rt_generator", "semifluid_generator", "solar_generator", "stirling_generator", "water_generator",
            "wind_generator", "electric_heat_generator", "fluid_heat_generator", "rt_heat_generator", "solid_heat_generator",
            "electric_kinetic_generator", "manual_kinetic_generator", "steam_kinetic_generator", "stirling_kinetic_generator", "water_kinetic_generator",
            "wind_kinetic_generator", "nuclear_reactor", "reactor_access_hatch", "reactor_chamber", "reactor_fluid_port",
            "reactor_redstone_port", "condenser", "fluid_bottler", "fluid_distributor", "fluid_regulator",
            "liquid_heat_exchanger", "pump", "solar_distiller", "steam_generator", "item_buffer",
            "luminator", "magnetizer", "sorting_machine", "teleporter", "terraformer",
            "tesla_coil", "canner", "compressor", "electric_furnace", "extractor",
            "iron_furnace", "macerator", "recycler", "solid_canner", "blast_furnace",
            "block_cutter", "centrifuge", "fermenter", "induction_furnace", "metal_former",
            "ore_washing_plant", "advanced_miner", "crop_harvester", "cropmatron", "miner",
            "mass_fabricator", "uu_assembly_bench", "matter_generator", "pattern_storage", "replicator",
            "matter_scanner", "energy_o_mat", "personal_chest", "trade_o_mat", "trading_terminal",
            "chargepad_batbox", "chargepad_cesu", "chargepad_mfe", "chargepad_mfsu", "batbox",
            "cesu", "mfe", "mfsu", "electrolyzer", "lv_transformer",
            "mv_transformer", "hv_transformer", "ev_transformer", "tank", "chunk_loader",
            "item_buffer_2", "creative_generator", "steam_repressurizer", "weighted_fluid_distributor", "weighted_item_distributor",
            "rci_rsh", "rci_lzh", "industrial_workbench", "batch_crafter", "coke_kiln",
            "coke_kiln_hatch", "coke_kiln_grate", "wooden_storage_box", "iron_storage_box", "bronze_storage_box",
            "steel_storage_box", "iridium_storage_box", "bronze_tank", "iron_tank", "steel_tank",
            "iridium_tank", "lead_ore", "tin_ore", "uranium_ore", "bronze_block",
            "lead_block", "steel_block", "tin_block", "uranium_block", "reinforced_stone",
            "machine_casing", "advanced_machine_casing", "reactor_vessel", "silver_block", "rubber_leaves",
            "rubber_wood", "rubber_sapling", "wood_scaffold", "reinforced_wood_scaffold", "iron_scaffold",
            "reinforced_iron_scaffold", "iron_fence", "resin_sheet", "rubber_sheet", "wool_sheet",
            "reinforced_glass", "foam", "reinforced_foam", "black_construction_foam_wall", "blue_construction_foam_wall",
            "brown_construction_foam_wall", "cyan_construction_foam_wall", "gray_construction_foam_wall", "green_construction_foam_wall", "light_blue_construction_foam_wall",
            "light_gray_construction_foam_wall", "lime_construction_foam_wall", "magenta_construction_foam_wall", "orange_construction_foam_wall", "pink_construction_foam_wall",
            "purple_construction_foam_wall", "red_construction_foam_wall", "white_construction_foam_wall", "yellow_construction_foam_wall", "mining_pipe",
            "reinforced_door", "refractory_bricks", "advanced_batpack", "alloy_chestplate",
            "batpack", "bronze_boots", "bronze_chestplate", "bronze_helmet", "bronze_leggings",
            "cf_pack", "energy_pack", "hazmat_chestplate", "hazmat_helmet", "hazmat_leggings",
            "jetpack", "jetpack_electric", "lappack", "nano_boots", "nano_chestplate",
            "nano_helmet", "nano_leggings", "nightvision_goggles", "quantum_boots", "quantum_chestplate",
            "quantum_helmet", "quantum_leggings", "rubber_boots", "solar_helmet", "static_boots",
            "broken_rubber_boat", "rubber_boat", "carbon_boat", "electric_boat", "barrel", "mug",
            "cold_coffee_mug", "dark_coffee_mug", "coffee_mug",
            "crushed_copper_ore", "crushed_gold_ore", "crushed_iron_ore", "crushed_lead_ore", "crushed_silver_ore",
            "crushed_tin_ore", "crushed_uranium_ore", "purified_crushed_copper_ore", "purified_crushed_gold_ore", "purified_crushed_iron_ore",
            "purified_crushed_lead_ore", "purified_crushed_silver_ore", "purified_crushed_tin_ore", "purified_crushed_uranium_ore", "bronze_dust",
            "clay_dust", "coal_dust", "coal_fuel_dust", "copper_dust", "diamond_dust",
            "energium_dust", "gold_dust", "iron_dust", "lapis_dust", "lead_dust",
            "lithium_dust", "obsidian_dust", "silicon_dioxide_dust", "silver_dust", "stone_dust",
            "sulfur_dust", "tin_dust", "small_bronze_dust", "small_copper_dust", "small_gold_dust",
            "small_iron_dust", "small_lapis_dust", "small_lead_dust", "small_lithium_dust", "small_obsidian_dust",
            "small_silver_dust", "small_sulfur_dust", "small_tin_dust", "tin_hydrated_dust", "netherrack_dust",
            "ender_pearl_dust", "ender_eye_dust", "milk_dust", "emerald_dust", "small_emerald_dust",
            "small_diamond_dust", "alloy_ingot", "bronze_ingot", "lead_ingot", "silver_ingot",
            "steel_ingot", "tin_ingot", "bronze_plate",
            "copper_plate", "gold_plate", "iron_plate", "lapis_plate", "lead_plate",
            "obsidian_plate", "steel_plate", "tin_plate", "dense_bronze_plate", "dense_copper_plate",
            "dense_gold_plate", "dense_iron_plate", "dense_lapis_plate", "dense_lead_plate", "dense_obsidian_plate",
            "dense_steel_plate", "dense_tin_plate", "bronze_casing", "copper_casing", "gold_casing",
            "iron_casing", "lead_casing", "steel_casing", "tin_casing", "enriched_uranium",
            "uranium_235", "uranium_238", "plutonium", "mox_fuel", "small_uranium_235",
            "small_uranium_238", "small_plutonium", "uranium_pellet", "mox_pellet", "rtg_pellet",
            "depleted_uranium_fuel_rod", "depleted_dual_uranium_fuel_rod", "depleted_quad_uranium_fuel_rod", "depleted_mox_fuel_rod", "depleted_dual_mox_fuel_rod",
            "depleted_quad_mox_fuel_rod", "ashes", "iridium_ore",
            "iridium_shard", "matter", "resin", "slag", "iodine",
            "water_sheet", "lava_sheet", "rubber", "electronic_circuit", "advanced_electronic_circuit",
            "mixed_metal_ingot", "iridium_plate", "coil", "electric_motor", "heat_conductor",
            "copper_boiler", "empty_fuel_rod", "tin_can", "small_power_unit", "power_unit",
            "carbon_fibre", "carbon_mesh", "carbon_plate", "coal_ball", "coal_block",
            "coal_chunk", "industrial_diamond", "plant_ball", "compressed_plants", "bio_chaff",
            "compressed_hydrated_coal", "scrap", "scrap_box", "cf_powder", "pellet",
            "raw_crystal_memory", "iron_shaft", "steel_shaft", "wood_rotor_blade", "iron_rotor_blade",
            "steel_rotor_blade", "carbon_rotor_blade", "steam_turbine_blade", "steam_turbine", "jetpack_attachment_plate",
            "coin", "empty_fuel_can", "bronze_rotor_blade", "bronze_shaft", "iron_block_cutting_blade",
            "steel_block_cutting_blade", "diamond_block_cutting_blade", "mfsu_upgrade_kit", "crop_stick", "coffee_beans",
            "coffee_powder", "fertilizer", "grin_powder", "hops", "weed",
            "milk_wart", "oil_berry", "bobs_yer_uncle_ranks_berry", "terra_wart", "cropnalyzer",
            "re_battery", "advanced_re_battery", "energy_crystal", "lapotron_crystal", "single_use_battery",
            "charging_re_battery", "advanced_charging_re_battery", "charging_energy_crystal", "charging_lapotron_crystal", "heat_storage",
            "tri_heat_storage", "hex_heat_storage", "plating", "heat_plating", "containment_plating",
            "heat_exchanger", "reactor_heat_exchanger", "component_heat_exchanger", "advanced_heat_exchanger", "heat_vent",
            "reactor_heat_vent", "overclocked_heat_vent", "component_heat_vent", "advanced_heat_vent", "neutron_reflector",
            "thick_neutron_reflector", "iridium_reflector", "rsh_condensator", "lzh_condensator",
            "uranium_fuel_rod", "dual_uranium_fuel_rod", "quad_uranium_fuel_rod", "mox_fuel_rod", "dual_mox_fuel_rod",
            "quad_mox_fuel_rod", "lithium_fuel_rod", "blank_terraformer_blueprint", "chilling_terraformer_blueprint",
            "cultivation_terraformer_blueprint", "desertification_terraformer_blueprint", "flatification_terraformer_blueprint", "irrigation_terraformer_blueprint", "mushroom_terraformer_blueprint",
            "bronze_axe", "bronze_hoe", "bronze_pickaxe", "bronze_shovel", "bronze_sword",
            "cutter", "foam_sprayer", "forge_hammer", "frequency_transmitter", "meter",
            "tool_box", "treetap", "wrench", "wrench_new", "crowbar",
            "containment_box", "weeding_trowel", "advanced_scanner", "chainsaw",
            "diamond_drill", "drill", "electric_hoe", "electric_treetap", "electric_wrench",
            "iridium_drill", "mining_laser", "nano_saber", "obscurator", "scanner",
            "wind_meter", "painter", "black_painter", "blue_painter", "brown_painter",
            "cyan_painter", "gray_painter", "green_painter", "light_blue_painter", "light_gray_painter",
            "lime_painter", "magenta_painter", "orange_painter", "pink_painter", "purple_painter",
            "red_painter", "white_painter", "yellow_painter", "empty_fluid_cell", "uu_matter_fluid_cell",
            "construction_foam_fluid_cell", "coolant_fluid_cell", "creosote_fluid_cell", "hot_coolant_fluid_cell", "pahoehoe_lava_fluid_cell",
            "biomass_fluid_cell", "biogas_fluid_cell", "distilled_water_fluid_cell", "superheated_steam_fluid_cell", "steam_fluid_cell",
            "hot_water_fluid_cell", "weed_ex_fluid_cell", "air_fluid_cell", "hydrogen_fluid_cell", "oxygen_fluid_cell",
            "heavy_water_fluid_cell", "milk_fluid_cell", "copper_cable", "insulated_copper_cable", "glass_cable",
            "gold_cable", "insulated_gold_cable", "double_insulated_gold_cable", "iron_cable", "insulated_iron_cable",
            "double_insulated_iron_cable", "triple_insulated_iron_cable", "tin_cable", "insulated_tin_cable", "detector_cable",
            "splitter_cable", "overclocker_upgrade", "transformer_upgrade", "energy_storage_upgrade", "redstone_inverter_upgrade",
            "ejector_upgrade", "advanced_ejector_upgrade", "pulling_upgrade", "advanced_pulling_upgrade", "fluid_ejector_upgrade",
            "fluid_pulling_upgrade", "remote_interface_upgrade", "filled_tin_can", "filled_fuel_can", "iodine_tablet",
            "crystal_memory", "rotor_wood", "rotor_bronze", "rotor_iron", "rotor_steel",
            "rotor_carbon", "dynamite", "dynamite_sticky", "remote", "tiny_bronze_pipe",
            "small_bronze_pipe", "medium_bronze_pipe", "large_bronze_pipe", "tiny_steel_pipe", "small_steel_pipe",
            "medium_steel_pipe", "large_steel_pipe", "pump_lv_cover", "pump_mv_cover", "coke");
    private NativeContent() {}
}
