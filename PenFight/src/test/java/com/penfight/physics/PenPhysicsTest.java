package com.penfight.physics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.penfight.model.Pen;
import com.penfight.model.StandardPen;
import com.penfight.model.Vector2D;
import org.junit.jupiter.api.Test;

class PenPhysicsTest {

    private static final double DT = 1.0 / 120;
    private final PenPhysics physics = new PenPhysics();

    private Pen pen() {
        return new StandardPen(new Vector2D(100, 100), 0);
    }

    private double slideUntilStopped(Pen pen) {
        double start = pen.getPosition().getX();
        int frames = 0;
        while (!physics.isAtRest(pen) && frames++ < 120 * 30) {
            physics.applyFriction(pen, DT);
            pen.update(DT);
        }
        return pen.getPosition().getX() - start;
    }

    @Test
    void frictionSlowsAPenGraduallyNotInstantly() {
        Pen pen = pen();
        pen.setVelocity(new Vector2D(800, 0));
        physics.applyFriction(pen, DT);
        double afterOne = pen.getVelocity().length();
        assertTrue(afterOne < 800 && afterOne > 780, "one small step only removes a little speed: " + afterOne);
    }

    @Test
    void penAlwaysComesToACompleteStopInFiniteTime() {
        Pen pen = pen();
        pen.setVelocity(new Vector2D(1150, 0));
        slideUntilStopped(pen);
        assertEquals(0, pen.getVelocity().length(), 1e-9);
        assertTrue(physics.isAtRest(pen));
    }

    @Test
    void harderShotsSlideFurther() {
        Pen slow = pen();
        slow.setVelocity(new Vector2D(300, 0));
        Pen fast = pen();
        fast.setVelocity(new Vector2D(900, 0));
        assertTrue(slideUntilStopped(fast) > 2 * slideUntilStopped(slow));
    }

    @Test
    void travelEstimateMatchesTheRealSlide() {
        for (double speed : new double[]{150, 500, 1000}) {
            Pen pen = pen();
            pen.setVelocity(new Vector2D(speed, 0));
            double real = slideUntilStopped(pen);
            assertEquals(real, physics.estimateTravelDistance(speed), real * 0.03 + 1.0);
        }
    }

    @Test
    void fullPowerShotCrossesAboutHalfTheTable() {
        double distance = physics.estimateTravelDistance(new StandardPen(Vector2D.ZERO, 0).getMaxShotSpeed());
        assertTrue(distance > 350 && distance < 650, "slide distance at full power: " + distance);
    }

    @Test
    void spinFadesOut() {
        Pen pen = pen();
        pen.setAngularVelocity(6);
        for (int i = 0; i < 120 * 10; i++) {
            physics.applyFriction(pen, DT);
        }
        assertEquals(0, pen.getAngularVelocity(), 1e-9);
    }

    @Test
    void restingPenStaysAtRest() {
        Pen pen = pen();
        assertTrue(physics.isAtRest(pen));
        physics.applyFriction(pen, DT);
        assertFalse(pen.isMoving());
    }
}
