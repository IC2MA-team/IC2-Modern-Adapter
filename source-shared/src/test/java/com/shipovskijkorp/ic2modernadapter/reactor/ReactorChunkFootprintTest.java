package com.shipovskijkorp.ic2modernadapter.reactor;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.function.BiPredicate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ReactorChunkFootprintTest {
    // Exactly chunk (0,0) is present; ranges use the same inclusive X/Z
    // chunk boundaries as Minecraft's Level.hasChunksAt.
    private static final BiPredicate<BlockPos, BlockPos> ONE_CHUNK = (min, max) ->
            min.getX() >= 0 && max.getX() < 16 && min.getZ() >= 0 && max.getZ() < 16;

    @Test
    void completeVesselAndWallPortNeedOnlyTheCasingChunk() {
        BlockPos core = new BlockPos(13, 64, 8);
        BlockPos eastPort = core.east(2);
        assertTrue(ReactorStructure.chunksLoaded(core, ReactorStructure.VESSEL_RADIUS, ONE_CHUNK));
        assertFalse(ReactorStructure.chunksLoaded(eastPort, ReactorStructure.VESSEL_RADIUS, ONE_CHUNK));
        assertFalse(ReactorStructure.chunksLoaded(core, ReactorStructure.ELECTRIC_RADIUS, ONE_CHUNK));
    }

    @Test
    void shellCrossingAnUnloadedChunkMustStillStopTheReactor() {
        BlockPos core = new BlockPos(14, 64, 8);
        assertFalse(ReactorStructure.chunksLoaded(core, ReactorStructure.VESSEL_RADIUS, ONE_CHUNK));
        assertTrue(ReactorStructure.chunksLoaded(core, ReactorStructure.VESSEL_RADIUS,
                (min, max) -> min.getX() >= 0 && max.getX() < 32 && min.getZ() >= 0 && max.getZ() < 16));
    }
}
