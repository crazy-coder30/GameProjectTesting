package com.penfight.core;

import com.penfight.model.Player;
import java.util.List;

/**
 * Decides whose turn it is. Works for any number of players
 * (P1 -> P2 -> P3 -> P4 -> P1 ...), so 3 and 4 player modes can be added later.
 * It knows nothing about physics or drawing.
 */
public class TurnManager {

    private final List<Player> players;
    private final TurnTimer timer;
    private int activeIndex;
    private int turnNumber = 1;
    private TurnPhase phase = TurnPhase.AIMING;

    public TurnManager(List<Player> players, TurnTimer timer) {
        if (players.isEmpty()) {
            throw new IllegalArgumentException("At least one player is needed");
        }
        this.players = List.copyOf(players);
        this.timer = timer;
    }

    /** Player 1 gets the first turn with a full timer. */
    public void start() {
        activeIndex = 0;
        turnNumber = 1;
        phase = TurnPhase.AIMING;
        timer.reset();
    }

    public Player getActivePlayer()         { return players.get(activeIndex); }
    public boolean isActive(Player player)  { return getActivePlayer() == player; }
    public TurnPhase getPhase()             { return phase; }
    public boolean isAiming()               { return phase == TurnPhase.AIMING; }
    public int getTurnNumber()              { return turnNumber; }
    public TurnTimer getTimer()             { return timer; }
    public int getSecondsLeft()             { return timer.getSecondsLeft(); }

    /** Counts the turn timer down. Only runs while aiming. Returns true when time is up. */
    public boolean tickAiming(double deltaSeconds) {
        if (phase != TurnPhase.AIMING) {
            return false;
        }
        timer.tick(deltaSeconds);
        return timer.isExpired();
    }

    /** The active player shot: wait for the pens to stop. False if a shot was already fired. */
    public boolean shotFired() {
        if (phase != TurnPhase.AIMING) {
            return false;
        }
        phase = TurnPhase.MOVING;
        return true;
    }

    /** Next player's turn, timer back to 10 seconds. */
    public void advance() {
        activeIndex = (activeIndex + 1) % players.size();
        turnNumber++;
        phase = TurnPhase.AIMING;
        timer.reset();
    }
}
