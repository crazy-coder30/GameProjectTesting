package com.penfight.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TimerManagerTest {

    @Test
    void rejectsDurationsOutsideThreeToFifteen() {
        TimerManager timer = new TimerManager();
        assertThrows(IllegalArgumentException.class, () -> timer.configure(2));
        assertThrows(IllegalArgumentException.class, () -> timer.configure(16));
    }

    @Test
    void acceptsTheLimits() {
        TimerManager timer = new TimerManager();
        timer.configure(3);
        assertEquals("03:00", timer.format());
        timer.configure(15);
        assertEquals("15:00", timer.format());
    }

    @Test
    void doesNotCountUntilStarted() {
        TimerManager timer = new TimerManager();
        timer.configure(3);
        timer.tick(10);
        assertEquals(180, timer.getRemainingSeconds(), 1e-9);
    }

    @Test
    void countsDownAndFinishesAtZero() {
        TimerManager timer = new TimerManager();
        timer.configure(3);
        timer.start();
        timer.tick(60);
        assertEquals("02:00", timer.format());
        assertFalse(timer.isFinished());
        timer.tick(1000);
        assertTrue(timer.isFinished());
        assertEquals("00:00", timer.format());
    }

    @Test
    void stopFreezesTheClock() {
        TimerManager timer = new TimerManager();
        timer.configure(3);
        timer.start();
        timer.tick(5);
        timer.stop();
        timer.tick(50);
        assertEquals(175, timer.getRemainingSeconds(), 1e-9);
    }
}
