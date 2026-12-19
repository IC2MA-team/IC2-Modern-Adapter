package com.shipovskijkorp.ic2modernadapter.energy.cable;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** 1.20.1 registry bridge for the shared cable implementation. */
public final class CableBlockEntity extends AbstractCableBlockEntity {
    public CableBlockEntity(EuCableVariant variant, BlockPos pos, BlockState state) {
        super(IC2ContentRegistries.blockEntityType(variant.blockEntityPath()).get(), variant, pos, state);
    }
}
