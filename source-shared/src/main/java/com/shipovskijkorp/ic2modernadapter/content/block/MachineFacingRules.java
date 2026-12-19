package com.shipovskijkorp.ic2modernadapter.content.block;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/** Allowed directions for placement and wrench interactions. */
public enum MachineFacingRules {
    HORIZONTAL(true),
    HORIZONTAL_LOCKED(false),
    ALL(true),
    ALL_LOCKED(false),
    SIDE_OR_DOWN(true),
    NORTH_ONLY(false),
    DOWN_ONLY(false),
    ATTACHED(false);

    private final boolean wrenchRotatable;

    MachineFacingRules(boolean wrenchRotatable) {
        this.wrenchRotatable = wrenchRotatable;
    }

    public static MachineFacingRules forPath(String path) {
        return switch (path) {
            case "kinetic_generator", "stirling_generator", "electric_heat_generator",
                    "fluid_heat_generator", "rt_heat_generator", "solid_heat_generator",
                    "electric_kinetic_generator", "manual_kinetic_generator", "steam_kinetic_generator",
                    "stirling_kinetic_generator", "fluid_distributor", "fluid_regulator",
                    "liquid_heat_exchanger", "pump", "blast_furnace", "fermenter",
                    "batbox", "cesu", "mfe", "mfsu", "lv_transformer", "mv_transformer",
                    "hv_transformer", "ev_transformer", "weighted_fluid_distributor",
                    "weighted_item_distributor", "rci_rsh", "rci_lzh", "coke_kiln_hatch", "coke_kiln_grate" -> ALL;
            case "energy_o_mat", "fluid_pipe" -> ALL_LOCKED;
            case "chargepad_batbox", "chargepad_cesu", "chargepad_mfe", "chargepad_mfsu", "chunk_loader" -> SIDE_OR_DOWN;
            case "reactor_chamber", "reactor_access_hatch", "reactor_fluid_port",
                    "reactor_redstone_port", "sorting_machine" -> NORTH_ONLY;
            case "creative_generator", "item_buffer_2", "wooden_storage_box", "iron_storage_box",
                    "bronze_storage_box", "steel_storage_box", "iridium_storage_box" -> DOWN_ONLY;
            case "iron_furnace", "personal_chest", "trade_o_mat", "trading_terminal",
                    "bronze_tank", "iron_tank", "steel_tank", "iridium_tank", "itnt", "nuke" -> HORIZONTAL_LOCKED;
            case "luminator", "luminator_flat" -> ATTACHED;
            default -> HORIZONTAL;
        };
    }

    public boolean supports(Direction direction) {
        return switch (this) {
            case HORIZONTAL, HORIZONTAL_LOCKED -> direction.getAxis().isHorizontal();
            case ALL, ALL_LOCKED, ATTACHED -> true;
            case SIDE_OR_DOWN -> direction != Direction.UP;
            case NORTH_ONLY -> direction == Direction.NORTH;
            case DOWN_ONLY -> direction == Direction.DOWN;
        };
    }

    public boolean supportsWrench(Direction direction) {
        return wrenchRotatable && supports(direction);
    }

    public static Direction wrenchFacing(Direction current, Direction clickedFace, boolean sneaking, boolean alternate) {
        if (!alternate) return sneaking ? clickedFace.getOpposite() : clickedFace;
        boolean clockwise = (clickedFace.getAxisDirection() == Direction.AxisDirection.POSITIVE) != sneaking;
        Direction result = current.getClockWise(clickedFace.getAxis());
        return clockwise ? result : result.getClockWise(clickedFace.getAxis()).getClockWise(clickedFace.getAxis());
    }

    public Direction placement(Vec3 look, Direction clickedFace) {
        if (this == ATTACHED && clickedFace != null) return clickedFace;
        if (look == null && clickedFace != null && supports(clickedFace.getOpposite())) return clickedFace.getOpposite();
        Direction chosen = Direction.DOWN;
        double best = Double.POSITIVE_INFINITY;
        for (Direction candidate : Direction.values()) {
            if (!supports(candidate)) continue;
            if (look == null) return candidate;
            double dot = look.x * candidate.getStepX() + look.y * candidate.getStepY() + look.z * candidate.getStepZ();
            if (dot < best) {
                best = dot;
                chosen = candidate;
            }
        }
        return chosen;
    }
}
