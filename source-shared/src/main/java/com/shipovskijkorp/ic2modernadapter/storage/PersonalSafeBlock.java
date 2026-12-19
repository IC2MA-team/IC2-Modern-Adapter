package com.shipovskijkorp.ic2modernadapter.storage;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class PersonalSafeBlock extends MachineFacingBlock implements EntityBlock {
    public static final String PATH = "personal_chest";
    private static final VoxelShape OUTLINE = box(1, 0, 1, 15, 16, 15);

    public PersonalSafeBlock(Properties properties) {
        super(properties.strength(-1.0F, 3_600_000.0F).pushReaction(PushReaction.BLOCK).noOcclusion(), PATH);
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PersonalSafeBlockEntity(pos, state);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (world, pos, current, entity) -> {
            if (entity instanceof AbstractPersonalSafeBlockEntity safe) safe.tick();
        };
    }

    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return OUTLINE;
    }

    @Override public boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof AbstractPersonalSafeBlockEntity safe ? safe.comparatorSignal() : 0;
    }

    /** The only item-producing removal path is the authorized empty-safe wrench action. */
    @Override public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) { return List.of(); }
}
