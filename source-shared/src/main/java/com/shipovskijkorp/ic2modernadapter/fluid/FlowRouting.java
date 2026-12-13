package com.shipovskijkorp.ic2modernadapter.fluid;

import java.util.EnumSet;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/** Local bounded path search, independent of block state and world mutations. */
public final class FlowRouting {
    private static final int NO_OUTLET = 1000;
    private static final int SEARCH_DEPTH = 4;
    private FlowRouting() {}

    public static <P, D extends Enum<D>> Set<D> bestDirections(Class<D> directionType, Iterable<D> horizontal,
            P origin, D gravity, BiFunction<P,D,P> offset, UnaryOperator<D> opposite, Predicate<P> traversable) {
        var result = EnumSet.noneOf(directionType);
        int best = NO_OUTLET;
        for (D side : horizontal) {
            P target = offset.apply(origin, side);
            if (!traversable.test(target)) continue;
            int cost = traversable.test(offset.apply(target, gravity)) ? 0
                    : cost(horizontal, target, gravity, opposite.apply(side), 1, offset, opposite, traversable);
            if (cost < best) {
                best = cost;
                result.clear();
            }
            if (cost == best) result.add(side);
        }
        return result;
    }

    private static <P, D extends Enum<D>> int cost(Iterable<D> horizontal, P pos, D gravity, D back,
            int distance, BiFunction<P,D,P> offset, UnaryOperator<D> opposite, Predicate<P> traversable) {
        int best = NO_OUTLET;
        for (D side : horizontal) {
            if (side == back) continue;
            P target = offset.apply(pos, side);
            if (!traversable.test(target)) continue;
            if (traversable.test(offset.apply(target, gravity))) return distance;
            if (distance < SEARCH_DEPTH) best = Math.min(best, cost(horizontal, target, gravity,
                    opposite.apply(side), distance + 1, offset, opposite, traversable));
        }
        return best;
    }
}
