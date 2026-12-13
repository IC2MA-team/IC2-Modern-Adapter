package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ObjDoubleConsumer;

/** Allocates damage across ordered protection layers; equipment mutations belong to the caller. */
public final class ProtectionAllocator {
    private ProtectionAllocator() {}

    public record Layer<T>(T target, int priority, double ratio, double capacity) {}

    public static <T> double allocate(double damage, List<Layer<T>> layers,
                                      ObjDoubleConsumer<Layer<T>> payment) {
        double remaining = damage;
        for (int priority : new int[]{10, 9, 8, 0}) {
            if (remaining <= 0) break;
            List<Layer<T>> group = new ArrayList<>(4);
            for (Layer<T> piece : layers) if (piece.priority == priority && piece.capacity > 0) group.add(piece);
            if (group.isEmpty()) continue;
            double ratio = group.stream().mapToDouble(Layer::ratio).sum();
            double requested = Math.min(1, ratio) * remaining;
            double available = requested, weights = ratio;
            // Redistribute only within a group whose total nominal protection reaches 100%.
            if (ratio >= 1) {
                boolean changed;
                do {
                    changed = false;
                    for (int i = group.size() - 1; i >= 0; i--) {
                        Layer<T> p = group.get(i);
                        if (weights > 0 && p.capacity < available * p.ratio / weights) {
                            payment.accept(p, p.capacity);
                            available -= p.capacity;
                            weights -= p.ratio;
                            remaining -= p.capacity;
                            group.remove(i);
                            changed = true;
                        }
                    }
                } while (changed && weights > 0);
            }
            for (Layer<T> p : group) {
                if (weights <= 0) break;
                double absorbed = Math.min(p.capacity, available * p.ratio / weights);
                payment.accept(p, absorbed);
                remaining -= absorbed;
            }
        }
        return remaining;
    }
}
