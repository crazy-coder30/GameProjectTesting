package com.penfight.core;

import com.penfight.model.Vector2D;
import com.penfight.physics.Shot;

/**
 * What the active player is doing with the mouse right now: where the drag
 * started (anchor), where the mouse is, and the shot this drag would give.
 * Renderers and the HUD only read it.
 */
public class AimState {

    private boolean active;
    private Vector2D anchor = Vector2D.ZERO;
    private Vector2D current = Vector2D.ZERO;
    private Shot shot = Shot.NONE;

    public boolean isActive()      { return active; }
    public Vector2D getAnchor()    { return anchor; }
    public Vector2D getCurrent()   { return current; }
    public Shot getShot()          { return shot; }

    public void begin(Vector2D point) {
        active = true;
        anchor = point;
        current = point;
        shot = Shot.NONE;
    }

    public void update(Vector2D point, Shot newShot) {
        current = point;
        shot = newShot;
    }

    public void clear() {
        active = false;
        shot = Shot.NONE;
    }
}
