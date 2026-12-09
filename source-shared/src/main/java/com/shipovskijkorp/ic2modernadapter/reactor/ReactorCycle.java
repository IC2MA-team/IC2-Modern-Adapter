package com.shipovskijkorp.ic2modernadapter.reactor;

import java.util.ArrayList;
import java.util.List;
import static com.shipovskijkorp.ic2modernadapter.reactor.ReactorComponent.Kind.*;

/** Deterministic two-pass simulation. Slot indices use a fixed stride so changing chamber
 * count never relocates components in rows that remain available. No game classes are needed. */
public final class ReactorCycle {
    public static final int COLS = 9, ROWS = 6, SLOTS = COLS * ROWS, PERIOD = 20;
    public record Cell(String path, int damage, int count) {
        public ReactorComponent spec() { return ReactorComponent.find(path); }
        Cell withDamage(int value) { return new Cell(path, value, count); }
    }
    public record Result(int heat, int maxHeat, float effectModifier, float euPerTick, int emittedHeat, boolean generating) {}
    private final Cell[] grid;
    private final int width;
    private final boolean running, fluid;
    private int heat, maxHeat = 10000, emitted;
    private float effect = 1, output;
    public ReactorCycle(Cell[] grid, int width, int heat, boolean running, boolean fluid) {
        if (grid.length != SLOTS || width < 3 || width > 9) throw new IllegalArgumentException("reactor grid");
        this.grid = grid; this.width = width; this.heat = Math.max(0, heat); this.running = running; this.fluid = fluid;
    }
    public Result run() {
        for (boolean thermal : new boolean[]{true, false}) {
            for (int y = 0; y < ROWS; y++) for (int x = 0; x < width; x++) {
                int i = y * COLS + x; Cell cell = grid[i];
                if (cell == null || cell.spec() == null) continue;
                ReactorComponent s = cell.spec();
                if (s.kind() == FUEL && running) fuel(i, cell, s, thermal);
                else if (thermal) thermal(i, cell, s);
            }
        }
        return new Result(heat, maxHeat, effect, fluid ? 0 : output * 5, emitted, output > 0);
    }
    private int[] neighbors(int index) {
        int x = index % COLS, y = index / COLS;
        return new int[]{x > 0 ? index - 1 : -1, x + 1 < width ? index + 1 : -1,
                y > 0 ? index - COLS : -1, y + 1 < ROWS ? index + COLS : -1};
    }
    private Cell cell(int index) { return index < 0 ? null : grid[index]; }
    private boolean acceptsHeat(int index) {
        Cell c = cell(index);
        return c != null && c.spec() != null && c.spec().storesHeat()
                && (c.spec().kind() != CONDENSATOR || c.damage < c.spec().capacity());
    }
    /** Return signed unaccepted heat. A cell exceeding capacity is destroyed. */
    private int transfer(int index, int amount) {
        Cell c = cell(index);
        if (c == null || c.spec() == null || !c.spec().storesHeat()) return amount;
        ReactorComponent s = c.spec();
        if (s.kind() == CONDENSATOR) {
            if (amount <= 0) return amount;
            int accepted = Math.min(amount, s.capacity() - c.damage);
            grid[index] = c.withDamage(c.damage + accepted);
            return amount - accepted;
        }
        int total = c.damage + amount;
        if (total > s.capacity()) {
            grid[index] = null;
            // Legacy heat storage reports a signed remainder on burnout.
            return s.capacity() - total + 1;
        }
        grid[index] = c.withDamage(Math.max(0, total));
        return Math.min(0, total);
    }
    private float energy(Cell c) { return c.spec().mox() ? 1 + 4F * heat / maxHeat : 1; }
    private void fuel(int index, Cell c, ReactorComponent s, boolean thermal) {
        for (int rod = 0; rod < s.a(); rod++) {
            int pulses = 1 + s.a() / 2;
            if (!thermal) output += pulses * energy(c);
            int[] adjacent = neighbors(index);
            for (int target : adjacent) if (pulse(index, target, thermal)) pulses++;
            if (!thermal) continue;
            int generated = 2 * pulses * (pulses + 1);
            if (fluid && s.mox() && heat > maxHeat * .5F) generated *= 2;
            List<Integer> acceptors = new ArrayList<>(4);
            for (int target : adjacent) if (acceptsHeat(target)) acceptors.add(target);
            for (int n = 0; n < acceptors.size() && generated > 0; n++) {
                int share = generated / (acceptors.size() - n);
                generated += transfer(acceptors.get(n), share) - share;
            }
            heat += Math.max(0, generated);
        }
        if (!thermal) grid[index] = c.damage + 1 >= s.capacity()
                ? new Cell(s.depletedKey(), 0, 1) : c.withDamage(c.damage + 1);
    }
    private boolean pulse(int origin, int target, boolean thermal) {
        Cell c = cell(target);
        if (c == null || c.spec() == null) return false;
        ReactorComponent s = c.spec();
        switch (s.kind()) {
            case FUEL -> { if (!thermal) output += energy(c); return true; }
            case REFLECTOR -> {
                if (!thermal) output += energy(grid[origin]);
                else if (s.capacity() > 0) grid[target] = c.damage + 1 >= s.capacity() ? null : c.withDamage(c.damage + 1);
                return true;
            }
            case BREEDER -> {
                if (c.damage >= s.capacity()) return false;
                if (thermal) {
                    int damage = c.damage + s.a() + heat / 3000;
                    grid[target] = damage >= s.capacity()
                            ? new Cell(s.a() == 0 ? "tritium_fuel_rod" : "re_enriched_uranium_fuel_rod", 0, 1)
                            : c.withDamage(damage);
                }
                return true;
            }
            default -> { return false; }
        }
    }
    private void thermal(int i, Cell c, ReactorComponent s) {
        switch (s.kind()) {
            case VENT -> {
                int removed = Math.min(heat, s.b());
                if (transfer(i, removed) > 0) return;
                heat -= removed;
                // IC2 finishes self-venting the original stack even when hull intake has just burnt it out.
                if (grid[i] != null) emitted += s.a() + transfer(i, -s.a());
                else emitted += Math.min(c.damage, s.a());
            }
            case SPREAD -> {
                for (int n : neighbors(i)) if (acceptsHeat(n)) emitted += s.a() + transfer(n, -s.a());
            }
            case EXCHANGER -> exchange(i, c, s);
            case PLATING -> { maxHeat += s.a(); effect *= s.modifier(); }
            case BREEDER -> {
                if (c.damage >= s.capacity()) grid[i] = new Cell(s.a() == 0 ? "tritium_fuel_rod" : "re_enriched_uranium_fuel_rod", 0, 1);
            }
            case HEATPACK -> {
                int targetHeat = s.a() * c.count;
                if (heat >= targetHeat) return;
                for (int n : neighbors(i)) if (acceptsHeat(n)) {
                    int add = Math.min(c.count * s.b(), targetHeat - exposedHeat(grid[n]));
                    if (add > 0) transfer(n, add);
                }
            }
            default -> { }
        }
    }
    private static int exposedHeat(Cell cell) {
        return cell.spec().kind() == CONDENSATOR ? 0 : cell.damage;
    }
    private void exchange(int index, Cell c, ReactorComponent s) {
        int ownChange = 0;
        double own = c.damage * 100.0 / s.capacity();
        if (s.a() > 0) for (int n : neighbors(index)) if (acceptsHeat(n)) {
            Cell other = grid[n]; int cap = other.spec().capacity();
            int amount = exchangeAmount(own, exposedHeat(other) * 100.0 / cap, cap, s.a(), s.a(), false);
            ownChange += transfer(n, amount) - amount;
        }
        if (s.b() > 0) {
            int amount = exchangeAmount(own, heat * 100.0 / maxHeat, maxHeat, s.b(), s.a(), true);
            heat += amount; ownChange -= amount;
        }
        transfer(index, ownChange);
    }
    private static int exchangeAmount(double own, double other, int cap, int limit, int lowLimit, boolean round) {
        double factor = other + own / 2;
        double raw = cap * factor / 100;
        int amount = Math.min(limit, round ? (int)Math.round(raw) : (int)raw);
        if (factor < .25) amount = 1;
        else if (factor < .5) amount = lowLimit / 8;
        else if (factor < .75) amount = lowLimit / 4;
        else if (factor < 1) amount = lowLimit / 2;
        int compare = Long.compare(Math.round(own * 10), Math.round(other * 10));
        return amount * compare;
    }
    public static float explosionPower(Cell[] grid, float effect) {
        float base = 10, modifier = 1;
        for (Cell c : grid) if (c != null && c.spec() != null) {
            ReactorComponent s = c.spec();
            switch (s.kind()) {
                case FUEL -> base += 2 * s.a();
                case REFLECTOR -> base -= 1;
                case PLATING -> modifier *= s.modifier();
                case HEATPACK -> {
                    float influence = c.count / 10F;
                    if (influence > 0 && influence < 1) modifier *= influence;
                    else base += influence;
                }
                default -> { }
            }
        }
        return Math.max(0, base * modifier * effect);
    }
}
