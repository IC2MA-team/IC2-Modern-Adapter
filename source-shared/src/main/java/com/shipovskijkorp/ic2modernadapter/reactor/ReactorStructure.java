package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.List;

public final class ReactorStructure {
    public enum Kind {
        NONE(""), CORE("nuclear_reactor"), HATCH("reactor_access_hatch"), CHAMBER("reactor_chamber"),
        FLUID_PORT("reactor_fluid_port"), REDSTONE_PORT("reactor_redstone_port");
        private final String path;
        Kind(String path) { this.path = path; }
        public String path() { return path; }
    }
    public static Kind kind(BlockState state) {
        String path = MachineFacingBlock.path(state);
        return switch (path) {
            case "nuclear_reactor" -> Kind.CORE;
            case "reactor_access_hatch" -> Kind.HATCH;
            case "reactor_chamber" -> Kind.CHAMBER;
            case "reactor_fluid_port" -> Kind.FLUID_PORT;
            case "reactor_redstone_port" -> Kind.REDSTONE_PORT;
            default -> Kind.NONE;
        };
    }
    public static boolean isCore(BlockState state) { return kind(state) == Kind.CORE; }
    public static boolean isPart(BlockState state) { return switch (kind(state)) {
        case CHAMBER, HATCH, FLUID_PORT, REDSTONE_PORT -> true;
        default -> false;
    }; }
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
    public static boolean canPlaceChamber(Level level, BlockPos pos) {
        return hasSingleChamberCore(side -> {
            BlockPos neighbor = pos.relative(side);
            return level.hasChunkAt(neighbor) && isCore(level.getBlockState(neighbor));
        });
    }

    static boolean hasSingleChamberCore(java.util.function.Predicate<Direction> neighborIsCore) {
        boolean found = false;
        for (Direction side : Direction.values()) {
            if (neighborIsCore.test(side)) {
                if (found) return false;
                found = true;
            }
        }
        return found;
    }

    public static List<BlockPos> chambers(Level level, BlockPos center) {
        List<BlockPos> result = new ArrayList<>(6);
        for (Direction direction : Direction.values()) {
            BlockPos p = center.relative(direction);
            if (level.hasChunkAt(p) && kind(level.getBlockState(p)) == Kind.CHAMBER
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
            Kind v = kind(s);
            if ((v == Kind.HATCH || v == Kind.FLUID_PORT || v == Kind.REDSTONE_PORT)
                    && level.getBlockEntity(pos) instanceof ReactorPartBlockEntity part && !part.isRemoved()) continue;
            if (!s.is(com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries.block("reactor_vessel").get())) return false;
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
