package com.penfight.physics;

import com.penfight.model.Vector2D;

/**
 * What happened when two pens were tested.
 *
 * @param collided    true if the pens touched
 * @param impactSpeed closing speed along the contact normal (0 if they were separating)
 * @param point       contact point on the table
 */
public record CollisionResult(boolean collided, double impactSpeed, Vector2D point) {

    public static final CollisionResult NONE = new CollisionResult(false, 0, Vector2D.ZERO);
}
