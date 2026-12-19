package com.shipovskijkorp.ic2modernadapter.development;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shipovskijkorp.ic2modernadapter.content.NativeContent;
import com.shipovskijkorp.ic2modernadapter.creative.CreativeTabContent;
import java.util.Set;
import org.junit.jupiter.api.Test;

class InDevContentTest {
    @Test
    void completedMachinesLeaveDevelopmentWithoutCompletingUnfinishedMachines() {
        assertFalse(InDevContent.isItem("ic2ma", "wind_generator"));
        assertFalse(InDevContent.isItem("ic2ma", "water_generator"));
        for (String path : Set.of(
                "generator", "geo_generator", "semifluid_generator", "rt_generator", "solar_generator", "creative_generator",
                "lv_transformer", "mv_transformer", "hv_transformer", "ev_transformer", "compressor", "extractor", "macerator", "iron_furnace",
                "electric_furnace", "induction_furnace", "canner", "solid_canner",
                "metal_former", "ore_washing_plant", "blast_furnace", "centrifuge", "batbox", "cesu", "mfe", "mfsu",
                "chargepad_batbox", "chargepad_cesu", "chargepad_mfe", "chargepad_mfsu",
                "nuclear_reactor", "reactor_chamber", "reactor_access_hatch", "reactor_fluid_port",
                "reactor_redstone_port", "luminator", "reinforced_glass", "foam", "reinforced_foam")) {
            assertFalse(InDevContent.isItem("ic2ma", path), path + " should be implemented");
        }
        for (var entry : com.shipovskijkorp.ic2modernadapter.content.NativeContent.group(
                com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.CABLE)) {
            assertFalse(InDevContent.isItem("ic2ma", entry.id()), entry.id());
        }
        for (String path : Set.of("cutter", "rubber_wood", "rubber_leaves", "rubber_sapling",
                "treetap", "electric_treetap", "forge_hammer", "iodine_tablet", "tool_box")) {
            assertFalse(InDevContent.isItem("ic2ma", path), path);
        }
    }

    @Test
    void craftingMaterialFamiliesAreProductionReady() {
        for (String path : Set.of(
                "crushed_tin_ore", "purified_crushed_uranium_ore", "copper_dust",
                "tin_ingot", "iron_plate", "copper_casing", "electronic_circuit",
                "iridium_shard", "enriched_uranium", "uranium_ore")) {
            assertFalse(InDevContent.isItem("ic2ma", path), path + " is a material/component family");
        }
    }


    @Test
    void completedBronzeCompositeAndHazmatEquipmentAreProductionReady() {
        for (String path : Set.of(
                "bronze_axe",
                "bronze_hoe",
                "bronze_pickaxe",
                "bronze_shovel",
                "bronze_sword",
                "bronze_helmet",
                "bronze_chestplate",
                "bronze_leggings",
                "bronze_boots",
                "alloy_chestplate",
                "hazmat_helmet",
                "hazmat_chestplate",
                "hazmat_leggings",
                "rubber_boots", "quantum_helmet", "quantum_chestplate", "quantum_leggings", "quantum_boots",
                "filled_tin_can")) {
            assertFalse(InDevContent.isItem("ic2ma", path), path + " now has functional equipment behavior");
        }
    }

    @Test
    void chargingOnlyEquipmentIsProductionReady() {
        for (String path : Set.of("re_battery", "advanced_re_battery", "energy_crystal", "lapotron_crystal",
                "charging_re_battery", "advanced_charging_re_battery", "charging_energy_crystal", "charging_lapotron_crystal",
                "batpack", "advanced_batpack", "energy_pack", "lappack", "solar_helmet", "static_boots")) {
            assertFalse(InDevContent.isItem("ic2ma", path), path + " has charging behavior");
        }
    }

    @Test
    void nanoSuitAndNightVisionAreImplemented() {
        for (String path : Set.of("nano_helmet", "nano_chestplate", "nano_leggings", "nano_boots", "nightvision_goggles")) {
            assertFalse(InDevContent.isItem("ic2ma", path), path + " has functional electric armor behavior");
        }
    }

    @Test
    void completedToolsAndContainmentBoxAreProductionReady() {
        for (String path : Set.of(
                "drill", "diamond_drill", "iridium_drill", "chainsaw", "electric_hoe",
                "nano_saber", "wrench", "wrench_new", "electric_wrench", "painter", "containment_box", "scanner", "advanced_scanner", "wind_meter", "mining_laser")) {
            assertFalse(InDevContent.isItem("ic2ma", path), path + " now has functional tool behavior");
        }
    }

    @Test
    void deferredToolsRemainMarked() {
        for (String path : Set.of(
                "meter", "cropnalyzer",
                "obscurator", "crowbar",
                "remote", "weeding_trowel")) {
            assertTrue(InDevContent.isItem("ic2ma", path), path + " still needs behavior");
        }
    }

    @Test
    void implementedReactorComponentsLeaveDevelopment() {
        for (String path : com.shipovskijkorp.ic2modernadapter.reactor.ReactorComponent.paths()) {
            assertFalse(InDevContent.isItem("ic2ma", path), path);
        }
    }

    @Test
    void fluidCellsAreImplementedAndReleased() {
        for (var entry : com.shipovskijkorp.ic2modernadapter.content.NativeContent.group(
                com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.FLUID_CELL)) {
            assertFalse(InDevContent.isItem("ic2ma", entry.id()), entry.id() + " should be implemented");
        }
    }

    @Test
    void constructionFoamEquipmentIsReleased() {
        for (String path : Set.of("foam_sprayer", "cf_pack", "cf_powder", "reinforced_stone", "light_gray_construction_foam_wall", "wood_scaffold", "reinforced_wood_scaffold", "iron_scaffold", "reinforced_iron_scaffold"))
            assertFalse(InDevContent.isItem("ic2ma", path), path);
    }

    @Test
    void implementedKineticAndSteamMachinesAreProductionReady() {
        for (String path : Set.of("wind_kinetic_generator", "water_kinetic_generator",
                "steam_kinetic_generator", "stirling_kinetic_generator", "steam_generator", "condenser",
                "electric_kinetic_generator", "manual_kinetic_generator", "kinetic_generator", "electric_heat_generator", "solid_heat_generator")) {
            assertFalse(InDevContent.isItem("ic2ma", path), path + " has functional generation/conversion behavior");
        }
        for (String path : Set.of("liquid_heat_exchanger", "steam_repressurizer")) {
            assertTrue(InDevContent.isItem("ic2ma", path), path + " still lacks a native machine implementation");
        }
    }

    @Test
    void completedJetpacksAndStorageAreProductionReady() {
        for (String path : Set.of("jetpack", "jetpack_electric", "jetpack_attachment_plate")) {
            assertFalse(InDevContent.isItem("ic2ma", path), path);
        }
        for (var spec : com.shipovskijkorp.ic2modernadapter.storage.StorageSpec.values()) {
            assertFalse(InDevContent.isItem("ic2ma", spec.id), spec.id);
        }
    }

    @Test
    void completedResinBatteryVesselFenceAndCokeLeaveDevelopment() {
        for (String path : Set.of("resin", "resin_sheet", "single_use_battery", "reactor_vessel", "iron_fence", "coke"))
            assertFalse(InDevContent.isItem("ic2ma", path), path);
    }

    @Test
    void completedSheetsDoorTeslaAndUpgradeKitLeaveDevelopment() {
        for (String path : Set.of("resin_sheet", "rubber_sheet", "wool_sheet", "water_sheet", "lava_sheet",
                "reinforced_door", "tesla_coil", "mfsu_upgrade_kit")) assertFalse(InDevContent.isItem("ic2ma",path),path);
    }

    @Test
    void completedMagnetizerLeavesDevelopment() {
        assertFalse(InDevContent.isItem("ic2ma", "magnetizer"));
    }

    @Test
    void completedMachineUpgradeModulesLeaveDevelopment() {
        for (String id : Set.of("overclocker_upgrade", "transformer_upgrade", "energy_storage_upgrade", "redstone_inverter_upgrade", "ejector_upgrade", "pulling_upgrade", "advanced_ejector_upgrade", "advanced_pulling_upgrade", "fluid_ejector_upgrade", "fluid_pulling_upgrade"))
            assertFalse(InDevContent.isItem("ic2ma", id), id);
    }

    @Test
    void unfinishedVisibleFunctionalItemsRemainMarked() {
        for (String path : Set.of("remote_interface_upgrade")) {
            assertTrue(InDevContent.isItem("ic2ma", path), path + " still needs behavior");
        }
    }

    @Test
    void hiddenItemsAreExcludedFromDevelopmentEvenWhenUnfinished() {
        for (String path : Set.of("debug_item", "booze_mug", "crop_seed_bag", "mining_pipe_tip",
                "air_cell", "bio_cell", "biofuel_cell", "coalfuel_cell", "electrolyzed_water_cell",
                "empty_cell", "hydrated_coal_cell", "hydration_cell", "lava_cell", "water_cell",
                "weed_ex_cell", "heatpack", "depleted_isotope_fuel_rod", "tritium_fuel_rod",
                "near_depleted_uranium_fuel_rod", "re_enriched_uranium_fuel_rod",
                "refined_iron_ingot", "uranium_ingot")) {
            assertFalse(InDevContent.isItem(NativeContent.NAMESPACE, path), path);
            assertFalse(CreativeTabContent.isVisible(NativeContent.NAMESPACE, path), path);
        }
    }

    @Test
    void developmentManifestContainsOnlyCreativeVisibleItems() {
        for (String id : InDevContent.items()) {
            String path = id.substring(id.indexOf(':') + 1);
            assertTrue(CreativeTabContent.belongsToTab(NativeContent.NAMESPACE, path, true), id);
        }
        for (NativeContent.Entry entry : NativeContent.items()) {
            if (!CreativeTabContent.isVisible(NativeContent.NAMESPACE, entry.id())) {
                assertFalse(InDevContent.isItem(NativeContent.NAMESPACE, entry.id()), entry.id());
            }
        }
        assertTrue(CreativeTabContent.isVisible(NativeContent.NAMESPACE, "lappack"));
        assertFalse(InDevContent.isItem(NativeContent.NAMESPACE, "lappack"));
    }
}
