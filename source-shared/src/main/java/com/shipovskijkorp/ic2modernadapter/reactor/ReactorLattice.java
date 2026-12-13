package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.reactor.ReactorCycle.Cell;
import static com.shipovskijkorp.ic2modernadapter.reactor.ReactorComponent.Kind.CONDENSATOR;

/** Fixed-stride, mutable component lattice. All cell-local heat and adjacency rules live here. */
final class ReactorLattice {
    private final Cell[] cells;
    private final int width;

    ReactorLattice(Cell[] cells, int width) {
        if (cells.length != ReactorCycle.SLOTS || width < 3 || width > ReactorCycle.COLS) {
            throw new IllegalArgumentException("reactor grid");
        }
        this.cells = cells;
        this.width = width;
    }

    int width() { return width; }
    Cell cell(int index) { return index < 0 ? null : cells[index]; }
    void replace(int index, Cell next) { cells[index] = next; }

    int[] neighbors(int index) {
        int x = index % ReactorCycle.COLS, y = index / ReactorCycle.COLS;
        return new int[]{x > 0 ? index - 1 : -1, x + 1 < width ? index + 1 : -1,
                y > 0 ? index - ReactorCycle.COLS : -1, y + 1 < ReactorCycle.ROWS ? index + ReactorCycle.COLS : -1};
    }

    boolean acceptsHeat(int index) {
        Cell c = cell(index);
        return c != null && c.spec() != null && c.spec().storesHeat()
                && (c.spec().kind() != CONDENSATOR || c.damage() < c.spec().capacity());
    }

    /** Return signed unaccepted heat. A cell exceeding capacity is destroyed. */
    int transfer(int index, int amount) {
        Cell c = cell(index);
        if (c == null || c.spec() == null || !c.spec().storesHeat()) return amount;
        ReactorComponent spec = c.spec();
        if (spec.kind() == CONDENSATOR) {
            if (amount <= 0) return amount;
            int accepted = Math.min(amount, spec.capacity() - c.damage());
            replace(index, c.withDamage(c.damage() + accepted));
            return amount - accepted;
        }
        int total = c.damage() + amount;
        if (total > spec.capacity()) {
            replace(index, null);
            // Legacy heat storage reports a signed remainder on burnout.
            return spec.capacity() - total + 1;
        }
        replace(index, c.withDamage(Math.max(0, total)));
        return Math.min(0, total);
    }

    static int exposedHeat(Cell cell) {
        return cell.spec().kind() == CONDENSATOR ? 0 : cell.damage();
    }
}
