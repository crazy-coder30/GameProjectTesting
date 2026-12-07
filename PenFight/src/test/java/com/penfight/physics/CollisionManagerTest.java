package com.penfight.physics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.penfight.model.HeavyPen;
import com.penfight.model.Pen;
import com.penfight.model.StandardPen;
import com.penfight.model.Vector2D;
import org.junit.jupiter.api.Test;

class CollisionManagerTest {

    private final CollisionManager collisions = new CollisionManager();

    private Pen pen(double x, double y, double angle) {
        return new StandardPen(new Vector2D(x, y), angle);
    }

    @Test
    void farApartPensDoNotCollide() {
        CollisionResult result = collisions.resolve(pen(200, 280, 0), pen(700, 280, Math.PI));
        assertFalse(result.collided());
        assertEquals(0, result.impactSpeed(), 1e-9);
    }

    @Test
    void sideBySidePensCloseEnoughOverlap() {
        assertTrue(collisions.overlaps(pen(300, 280, 0), pen(300, 295, 0)));
        assertFalse(collisions.overlaps(pen(300, 280, 0), pen(300, 330, 0)));
    }

    @Test
    void overlappingPensAreSeparated() {
        Pen a = pen(300, 280, 0);
        Pen b = pen(300, 292, 0);
        collisions.resolve(a, b);
        assertFalse(collisions.overlaps(a, b));
    }

    @Test
    void headOnHitPushesTheVictimAwayAndSlowsTheAttacker() {
        Pen attacker = pen(300, 280, 0);
        Pen victim = pen(465, 280, Math.PI);                         // tips 4 units apart after widening
        attacker.setVelocity(new Vector2D(800, 0));
        victim.moveTo(new Vector2D(300 + 182 - 4, 280));            // tip to tip, slightly overlapping
        CollisionResult result = collisions.resolve(attacker, victim);
        assertTrue(result.collided());
        assertTrue(result.impactSpeed() > 700);
        assertTrue(victim.getVelocity().getX() > 600, "victim: " + victim.getVelocity());
        assertTrue(attacker.getVelocity().getX() < 200, "attacker loses most of its speed: " + attacker.getVelocity());
    }

    @Test
    void theHarderTheHitTheBiggerThePush() {
        double[] pushes = new double[2];
        double[] speeds = {300, 900};
        for (int i = 0; i < 2; i++) {
            Pen attacker = pen(300, 280, 0);
            Pen victim = pen(474, 280, Math.PI);
            attacker.setVelocity(new Vector2D(speeds[i], 0));
            collisions.resolve(attacker, victim);
            pushes[i] = victim.getVelocity().getX();
        }
        assertTrue(pushes[1] > 2.5 * pushes[0], pushes[0] + " vs " + pushes[1]);
    }

    @Test
    void aHitNearTheEndMakesTheOtherPenSpin() {
        Pen attacker = pen(300, 280, 0);                              // tip at (380, 280)
        Pen victim = pen(400, 330, Math.PI / 2);                      // vertical, centre 50 below the hit
        attacker.setVelocity(new Vector2D(400, 0));
        collisions.resolve(attacker, victim);
        assertTrue(Math.abs(victim.getAngularVelocity()) > 0.5, "spin: " + victim.getAngularVelocity());
        assertTrue(victim.getVelocity().getX() > 0);
    }

    @Test
    void aHitOnTheCentreDoesNotSpinThePen() {
        Pen attacker = pen(300, 280, 0);
        Pen victim = pen(400, 280, Math.PI / 2);
        attacker.setVelocity(new Vector2D(400, 0));
        collisions.resolve(attacker, victim);
        assertEquals(0, victim.getAngularVelocity(), 1e-6);
    }

    @Test
    void pensAreNeverMovingTowardsEachOtherAfterTheHit() {
        Pen a = pen(300, 280, 0);
        Pen b = pen(300 + 176, 280, Math.PI);
        a.setVelocity(new Vector2D(500, 0));
        b.setVelocity(new Vector2D(-300, 0));
        collisions.resolve(a, b);
        assertTrue(a.getVelocity().getX() <= b.getVelocity().getX());
    }

    @Test
    void symmetricHeadOnHitIsFair() {
        Pen a = pen(300, 280, 0);
        Pen b = pen(300 + 176, 280, Math.PI);
        a.setVelocity(new Vector2D(400, 0));
        b.setVelocity(new Vector2D(-400, 0));
        collisions.resolve(a, b);
        assertEquals(-a.getVelocity().getX(), b.getVelocity().getX(), 1e-6);
        assertEquals(0, a.getAngularVelocity(), 1e-6);
    }

    @Test
    void movingApartPensGetNoImpulse() {
        Pen a = pen(300, 280, 0);
        Pen b = pen(300 + 176, 280, Math.PI);
        a.setVelocity(new Vector2D(-100, 0));
        CollisionResult result = collisions.resolve(a, b);
        assertTrue(result.collided());
        assertEquals(0, result.impactSpeed(), 1e-9);
        assertEquals(0, b.getVelocity().length(), 1e-9);
    }

    @Test
    void aHeavyPenIsPushedLessThanAStandardPen() {
        Pen attackerOne = pen(300, 280, 0);
        Pen light = pen(474, 280, Math.PI);
        attackerOne.setVelocity(new Vector2D(600, 0));
        collisions.resolve(attackerOne, light);

        Pen attackerTwo = pen(300, 280, 0);
        Pen heavy = new HeavyPen(new Vector2D(474, 280), Math.PI);
        attackerTwo.setVelocity(new Vector2D(600, 0));
        collisions.resolve(attackerTwo, heavy);

        assertTrue(heavy.getVelocity().getX() < light.getVelocity().getX());
    }
}
