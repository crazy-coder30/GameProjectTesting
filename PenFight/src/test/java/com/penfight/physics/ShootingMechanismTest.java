package com.penfight.physics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.penfight.model.Pen;
import com.penfight.model.StandardPen;
import com.penfight.model.Vector2D;
import org.junit.jupiter.api.Test;

class ShootingMechanismTest {

    private final ShootingMechanism shooting = new ShootingMechanism();
    private final Pen pen = new StandardPen(new Vector2D(300, 280), 0);
    private final Vector2D anchor = new Vector2D(300, 280);

    private Shot drag(double dx, double dy) {
        return shooting.calculate(anchor, new Vector2D(300 + dx, 280 + dy), pen);
    }

    @Test
    void penGoesOppositeToTheDrag() {
        Shot shot = drag(-100, 0);                                   // drag left
        assertEquals(1, shot.direction().getX(), 1e-9);              // shoot right
        assertEquals(0, shot.direction().getY(), 1e-9);
        Shot up = drag(0, 80);                                       // drag down
        assertEquals(-1, up.direction().getY(), 1e-9);               // shoot up
    }

    @Test
    void diagonalDragsGiveDiagonalShots() {
        Shot shot = drag(-60, -60);
        assertEquals(Math.sqrt(0.5), shot.direction().getX(), 1e-9);
        assertEquals(Math.sqrt(0.5), shot.direction().getY(), 1e-9);
    }

    @Test
    void powerIsProportionalToTheDragDistance() {
        Shot weak = drag(-20, 0);
        Shot medium = drag(-60, 0);
        Shot strong = drag(-120, 0);
        assertEquals(20.0 / 140, weak.power(), 1e-9);
        assertEquals(60.0 / 140, medium.power(), 1e-9);
        assertEquals(120.0 / 140, strong.power(), 1e-9);
        assertEquals(3 * weak.speed(), medium.speed(), 1e-6);
        assertEquals(2 * medium.speed(), strong.speed(), 1e-6);
        assertTrue(weak.speed() < medium.speed() && medium.speed() < strong.speed());
    }

    @Test
    void dragLengthIsCappedAtTheMaximum() {
        Shot huge = drag(-900, 0);
        assertEquals(1.0, huge.power(), 1e-9);
        assertEquals(pen.getMaxShotSpeed(), huge.speed(), 1e-9);
        assertEquals(100, huge.powerPercent());
    }

    @Test
    void tooShortADragIsNotAValidShot() {
        assertFalse(drag(-10, 0).valid());
        assertTrue(drag(-15, 0).valid());
        assertFalse(drag(0, 0).valid());
    }

    @Test
    void anyAnchorPointWorksBecauseOnlyTheDragMatters() {
        Vector2D tailPoint = new Vector2D(228, 281);
        Shot fromTail = shooting.calculate(tailPoint, tailPoint.add(new Vector2D(-100, 0)), pen);
        Shot fromCentre = drag(-100, 0);
        assertEquals(fromCentre.speed(), fromTail.speed(), 1e-9);
        assertEquals(fromCentre.direction().getX(), fromTail.direction().getX(), 1e-9);
    }

    @Test
    void velocityMatchesDirectionAndSpeed() {
        Shot shot = drag(-70, 0);
        assertEquals(shot.speed(), shot.velocity().getX(), 1e-9);
        assertEquals(0, shot.velocity().getY(), 1e-9);
    }

    @Test
    void limitsAreConfigurable() {
        ShootingMechanism custom = new ShootingMechanism(5, 50);
        Shot shot = custom.calculate(anchor, anchor.add(new Vector2D(-25, 0)), pen);
        assertEquals(0.5, shot.power(), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> new ShootingMechanism(50, 50));
        assertThrows(IllegalArgumentException.class, () -> new ShootingMechanism(-1, 50));
    }
}
