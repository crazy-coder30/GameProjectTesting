package com.penfight.model;

/**
 * Pure geometry helpers for capsule shaped pens (a line segment with a radius).
 * No state, no JavaFX: easy to unit test.
 */
public final class Geometry {

    private static final double EPSILON = 1e-9;

    private Geometry() { }

    /** Result of a closest-points query between two segments. */
    public record ClosestPoints(Vector2D pointA, Vector2D pointB, double distance) { }

    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /** Point on segment a-b that is nearest to p. */
    public static Vector2D closestPointOnSegment(Vector2D p, Vector2D a, Vector2D b) {
        Vector2D ab = b.subtract(a);
        double lengthSquared = ab.dot(ab);
        if (lengthSquared < EPSILON) {
            return a;
        }
        double t = clamp(p.subtract(a).dot(ab) / lengthSquared, 0, 1);
        return a.add(ab.scale(t));
    }

    public static double distanceToSegment(Vector2D p, Vector2D a, Vector2D b) {
        return p.distanceTo(closestPointOnSegment(p, a, b));
    }

    /** Closest points between segment p1-q1 and segment p2-q2. */
    public static ClosestPoints closestPoints(Vector2D p1, Vector2D q1, Vector2D p2, Vector2D q2) {
        Vector2D d1 = q1.subtract(p1);
        Vector2D d2 = q2.subtract(p2);
        Vector2D r = p1.subtract(p2);
        double a = d1.dot(d1);
        double e = d2.dot(d2);
        double f = d2.dot(r);
        double s;
        double t;

        if (a <= EPSILON && e <= EPSILON) {
            s = 0;
            t = 0;
        } else if (a <= EPSILON) {
            s = 0;
            t = clamp(f / e, 0, 1);
        } else {
            double c = d1.dot(r);
            if (e <= EPSILON) {
                t = 0;
                s = clamp(-c / a, 0, 1);
            } else {
                double b = d1.dot(d2);
                double denominator = a * e - b * b;
                s = denominator > EPSILON ? clamp((b * f - c * e) / denominator, 0, 1) : 0;
                t = (b * s + f) / e;
                if (t < 0) {
                    t = 0;
                    s = clamp(-c / a, 0, 1);
                } else if (t > 1) {
                    t = 1;
                    s = clamp((b - c) / a, 0, 1);
                }
            }
        }
        Vector2D pointA = p1.add(d1.scale(s));
        Vector2D pointB = p2.add(d2.scale(t));
        return new ClosestPoints(pointA, pointB, pointA.distanceTo(pointB));
    }

    /** Distance from a point to the rectangle (0,0)-(width,height); 0 if inside. */
    public static double pointToRectDistance(Vector2D p, double width, double height) {
        double dx = Math.max(Math.max(-p.getX(), p.getX() - width), 0);
        double dy = Math.max(Math.max(-p.getY(), p.getY() - height), 0);
        return Math.hypot(dx, dy);
    }

    /** True if segment a-b touches the rectangle (0,0)-(width,height) (Liang-Barsky). */
    public static boolean segmentIntersectsRect(Vector2D a, Vector2D b, double width, double height) {
        double dx = b.getX() - a.getX();
        double dy = b.getY() - a.getY();
        double[] p = {-dx, dx, -dy, dy};
        double[] q = {a.getX(), width - a.getX(), a.getY(), height - a.getY()};
        double t0 = 0;
        double t1 = 1;
        for (int i = 0; i < 4; i++) {
            if (Math.abs(p[i]) < EPSILON) {
                if (q[i] < 0) {
                    return false;
                }
            } else {
                double ratio = q[i] / p[i];
                if (p[i] < 0) {
                    if (ratio > t1) {
                        return false;
                    }
                    t0 = Math.max(t0, ratio);
                } else {
                    if (ratio < t0) {
                        return false;
                    }
                    t1 = Math.min(t1, ratio);
                }
            }
        }
        return true;
    }

    /** Smallest distance between segment a-b and the rectangle (0 if they touch). */
    public static double segmentToRectDistance(Vector2D a, Vector2D b, double width, double height) {
        if (segmentIntersectsRect(a, b, width, height)) {
            return 0;
        }
        double best = Math.min(pointToRectDistance(a, width, height), pointToRectDistance(b, width, height));
        Vector2D[] corners = {
            new Vector2D(0, 0), new Vector2D(width, 0), new Vector2D(width, height), new Vector2D(0, height)
        };
        for (Vector2D corner : corners) {
            best = Math.min(best, distanceToSegment(corner, a, b));
        }
        return best;
    }

    /** Smallest signed difference between two angles, in (-PI, PI]. */
    public static double angleDifference(double from, double to) {
        double difference = (to - from) % (2 * Math.PI);
        if (difference > Math.PI) {
            difference -= 2 * Math.PI;
        } else if (difference <= -Math.PI) {
            difference += 2 * Math.PI;
        }
        return difference;
    }
}
