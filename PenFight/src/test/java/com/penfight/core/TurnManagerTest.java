package com.penfight.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.penfight.model.PenColor;
import com.penfight.model.Player;
import com.penfight.model.StandardPen;
import com.penfight.model.Vector2D;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class TurnManagerTest {

    private static List<Player> players(int count) {
        List<Player> list = new ArrayList<>();
        PenColor[] colors = PenColor.values();
        for (int i = 0; i < count; i++) {
            list.add(new Player("P" + (i + 1), colors[i], new StandardPen(Vector2D.ZERO, 0)));
        }
        return list;
    }

    @Test
    void playerOneStartsWithAFullTimer() {
        List<Player> list = players(2);
        TurnManager turns = new TurnManager(list, new TurnTimer());
        turns.start();
        assertSame(list.get(0), turns.getActivePlayer());
        assertTrue(turns.isAiming());
        assertEquals(10, turns.getSecondsLeft());
    }

    @Test
    void twoPlayersAlternate() {
        List<Player> list = players(2);
        TurnManager turns = new TurnManager(list, new TurnTimer());
        turns.start();
        turns.advance();
        assertSame(list.get(1), turns.getActivePlayer());
        turns.advance();
        assertSame(list.get(0), turns.getActivePlayer());
    }

    @Test
    void fourPlayersFollowTheSameSequentialOrder() {
        List<Player> list = players(4);
        TurnManager turns = new TurnManager(list, new TurnTimer());
        turns.start();
        for (int round = 0; round < 2; round++) {
            for (int i = 0; i < 4; i++) {
                assertSame(list.get(i), turns.getActivePlayer());
                turns.advance();
            }
        }
        assertEquals(9, turns.getTurnNumber());
    }

    @Test
    void onlyTheActivePlayerIsActive() {
        List<Player> list = players(3);
        TurnManager turns = new TurnManager(list, new TurnTimer());
        turns.start();
        assertTrue(turns.isActive(list.get(0)));
        assertFalse(turns.isActive(list.get(1)));
        assertFalse(turns.isActive(list.get(2)));
    }

    @Test
    void timerRunsOnlyWhileAiming() {
        TurnManager turns = new TurnManager(players(2), new TurnTimer());
        turns.start();
        assertFalse(turns.tickAiming(4));
        assertEquals(6, turns.getSecondsLeft());
        assertTrue(turns.shotFired());
        assertFalse(turns.isAiming());
        turns.tickAiming(100);                                       // ignored while the pens move
        assertEquals(6, turns.getSecondsLeft());
    }

    @Test
    void timeoutIsReportedWhenTheTimerReachesZero() {
        TurnManager turns = new TurnManager(players(2), new TurnTimer());
        turns.start();
        assertFalse(turns.tickAiming(9.9));
        assertTrue(turns.tickAiming(0.2));
    }

    @Test
    void onlyOneShotPerTurn() {
        TurnManager turns = new TurnManager(players(2), new TurnTimer());
        turns.start();
        assertTrue(turns.shotFired());
        assertFalse(turns.shotFired());
    }

    @Test
    void advanceRestartsTheTenSecondCountdown() {
        TurnManager turns = new TurnManager(players(2), new TurnTimer());
        turns.start();
        turns.tickAiming(7);
        turns.advance();
        assertEquals(10, turns.getSecondsLeft());
        assertEquals(TurnPhase.AIMING, turns.getPhase());
    }

    @Test
    void needsAtLeastOnePlayer() {
        assertThrows(IllegalArgumentException.class, () -> new TurnManager(List.of(), new TurnTimer()));
    }
}
