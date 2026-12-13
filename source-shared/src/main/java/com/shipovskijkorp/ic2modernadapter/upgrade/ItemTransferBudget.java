package com.shipovskijkorp.ic2modernadapter.upgrade;

/** A single face's item allowance. Commit accounting follows the storage adapter's returned result. */
public final class ItemTransferBudget {
    private int remaining;
    public ItemTransferBudget(int remaining) { this.remaining = remaining; }
    public boolean exhausted() { return remaining <= 0; }
    public int request(int slotLimit, int resourceLimit, int occupied) {
        return Math.min(Math.min(slotLimit, resourceLimit) - occupied, remaining);
    }
    public int offer(int available) { return Math.min(available, remaining); }
    public int accepted(int offered, int remainder) { return Math.max(0, Math.min(offered, offered - remainder)); }
    public void consume(int moved) { remaining -= moved; }
}
