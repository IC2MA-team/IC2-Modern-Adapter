package com.shipovskijkorp.ic2modernadapter.reactor;

/** Heat accounting for the liquid reactor: one hull heat unit equals 40 HU. */
public final class ReactorHeatConversion {
    private ReactorHeatConversion() { }
    public record Result(int consumedMb, int emittedHu, int returnedHeat, int remainderHu) { }
    public static Result convert(int vented, int remainderHu, int available, int room, int huPerMb) {
        if (huPerMb <= 0) throw new IllegalArgumentException("heat cost");
        int hu = Math.max(0, vented * 40 + remainderHu);
        int consumed = Math.min(Math.max(0, Math.min(available, room)), hu / huPerMb);
        int emitted = consumed * huPerMb;
        int unspent = hu - emitted;
        return new Result(consumed, emitted, unspent / 40, unspent % 40);
    }
}
