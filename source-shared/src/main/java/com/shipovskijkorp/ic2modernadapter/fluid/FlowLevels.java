package com.shipovskijkorp.ic2modernadapter.fluid;

import java.util.function.IntSupplier;

/** Amount transitions; suppliers preserve the short-circuiting of world reads. */
public final class FlowLevels {
    private FlowLevels() {}
    public static int replenish(boolean fedVertically, IntSupplier horizontalSupply) {
        return fedVertically ? 7 : horizontalSupply.getAsInt() - 1;
    }
    public static boolean canSpread(int amount, IntSupplier verticalAmount) {
        return amount > 1 && (amount == 8 || verticalAmount.getAsInt() == 0);
    }
    public static int spreadAmount(boolean fedVertically, int amount) {
        return fedVertically ? 7 : amount - 1;
    }
}
