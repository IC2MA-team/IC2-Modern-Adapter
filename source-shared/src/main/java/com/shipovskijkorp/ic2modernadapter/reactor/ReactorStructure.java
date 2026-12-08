package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.content.block.LegacyTeBlock;
import com.shipovskijkorp.ic2modernadapter.content.block.LegacyVariantBlock;
import com.shipovskijkorp.ic2modernadapter.content.block.LegacyVariantFacingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.List;

public final class ReactorStructure {
    public static final int CORE = 21, HATCH = 22, CHAMBER = 23, FLUID_PORT = 24, REDSTONE_PORT = 25;
    public static final int VESSEL = 12;
    public static int variant(BlockState state) {
        return state.getBlock() instanceof LegacyTeBlock && state.hasProperty(LegacyVariantFacingBlock.VARIANT)
                ? state.getValue(LegacyVariantFacingBlock.VARIANT) : -1;
    }
    public static boolean isCore(BlockState state) { return variant(state) == CORE; }
    public static boolean isPart(BlockState state) { int i = variant(state); return i >= HATCH && i <= REDSTONE_PORT; }
    public static String path(int variant) {
        return switch (variant) {
            case CORE -> "nuclear_reactor"; case CHAMBER -> "reactor_chamber";
            case HATCH -> "reactor_access_hatch"; case FLUID_PORT -> "reactor_fluid_port";
            case REDSTONE_PORT -> "reactor_redstone_port"; default -> throw new IllegalArgumentException("reactor variant");
        };
    }
    public static ReactorBlockEntityBase adjacentCore(Level level, BlockPos pos) {
        if (level == null) return null;
        ReactorBlockEntityBase found = null;
        for (Direction d : Direction.values()) {
            BlockPos neighbor = pos.relative(d);
            if (!level.hasChunkAt(neighbor)) continue;
            if (level.getBlockEntity(neighbor) instanceof ReactorBlockEntityBase reactor && !reactor.isRemoved()) {
                if (found != null) return null;
                found = reactor;
            }
        }
        return found;
    }
    public static List<BlockPos> chambers(Level level, BlockPos center) {
        List<BlockPos> result = new ArrayList<>(6);
        for (Direction direction : Direction.values()) {
            BlockPos p = center.relative(direction);
            if (level.hasChunkAt(p) && variant(level.getBlockState(p)) == CHAMBER
                    && level.getBlockEntity(p) instanceof ReactorPartBlockEntity part && !part.isRemoved()) {
                ReactorBlockEntityBase core = adjacentCore(level,p);
                if (core != null && core.getBlockPos().equals(center)) result.add(p);
            }
        }
        return result;
    }
    public static boolean shell(Level level, BlockPos center) {
        if (level == null || !level.hasChunksAt(center.offset(-2,-2,-2), center.offset(2,2,2))) return false;
        if (chambers(level, center).size() != 6) return false;
        for (int x=-2;x<=2;x++) for (int y=-2;y<=2;y++) for (int z=-2;z<=2;z++) {
            if (Math.max(Math.max(Math.abs(x), Math.abs(y)), Math.abs(z)) != 2) continue;
            BlockPos pos = center.offset(x,y,z);
            BlockState s = level.getBlockState(pos);
            int v = variant(s);
            if ((v == HATCH || v == FLUID_PORT || v == REDSTONE_PORT)
                    && level.getBlockEntity(pos) instanceof ReactorPartBlockEntity part && !part.isRemoved()) continue;
            if (!(s.getBlock() instanceof LegacyVariantBlock) || !s.hasProperty(LegacyVariantBlock.VARIANT)
                    || !s.is(com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries.block("resource").get())
                    || s.getValue(LegacyVariantBlock.VARIANT) != VESSEL) return false;
        }
        return true;
    }
    public static ReactorBlockEntityBase wallCore(Level level, BlockPos pos) {
        if (level == null || !level.hasChunksAt(pos.offset(-2,-2,-2),pos.offset(2,2,2))) return null;
        ReactorBlockEntityBase found = null;
        for (int x=-2;x<=2;x++) for (int y=-2;y<=2;y++) for (int z=-2;z<=2;z++) {
            if (Math.max(Math.max(Math.abs(x), Math.abs(y)), Math.abs(z)) != 2) continue;
            BlockPos p = pos.offset(x,y,z);
            if (level.hasChunkAt(p) && level.getBlockEntity(p) instanceof ReactorBlockEntityBase core && !core.isRemoved() && core.fluidMode()) {
                if (found != null) return null;
                found = core;
            }
        }
        return found;
    }
    public static boolean overlaps(Level level, BlockPos center) {
        for (int x=-4;x<=4;x++) for (int y=-4;y<=4;y++) for (int z=-4;z<=4;z++) {
            if (x==0 && y==0 && z==0) continue;
            BlockPos p = center.offset(x,y,z);
            if (level.hasChunkAt(p) && isCore(level.getBlockState(p)) && shell(level,p)) return true;
        }
        return false;
    }
    private ReactorStructure() {}
}
