package com.shipovskijkorp.ic2modernadapter.menu;

/** Ordered player inventory geometry. Container slots are registered before the hotbar. */
public final class PlayerInventoryLayout {
    public static final int COLUMNS = 9;
    public static final int MAIN_SLOTS = 27;
    public static final int TOTAL_SLOTS = 36;
    public static final int STEP = 18;
    public static final int HOTBAR_OFFSET = 58;

    @FunctionalInterface
    public interface PositionConsumer {
        void accept(int inventoryIndex, int x, int y);
    }

    public static void visit(int x, int y, PositionConsumer consumer) {
        for (int position = 0; position < TOTAL_SLOTS; position++) {
            boolean hotbar = position >= MAIN_SLOTS;
            int index = hotbar ? position - MAIN_SLOTS : position + COLUMNS;
            int rowOffset = hotbar ? HOTBAR_OFFSET : position / COLUMNS * STEP;
            consumer.accept(index, x + position % COLUMNS * STEP, y + rowOffset);
        }
    }

    private PlayerInventoryLayout() {}
}
