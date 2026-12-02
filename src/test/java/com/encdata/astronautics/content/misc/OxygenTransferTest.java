package com.encdata.astronautics.content.misc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OxygenTransferTest {
    @Test
    void limitedByRateFluidAndRemainingItemCapacity() {
        assertEquals(10, OxygenTransfer.amount(0, 1000, 8000, 10));
        assertEquals(3, OxygenTransfer.amount(0, 1000, 3, 10));
        assertEquals(1, OxygenTransfer.amount(999, 1000, 8000, 10));
        assertEquals(10, OxygenTransfer.amount(3990, 4000, 10, 10));
    }

    @Test
    void emptyFluidFullItemsAndUnsupportedItemsNeverTransfer() {
        assertEquals(0, OxygenTransfer.amount(0, 1000, 0, 10));
        assertEquals(0, OxygenTransfer.amount(1000, 1000, 8000, 10));
        assertEquals(0, OxygenTransfer.amount(1200, 1000, 8000, 10));
        assertEquals(0, OxygenTransfer.amount(0, 0, 8000, 10));
        assertEquals(0, OxygenTransfer.amount(0, 1000, 8000, 0));
    }

    @Test
    void refillConservesOxygenAndCannotOverfill() {
        int stored = 137;
        int fluid = 900;
        int initial = stored + fluid;
        for (int tick = 0; tick < 200; tick++) {
            int moved = OxygenTransfer.amount(stored, 1000, fluid, 10);
            stored += moved;
            fluid -= moved;
            assertEquals(initial, stored + fluid);
            assertTrue(stored <= 1000);
            assertTrue(fluid >= 0);
        }
        assertEquals(1000, stored);
        assertEquals(37, fluid);
    }
}
