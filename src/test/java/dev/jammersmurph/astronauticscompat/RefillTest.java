package dev.jammersmurph.astronauticscompat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RefillTest {
    @Test void capsRateCapacityAndSupply() {
        assertEquals(10, Refill.amount(0, 1000, 8000));
        assertEquals(3, Refill.amount(997, 1000, 8000));
        assertEquals(2, Refill.amount(0, 4000, 2));
        assertEquals(0, Refill.amount(1000, 1000, 8000));
        assertEquals(0, Refill.amount(4001, 4000, 8000));
        assertEquals(0, Refill.amount(0, 0, 8000));
        assertEquals(0, Refill.amount(0, 1000, 0));
    }
}
