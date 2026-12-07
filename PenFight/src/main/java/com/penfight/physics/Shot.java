package com.penfight.physics;

import com.penfight.model.Vector2D;

/**
 * The result of one aim: where the pen would go and how hard.
 *
 * @param direction    unit vector, opposite to the drag
 * @param power        0..1, proportional to the drag distance (capped)
 * @param speed        launch speed in units per second
 * @param dragDistance how far the mouse was dragged (units)
 * @param valid        false when the drag is too short to count as a shot
 */
public record Shot(Vector2D direction, double power, double speed, double dragDistance, boolean valid) {

    public static final Shot NONE = new Shot(Vector2D.ZERO, 0, 0, 0, false);

    public Vector2D velocity() { return direction.scale(speed); }

    public int powerPercent()  { return (int) Math.round(power * 100); }
}
