package com.penfight.core;

/** Countdown for one turn (10 seconds). It only counts when tick() is called. */
public class TurnTimer {

    public static final double DEFAULT_SECONDS = 10.0;

    private final double turnSeconds;
    private double remaining;

    public TurnTimer() {
        this(DEFAULT_SECONDS);
    }

    public TurnTimer(double turnSeconds) {
        if (turnSeconds <= 0) {
            throw new IllegalArgumentException("Turn time must be positive");
        }
        this.turnSeconds = turnSeconds;
        this.remaining = turnSeconds;
    }

    /** Back to the full time (start of a new turn). */
    public void reset() { remaining = turnSeconds; }

    public void tick(double deltaSeconds) {
        remaining = Math.max(0, remaining - deltaSeconds);
    }

    public boolean isExpired()            { return remaining <= 0; }
    public double getRemainingSeconds()   { return remaining; }
    public double getElapsedSeconds()     { return turnSeconds - remaining; }
    public double getTurnSeconds()        { return turnSeconds; }

    /** 1.0 at the start of the turn, 0.0 when time is up. */
    public double getFraction()           { return remaining / turnSeconds; }

    /** Whole seconds shown to the players: 10, 9, 8 ... 1 (never 0 while time is left). */
    public int getSecondsLeft()           { return (int) Math.ceil(remaining); }
}
