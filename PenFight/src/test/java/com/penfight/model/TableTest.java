package com.penfight.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TableTest {

    private final Table table = new Table(1000, 560);

    private Pen pen(double x, double y, double angle) {
        return new StandardPen(new Vector2D(x, y), angle);
    }

    @Test
    void spawnPointsAreSymmetricAndInside() {
        Vector2D left = table.getSpawnPoint(0);
        Vector2D right = table.getSpawnPoint(1);
        assertEquals(1000, left.getX() + right.getX(), 1e-9);
        assertEquals(left.getY(), right.getY(), 1e-9);
        assertFalse(table.isFullyOutside(pen(left.getX(), left.getY(), 0)));
        assertFalse(table.isFullyOutside(pen(right.getX(), right.getY(), Math.PI)));
    }

    @Test
    void pensStartPointingAtEachOther() {
        assertEquals(0, table.getSpawnAngle(0), 1e-9);
        assertEquals(Math.PI, table.getSpawnAngle(1), 1e-9);
    }

    @Test
    void penHangingOverTheEdgeIsNotOutside() {
        assertFalse(table.isFullyOutside(pen(1060, 280, 0)));      // half the pen is still on the table
        assertFalse(table.isFullyOutside(pen(1090, 280, 0)));      // tail end 10 units out, radius 11: still touching
    }

    @Test
    void penCompletelyBeyondTheEdgeIsOutside() {
        assertTrue(table.isFullyOutside(pen(1095, 280, 0)));       // tail end 15 units out > radius
        assertTrue(table.isFullyOutside(pen(-100, 280, 0)));
        assertTrue(table.isFullyOutside(pen(500, 700, Math.PI / 2)));
    }

    @Test
    void aTipStillOverTheTableKeepsAPenIn() {
        assertFalse(table.isFullyOutside(pen(1070, 280, Math.PI)), "tip points back over the table");
    }
}
