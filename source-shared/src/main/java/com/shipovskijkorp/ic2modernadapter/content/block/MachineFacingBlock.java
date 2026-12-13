package com.shipovskijkorp.ic2modernadapter.content.block;

import com.shipovskijkorp.ic2modernadapter.furnace.FurnaceSpec;
import com.shipovskijkorp.ic2modernadapter.machine.MachineSpec;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/** Common facing and activity properties for independently registered machine blocks. */
public class MachineFacingBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.create("facing");
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    private final String contentPath;
    public MachineFacingBlock(Properties properties, String contentPath) {
        super(properties);
        this.contentPath = java.util.Objects.requireNonNull(contentPath);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ACTIVE, false));
    }
    public String contentPath() { return contentPath; }
    public static String path(BlockState state) {
        return state != null && state.getBlock() instanceof MachineFacingBlock block ? java.util.Objects.requireNonNullElse(block.contentPath, "") : "";
    }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        String path = contentPath;
        Direction facing = MachineCarrierBlock.isHorizontalGenerator(defaultBlockState()) || "solar_distiller".equals(path) || "nuclear_reactor".equals(path) || "magnetizer".equals(path) || "tesla_coil".equals(path) || MachineSpec.fromBlockEntityPath(path) != null || FurnaceSpec.fromBlockEntityPath(path) != null
                ? context.getHorizontalDirection().getOpposite()
                : context.getNearestLookingDirection().getOpposite();
        if ("luminator".equals(path)) {
            facing = context.getClickedFace();
            if (!com.shipovskijkorp.ic2modernadapter.luminator.AbstractLuminatorBlockEntity.validSupport(context.getLevel(), context.getClickedPos(), facing)) return null;
        }
        var storage = com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageSpec.fromBlockEntityPath(path);
        if (storage != null && storage.isChargepad() && facing == Direction.UP) facing = Direction.DOWN;
        return defaultBlockState()
                .setValue(FACING, facing)
                .setValue(ACTIVE, false);
    }


    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
        builder.add(ACTIVE);
    }
}
