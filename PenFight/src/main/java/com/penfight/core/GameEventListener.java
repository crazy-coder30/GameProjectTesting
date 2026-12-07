package com.penfight.core;

import com.penfight.model.Player;
import com.penfight.model.Vector2D;
import com.penfight.physics.Shot;

/**
 * Observer interface. Sound, effects and messages implement it and react to
 * game events without the engine knowing who listens.
 * Default methods let a listener override only what it needs.
 */
public interface GameEventListener {

    default void onCountdownTick(int secondsLeft) { }

    default void onMatchStart() { }

    /** A new turn began for this player (timer is back at 10 s). */
    default void onTurnStart(Player player) { }

    /** Last seconds of a turn: 3, 2, 1. */
    default void onTurnTick(int secondsLeft) { }

    /** The player did not shoot in time; the turn is skipped. */
    default void onTurnTimeout(Player player) { }

    /** The player released the mouse and the pen was launched. */
    default void onShot(Player player, Shot shot) { }

    default void onCollision(Player first, Player second, Vector2D point, double impactSpeed) { }

    /** A pen fully left the table at exitPosition and was respawned. */
    default void onPenOut(Player player, Vector2D exitPosition) { }

    default void onMatchEnd(GameResult result) { }
}
