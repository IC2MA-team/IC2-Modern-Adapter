package com.shipovskijkorp.ic2modernadapter.explosive;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Keeps the original registered ITNT block-entity identity. */
public final class ItntBlockEntity extends ExplosiveBlockEntityBase {
    public ItntBlockEntity(BlockPos pos,BlockState state) {
        super(IC2ContentRegistries.blockEntityType("itnt").get(),pos,state);
    }
}
