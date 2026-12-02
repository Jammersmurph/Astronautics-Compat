package com.encdata.astronautics.space;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SpacePositionTest {
    @Test
    void normalizesBothSidesOfGridBoundary() {
        SpacePosition positive = SpacePosition.normalize(SpaceGridAddress.ORIGIN, 3_000_000, 0, 0);
        assertEquals(BigInteger.ONE, positive.grid().x());
        assertEquals(-3_000_000, positive.x());

        SpacePosition negative = SpacePosition.normalize(SpaceGridAddress.ORIGIN, -3_000_001, 0, 0);
        assertEquals(BigInteger.ONE.negate(), negative.grid().x());
        assertEquals(2_999_999, negative.x());
    }

    @Test
    void retainsLocalPrecisionAtEnormousGridCoordinates() {
        BigInteger index = BigInteger.TEN.pow(100);
        var grid = new SpaceGridAddress(index, index.negate(), BigInteger.ZERO);
        var position = new SpacePosition(grid, 0.125, -0.25, 0);
        var moved = position.add(new SpaceVec3(0.125, 0.125, 0));
        assertEquals(grid, moved.grid());
        assertEquals(0.25, moved.x());
        assertEquals(-0.125, moved.y());
        assertEquals(new BigDecimal(index).multiply(BigDecimal.valueOf(SpacePosition.GRID_SIZE))
                .add(new BigDecimal("0.25")).stripTrailingZeros().toPlainString(), moved.globalX());
    }

    @Test
    void decimalNormalizationMatchesDoubleNormalization() {
        for (double value : new double[]{-12_000_001, -3_000_001, -3_000_000, 0, 2_999_999, 3_000_000, 12_000_001}) {
            assertEquals(SpacePosition.normalize(SpaceGridAddress.ORIGIN, value, 0, 0),
                    SpacePosition.normalize(SpaceGridAddress.ORIGIN, BigDecimal.valueOf(value),
                            BigDecimal.ZERO, BigDecimal.ZERO));
        }
    }

    @Test
    void rejectsNonFiniteAndUnnormalizedCoordinates() {
        for (double value : new double[]{Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,
                    () -> SpacePosition.normalize(SpaceGridAddress.ORIGIN, value, 0, 0));
        }
        assertThrows(IllegalArgumentException.class,
                () -> new SpacePosition(SpaceGridAddress.ORIGIN, 3_000_000, 0, 0));
    }

    @Test
    void computesDistancesAndAverageAcrossGridBoundary() {
        var left = new SpacePosition(SpaceGridAddress.ORIGIN, 2_999_999, 0, 0);
        var right = SpacePosition.normalize(SpaceGridAddress.ORIGIN, 3_000_001, 0, 0);
        assertEquals(new SpaceVec3(2, 0, 0), left.deltaWithin(right, 2).orElseThrow());
        assertTrue(left.deltaWithin(right, 1).isEmpty());
        assertEquals(SpacePosition.normalize(SpaceGridAddress.ORIGIN, 3_000_000, 0, 0),
                SpacePosition.average(List.of(left, right), 2).orElseThrow());
        assertTrue(SpacePosition.average(List.of(left, right), 1).isEmpty());
        assertTrue(SpacePosition.average(List.of(), 1).isEmpty());
    }
}
