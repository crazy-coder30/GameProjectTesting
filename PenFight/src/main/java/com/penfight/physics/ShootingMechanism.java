package com.penfight.physics;

import com.penfight.model.Pen;
import com.penfight.model.Vector2D;

/**
 * Turns a mouse drag into a shot (direction, power, speed).
 * Rules: the pen goes OPPOSITE to the drag; power grows linearly with the
 * drag distance; drags shorter than minDrag are ignored and drags longer
 * than maxDrag are capped. Both limits are configurable.
 */
public class ShootingMechanism {

    public static final double DEFAULT_MIN_DRAG = 15.0;
    public static final double DEFAULT_MAX_DRAG = 140.0;

    private final double minDrag;
    private final double maxDrag;

    public ShootingMechanism() {
        this(DEFAULT_MIN_DRAG, DEFAULT_MAX_DRAG);
    }

    public ShootingMechanism(double minDrag, double maxDrag) {
        if (minDrag < 0 || maxDrag <= minDrag) {
            throw new IllegalArgumentException("Need 0 <= minDrag < maxDrag");
        }
        this.minDrag = minDrag;
        this.maxDrag = maxDrag;
    }

    public double getMinDrag() { return minDrag; }
    public double getMaxDrag() { return maxDrag; }

    /** Shot for a drag from anchor (where the mouse was pressed) to current. */
    public Shot calculate(Vector2D anchor, Vector2D current, Pen pen) {
        Vector2D drag = current.subtract(anchor);
        double distance = drag.length();
        if (distance < 1e-9) {
            return Shot.NONE;
        }
        Vector2D direction = drag.scale(-1).normalize();
        double power = Math.min(distance, maxDrag) / maxDrag;
        double speed = power * pen.getMaxShotSpeed();
        return new Shot(direction, power, speed, distance, distance >= minDrag);
    }
}
