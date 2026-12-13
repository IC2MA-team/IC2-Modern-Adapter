package com.shipovskijkorp.ic2modernadapter.machine;

/** A partial result can only replace a single input; finished results must fit the output. */
public final class BottlerRules {
    private BottlerRules() { }
    public static boolean canProcess(int inputCount, int resultCount, boolean finished, boolean outputFits, int amount) {
        return inputCount > 0 && resultCount >= 0 && resultCount <= 1 && amount > 0
                && (finished ? outputFits : inputCount == 1 && resultCount == 1);
    }
}
