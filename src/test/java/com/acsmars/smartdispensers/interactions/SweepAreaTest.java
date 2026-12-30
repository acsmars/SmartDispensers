package com.acsmars.smartdispensers.interactions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SweepAreaTest {
    @Test
    void sidewaysIsCentredTwoInFrontAtTheSameHeight() {
        assertArrayEquals(new int[]{11, 64, -1, 13, 64, 1}, SweepArea.of(10, 64, 0, 1, 0, 0)); // east
        assertArrayEquals(new int[]{-1, 64, -3, 1, 64, -1}, SweepArea.of(0, 64, 0, 0, 0, -1)); // north
    }

    @Test
    void upAndDownAreCentredOnTheBlockInFront() {
        assertArrayEquals(new int[]{-1, 65, -1, 1, 65, 1}, SweepArea.of(0, 64, 0, 0, 1, 0));
        assertArrayEquals(new int[]{-1, 63, -1, 1, 63, 1}, SweepArea.of(0, 64, 0, 0, -1, 0));
    }

    @Test
    void sweepDamageMatchesVanilla() {
        assertEquals(1 + 7 * 0.5, SweepArea.sweepDamage(7, 1), 1e-9);
        assertEquals(1 + 7 * 0.75, SweepArea.sweepDamage(7, 3), 1e-9);
    }
}
