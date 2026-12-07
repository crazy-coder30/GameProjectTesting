package com.penfight.physics;

import com.penfight.model.Pen;
import com.penfight.model.Vector2D;

/**
 * Sliding physics: friction and gradual deceleration for moving and
 * spinning pens. Movement itself (position += velocity * dt) is done by
 * the pen's own update().
 */
public class PenPhysics {

    /** Speed lost per second, proportional to the speed (smooth slowing). */
    public static final double FRICTION = 1.9;
    /** Constant deceleration that makes slow pens come to a clean stop (units/s^2). */
    public static final double CONSTANT_DECELERATION = 110.0;
    public static final double ANGULAR_DAMPING = 3.0;
    /** Below this speed (units/s) a pen is considered stopped. */
    public static final double STOP_SPEED = 6.0;
    public static final double STOP_SPIN = 0.08;

    private static final double ESTIMATE_STEP = 1.0 / 240;

    /** One time step of friction. */
    public void applyFriction(Pen pen, double deltaSeconds) {
        double speed = pen.getVelocity().length();
        if (speed > 0) {
            double newSpeed = nextSpeed(speed, deltaSeconds);
            pen.setVelocity(newSpeed < STOP_SPEED
                    ? Vector2D.ZERO
                    : pen.getVelocity().scale(newSpeed / speed));
        }
        double spin = pen.getAngularVelocity();
        if (spin != 0) {
            double newSpin = spin * Math.exp(-ANGULAR_DAMPING * deltaSeconds);
            pen.setAngularVelocity(Math.abs(newSpin) < STOP_SPIN ? 0 : newSpin);
        }
    }

    /** True when the pen neither slides nor spins. */
    public boolean isAtRest(Pen pen) {
        return pen.getVelocity().length() < STOP_SPEED && Math.abs(pen.getAngularVelocity()) < STOP_SPIN;
    }

    /** How far a pen launched at this speed slides on an empty table (for the aim line). */
    public double estimateTravelDistance(double launchSpeed) {
        double distance = 0;
        double speed = launchSpeed;
        while (speed >= STOP_SPEED) {
            distance += speed * ESTIMATE_STEP;
            speed = nextSpeed(speed, ESTIMATE_STEP);
        }
        return distance;
    }

    private static double nextSpeed(double speed, double deltaSeconds) {
        return speed * Math.exp(-FRICTION * deltaSeconds) - CONSTANT_DECELERATION * deltaSeconds;
    }
}
