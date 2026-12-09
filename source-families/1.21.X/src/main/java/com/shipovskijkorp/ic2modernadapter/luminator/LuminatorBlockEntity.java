package com.shipovskijkorp.ic2modernadapter.luminator;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.state.BlockState;

public final class LuminatorBlockEntity extends AbstractLuminatorBlockEntity {
    public LuminatorBlockEntity(BlockPos pos, BlockState state) {
        super(IC2ContentRegistries.blockEntityType(PATH).get(), pos, state);
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveLamp(tag);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loadLamp(tag);
    }
    public static void igniteHostile(Entity entity) {
        if (entity instanceof Monster monster) monster.igniteForSeconds(monster.getType().is(EntityTypeTags.UNDEAD) ? 20 : 10);
    }
}
