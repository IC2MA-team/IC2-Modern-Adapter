package com.shipovskijkorp.ic2modernadapter.menu;

import java.util.function.Predicate;

/** Ordered, lazy routing rules. A failed transfer is distinct from an ineligible target. */
public final class TransferRoutes {
    @FunctionalInterface
    public interface Mover<T> {
        boolean move(T stack, int first, int end, boolean reverse);
    }

    public record Rule<T>(Predicate<T> accepts, int first, int end) {}

    public static <T> Rule<T> into(Predicate<T> accepts, int first, int end) {
        return new Rule<>(accepts, first, end);
    }

    /** Standard machine priority: do not fall through if an eligible slot is full. */
    @SafeVarargs
    public static <T> boolean firstMatch(T stack, Mover<T> mover, Rule<T>... rules) {
        for (Rule<T> rule : rules) {
            if (rule.accepts().test(stack)) return mover.move(stack, rule.first(), rule.end(), false);
        }
        return false;
    }

    /** Container processing priority: continue to another eligible destination on failure. */
    @SafeVarargs
    public static <T> boolean firstSuccess(T stack, Mover<T> mover, Rule<T>... rules) {
        for (Rule<T> rule : rules) {
            if (rule.accepts().test(stack) && mover.move(stack, rule.first(), rule.end(), false)) return true;
        }
        return false;
    }

    public static <T> boolean otherPlayerSection(T stack, Mover<T> mover, int index, int first, int end) {
        int split = first + PlayerInventoryLayout.MAIN_SLOTS;
        return index < split ? mover.move(stack, split, end, false) : mover.move(stack, first, split, false);
    }

    private TransferRoutes() {}
}
