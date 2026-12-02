package com.encdata.astronautics.content.misc;

/** Integer mB bookkeeping shared by item refilling and its regression tests. */
public final class OxygenTransfer {
    private OxygenTransfer() {}

    public static int amount(int stored, int capacity, int available, int rate) {
        if (capacity <= 0 || available <= 0 || rate <= 0) return 0;
        long space = (long) capacity - Math.max(0, stored);
        return (int) Math.max(0L, Math.min(space, Math.min(available, rate)));
    }
}
