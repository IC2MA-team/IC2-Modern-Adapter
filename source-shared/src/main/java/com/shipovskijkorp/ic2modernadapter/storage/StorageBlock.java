package com.shipovskijkorp.ic2modernadapter.storage;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public final class StorageBlock extends MachineFacingBlock implements EntityBlock {
    private final StorageSpec spec;
    private final BiFunction<BlockPos, BlockState, StorageEntityBase> factory;
    public StorageBlock(Properties properties, StorageSpec spec, BiFunction<BlockPos, BlockState, StorageEntityBase> factory) {
        super(properties, spec.id); this.spec = spec; this.factory = factory;
    }
    public StorageSpec spec() { return spec; }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, spec.box() ? Direction.NORTH : context.getHorizontalDirection().getOpposite());
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return factory.apply(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() || spec != StorageSpec.TANK ? null : (l,p,s,be) -> {
            if (be instanceof StorageEntityBase storage) storage.serverTick();
        };
    }
    @Override public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof StorageEntityBase storage
                ? storage.asItem() : new ItemStack(this));
    }
    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof StorageEntityBase storage) storage.restoreItem(stack);
    }
    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!newState.is(this) && !level.isClientSide() && !spec.portable()
                && level.getBlockEntity(pos) instanceof StorageEntityBase storage) Containers.dropContents(level, pos, storage);
        super.onRemove(state, level, pos, newState, moved);
    }
    @Override public boolean hasAnalogOutputSignal(BlockState state) { return spec == StorageSpec.TANK; }
    @Override public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof StorageEntityBase storage ? spec.comparator(storage.amount()) : 0;
    }
}
