package com.shipovskijkorp.ic2modernadapter.fluid;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

/** The comparison models the previous IC2MA routing reads, direction order and depth. */
public final class FluidRoutingChecks {
    private enum Dir {
        DOWN(0, -1, 0), UP(0, 1, 0), NORTH(0, 0, -1), SOUTH(0, 0, 1), WEST(-1, 0, 0), EAST(1, 0, 0);
        final int x, y, z;
        Dir(int x, int y, int z) { this.x = x; this.y = y; this.z = z; }
        Dir opposite() { return values()[ordinal() ^ 1]; }
    }
    // Deliberately differs from natural enum order, as in the Minecraft direction plane.
    private static final List<Dir> HORIZONTAL = List.of(Dir.NORTH, Dir.EAST, Dir.SOUTH, Dir.WEST);
    private record Pos(int x, int y, int z) {
        Pos relative(Dir d) { return new Pos(x + d.x, y + d.y, z + d.z); }
    }
    private static int cost(Pos pos, Dir gravity, Dir back, int distance, Predicate<Pos> traversable) {
        int best = 1000;
        for (Dir side : HORIZONTAL) {
            if (side == back) continue;
            Pos target = pos.relative(side);
            if (!traversable.test(target)) continue;
            if (traversable.test(target.relative(gravity))) return distance;
            if (distance < 4) best = Math.min(best, cost(target, gravity, side.opposite(), distance + 1, traversable));
        }
        return best;
    }
    private static List<Dir> prior(Pos origin, Dir gravity, Predicate<Pos> traversable) {
        var costs = new EnumMap<Dir, Integer>(Dir.class);
        int best = 1000;
        for (Dir side : HORIZONTAL) {
            Pos target = origin.relative(side);
            if (!traversable.test(target)) continue;
            int value = traversable.test(target.relative(gravity)) ? 0 : cost(target, gravity, side.opposite(), 1, traversable);
            costs.put(side, value);
            best = Math.min(best, value);
        }
        List<Dir> result = new ArrayList<>();
        for (var entry : costs.entrySet()) if (entry.getValue() == best) result.add(entry.getKey());
        return result;
    }
    private static void check(boolean condition, String detail) { if (!condition) throw new AssertionError(detail); }
    public static void main(String[] args) {
        Random r = new Random(0x18A1F02L);
        Pos origin = new Pos(0, 0, 0);
        long reads = 0;
        for (int i = 0; i < 5000; i++) {
            boolean[][][] open = new boolean[3][13][13];
            double horizontalChance = (i % 11) / 10.0, verticalChance = ((i / 11) % 11) / 10.0;
            for (int y = -1; y <= 1; y++) for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++)
                open[y+1][x+6][z+6] = r.nextDouble() < (y == 0 ? horizontalChance : verticalChance);
            Dir gravity = i % 2 == 0 ? Dir.DOWN : Dir.UP;
            Predicate<Pos> map = p -> open[p.y()+1][p.x()+6][p.z()+6];
            var oldTrace = new ArrayList<Pos>();
            var newTrace = new ArrayList<Pos>();
            List<Dir> expected = prior(origin, gravity, p -> { oldTrace.add(p); return map.test(p); });
            List<Dir> actual = new ArrayList<>(FlowRouting.bestDirections(Dir.class, HORIZONTAL,
                    origin, gravity, Pos::relative, Dir::opposite, p -> { newTrace.add(p); return map.test(p); }));
            check(expected.equals(actual), "route order " + i);
            check(oldTrace.equals(newTrace), "world read order " + i);
            reads += oldTrace.size();
        }
        int levels = 0;
        for (boolean fed : new boolean[]{false, true}) for (int a = 0; a <= 8; a++) for (int h = 0; h <= 8; h++) {
            final int supplied = h;
            int[] calls = {0};
            check(FlowLevels.replenish(fed, () -> { calls[0]++; return supplied; }) == (fed ? 7 : h - 1), "replenish");
            check(calls[0] == (fed ? 0 : 1), "supply read");
            calls[0] = 0;
            check(FlowLevels.canSpread(a, () -> { calls[0]++; return supplied; }) == (a > 1 && (a == 8 || h == 0)), "spread");
            check(calls[0] == (a > 1 && a != 8 ? 1 : 0), "vertical read");
            check(FlowLevels.spreadAmount(fed, a) == (fed ? 7 : a - 1), "amount");
            levels++;
        }
        System.out.println("Fluid routing: 5000 layouts, " + reads + " ordered traversal reads; " + levels + " amount cases.");
    }
}
