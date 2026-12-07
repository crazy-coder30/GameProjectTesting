package com.penfight.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GeometryTest {

    private static Vector2D v(double x, double y) {
        return new Vector2D(x, y);
    }

    @Test
    void closestPointOnSegmentIsClampedToTheEnds() {
        Vector2D end = Geometry.closestPointOnSegment(v(20, 5), v(0, 0), v(10, 0));
        assertEquals(10, end.getX(), 1e-9);
        assertEquals(0, end.getY(), 1e-9);
        assertEquals(5, Geometry.distanceToSegment(v(4, 5), v(0, 0), v(10, 0)), 1e-9);
    }

    @Test
    void parallelSegmentsKeepTheirGap() {
        Geometry.ClosestPoints c = Geometry.closestPoints(v(0, 0), v(10, 0), v(0, 7), v(10, 7));
        assertEquals(7, c.distance(), 1e-9);
    }

    @Test
    void endToEndSegments() {
        Geometry.ClosestPoints c = Geometry.closestPoints(v(0, 0), v(10, 0), v(15, 0), v(25, 0));
        assertEquals(5, c.distance(), 1e-9);
    }

    @Test
    void tShapeMeasuresFromTheTipToTheSide() {
        Geometry.ClosestPoints c = Geometry.closestPoints(v(0, 0), v(10, 0), v(15, -20), v(15, 20));
        assertEquals(5, c.distance(), 1e-9);
        assertEquals(0, c.pointB().getY(), 1e-9);
    }

    @Test
    void crossingSegmentsHaveZeroDistance() {
        Geometry.ClosestPoints c = Geometry.closestPoints(v(0, 0), v(10, 10), v(0, 10), v(10, 0));
        assertEquals(0, c.distance(), 1e-9);
    }

    @Test
    void segmentRectangleDistance() {
        assertEquals(0, Geometry.segmentToRectDistance(v(10, 10), v(50, 10), 100, 100), 1e-9);      // inside
        assertEquals(0, Geometry.segmentToRectDistance(v(-20, 50), v(30, 50), 100, 100), 1e-9);     // crosses the edge
        assertEquals(20, Geometry.segmentToRectDistance(v(120, 10), v(180, 10), 100, 100), 1e-9);   // right of it
        assertEquals(Math.hypot(30, 40), Geometry.segmentToRectDistance(v(130, 140), v(190, 140), 100, 100), 1e-9); // diagonal
    }

    @Test
    void angleDifferenceTakesTheShortWay() {
        assertEquals(0.2, Geometry.angleDifference(Math.PI - 0.1, -Math.PI + 0.1), 1e-9);
        assertEquals(-0.2, Geometry.angleDifference(-Math.PI + 0.1, Math.PI - 0.1), 1e-9);
        assertFalse(Math.abs(Geometry.angleDifference(0, 7)) > Math.PI);
        assertTrue(Math.abs(Geometry.angleDifference(0, 2 * Math.PI)) < 1e-9);
    }
}
