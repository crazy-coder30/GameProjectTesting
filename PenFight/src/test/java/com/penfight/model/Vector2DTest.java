package com.penfight.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class Vector2DTest {

    @Test
    void addsAndScales() {
        Vector2D v = new Vector2D(1, 2).add(new Vector2D(3, 4)).scale(2);
        assertEquals(8, v.getX(), 1e-9);
        assertEquals(12, v.getY(), 1e-9);
    }

    @Test
    void normalizeGivesLengthOne() {
        assertEquals(1.0, new Vector2D(3, 4).normalize().length(), 1e-9);
    }

    @Test
    void normalizeOfZeroIsZero() {
        assertEquals(0.0, Vector2D.ZERO.normalize().length(), 1e-9);
    }

    @Test
    void crossProductHasTheRightSign() {
        assertEquals(1.0, new Vector2D(1, 0).cross(new Vector2D(0, 1)), 1e-9);
        assertEquals(-1.0, new Vector2D(0, 1).cross(new Vector2D(1, 0)), 1e-9);
    }

    @Test
    void perpendicularAndAngle() {
        Vector2D perpendicular = new Vector2D(1, 0).perpendicular();
        assertEquals(0, perpendicular.getX(), 1e-9);
        assertEquals(1, perpendicular.getY(), 1e-9);
        assertEquals(Math.PI / 2, perpendicular.angle(), 1e-9);
        assertEquals(1.0, Vector2D.fromAngle(0.7).length(), 1e-9);
    }
}
