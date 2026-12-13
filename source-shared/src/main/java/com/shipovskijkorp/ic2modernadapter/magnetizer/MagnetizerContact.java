package com.shipovskijkorp.ic2modernadapter.magnetizer;

import java.lang.ref.WeakReference;
import java.util.Arrays;

/** Per-player, per-logical-side collision accounting. No references to players or block entities. */
public final class MagnetizerContact {
    private WeakReference<Object> world = new WeakReference<>(null);
    private long tick;
    private long[] cells = new long[4];
    private int size;

    /** Each distinct pole block can contribute once during a world tick. */
    public boolean visit(Object world, long tick, long cell) {
        if (this.world.get() != world) {
            this.world = new WeakReference<>(world);
            this.tick = tick;
            size = 0;
        } else if (this.tick != tick) {
            this.tick = tick;
            size = 0;
        }
        for (int i = 0; i < size; i++) {
            if (cells[i] == cell) return false;
        }
        if (size == cells.length) cells = Arrays.copyOf(cells, cells.length * 2);
        cells[size++] = cell;
        return true;
    }

    /** Retain the input channel for two ticks after contact; never across worlds. */
    public boolean recent(Object world, long now) {
        return size > 0 && this.world.get() == world && now >= tick && now - tick <= 2;
    }
}
