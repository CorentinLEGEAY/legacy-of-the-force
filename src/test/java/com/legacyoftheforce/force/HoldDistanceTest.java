package com.legacyoftheforce.force;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class HoldDistanceTest {
    @Test void adjustmentSaturatesAndReversesAtBothEnds() {
        double distance = 3;
        for (int i = 0; i < 100; i++) distance = HoldDistance.adjust(distance, true, .5, 6);
        assertEquals(5.5, distance);
        assertEquals(5, HoldDistance.adjust(distance, false, .5, 6));
        for (int i = 0; i < 100; i++) distance = HoldDistance.adjust(distance, false, .5, 6);
        assertEquals(1, distance);
        assertEquals(1.5, HoldDistance.adjust(distance, true, .5, 6));
    }

    @Test void reducedReachCannotKeepAnEarlierLongDistance() {
        assertEquals(3.5, HoldDistance.bound(23.5, 4));
        assertEquals(3, HoldDistance.adjust(23.5, false, .5, 4));
        assertEquals(.25, HoldDistance.bound(3, .75));
        assertEquals(0, HoldDistance.bound(3, 0));
    }

    @Test void nonFiniteAndInvalidInputsAreRejected() {
        for (double value : new double[]{Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> HoldDistance.bound(value, 6));
            assertThrows(IllegalArgumentException.class, () -> HoldDistance.bound(3, value));
            assertThrows(IllegalArgumentException.class, () -> HoldDistance.adjust(3, true, value, 6));
        }
        assertThrows(IllegalArgumentException.class, () -> HoldDistance.bound(3, -1));
        assertThrows(IllegalArgumentException.class, () -> HoldDistance.adjust(3, true, 0, 6));
        assertThrows(IllegalArgumentException.class, () -> HoldDistance.adjust(3, false, -1, 6));
    }
}
