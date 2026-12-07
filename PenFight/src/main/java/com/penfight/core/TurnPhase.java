package com.penfight.core;

/** The two phases of every turn. */
public enum TurnPhase {
    /** The active player may aim and shoot; the turn timer runs. */
    AIMING,
    /** A shot was fired; wait until every pen has stopped. The turn timer is off. */
    MOVING
}
