package com.shipovskijkorp.ic2modernadapter.upgrade;

import java.util.List;
/** Block entity IDs exposing the shared processing inventory boundary. */
public final class MachineAutomation {
    private MachineAutomation() {}
    public static final List<String> PROCESSING_IDS=List.of("macerator","compressor","extractor","metal_former","solid_canner","canner",
            "ore_washing_plant","blast_furnace","centrifuge","recycler","fluid_bottler","electric_furnace","induction_furnace","cropmatron","crop_harvester");
}
