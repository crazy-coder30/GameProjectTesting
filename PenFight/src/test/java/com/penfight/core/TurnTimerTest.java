package com.penfight.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TurnTimerTest {

    @Test
    void aTurnLastsExactlyTenSeconds() {
        TurnTimer timer = new TurnTimer();
        assertEquals(10.0, timer.getRemainingSeconds(), 1e-9);
        assertEquals(10, timer.getSecondsLeft());
        assertEquals(1.0, timer.getFraction(), 1e-9);
    }

    @Test
    void countsDownAsTenNineEight() {
        TurnTimer timer = new TurnTimer();
        timer.tick(0.5);
        assertEquals(10, timer.getSecondsLeft());
        timer.tick(0.6);
        assertEquals(9, timer.getSecondsLeft());
        timer.tick(1.0);
        assertEquals(8, timer.getSecondsLeft());
    }

    @Test
    void expiresAtZeroAndNeverGoesNegative() {
        TurnTimer timer = new TurnTimer();
        timer.tick(9.99);
        assertFalse(timer.isExpired());
        assertEquals(1, timer.getSecondsLeft());
        timer.tick(5);
        assertTrue(timer.isExpired());
        assertEquals(0, timer.getRemainingSeconds(), 1e-9);
        assertEquals(0, timer.getSecondsLeft());
    }

    @Test
    void resetRestoresTheFullTime() {
        TurnTimer timer = new TurnTimer();
        timer.tick(20);
        timer.reset();
        assertFalse(timer.isExpired());
        assertEquals(10.0, timer.getRemainingSeconds(), 1e-9);
        assertEquals(0.0, timer.getElapsedSeconds(), 1e-9);
    }

    @Test
    void rejectsANonPositiveDuration() {
        assertThrows(IllegalArgumentException.class, () -> new TurnTimer(0));
    }
}
