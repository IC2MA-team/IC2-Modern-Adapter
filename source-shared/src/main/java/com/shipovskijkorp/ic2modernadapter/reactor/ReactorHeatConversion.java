package com.shipovskijkorp.ic2modernadapter.reactor;

/** Converts one cycle of vented heat without losing the remainder or overflowing either tank. */
public final class ReactorHeatConversion {
    static final int BASE_HU_PER_HEAT = 40;

    private ReactorHeatConversion() { }

    public record Result(int consumedMb, int emittedHu, int returnedHeat, int remainderHu) { }

    public static Result convert(int vented, int remainderHu, int available, int room, int huPerMb) {
        return convert(vented, remainderHu, available, room, huPerMb, BASE_HU_PER_HEAT);
    }

    public static Result convert(int vented, int remainderHu, int available, int room, int huPerMb, int huPerHeat) {
        if (huPerHeat < 0 || huPerMb < 0) throw new IllegalArgumentException("negative heat rate");
        if (huPerHeat == 0) return new Result(0, 0, Math.max(0, vented), 0);
        long hu = Math.max(0, vented) * (long) huPerHeat + Math.max(0, Math.min(huPerHeat - 1, remainderHu));
        int consumed = huPerMb == 0 ? 0 : (int) Math.min(Math.max(0, Math.min(available, room)), hu / huPerMb);
        int emitted = consumed * huPerMb;
        long unspent = hu - emitted;
        return new Result(consumed, emitted, (int) (unspent / huPerHeat), (int) (unspent % huPerHeat));
    }
}
