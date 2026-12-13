package com.shipovskijkorp.ic2modernadapter.luminator;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.state.BlockState;

public final class LuminatorBlockEntity extends AbstractLuminatorBlockEntity {
    public LuminatorBlockEntity(BlockPos pos, BlockState state) {
        super(IC2ContentRegistries.blockEntityType(PATH).get(), pos, state);
    }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        saveLamp(tag);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        loadLamp(tag);
    }
    public static void igniteHostile(Entity entity) {
        if (entity instanceof Monster monster) monster.setSecondsOnFire(monster.isInvertedHealAndHarm() ? 20 : 10);
    }
}
