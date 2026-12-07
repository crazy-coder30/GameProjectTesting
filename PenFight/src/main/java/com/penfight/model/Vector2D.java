package com.penfight.model;

/** Immutable 2D vector. Immutability = strongest form of encapsulation. */
public final class Vector2D {

    public static final Vector2D ZERO = new Vector2D(0, 0);

    private final double x;
    private final double y;

    public Vector2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /** Unit vector pointing in the given angle (radians, 0 = right, PI/2 = down). */
    public static Vector2D fromAngle(double angle) {
        return new Vector2D(Math.cos(angle), Math.sin(angle));
    }

    public double getX() { return x; }
    public double getY() { return y; }

    public Vector2D add(Vector2D other)      { return new Vector2D(x + other.x, y + other.y); }
    public Vector2D subtract(Vector2D other) { return new Vector2D(x - other.x, y - other.y); }
    public Vector2D scale(double factor)     { return new Vector2D(x * factor, y * factor); }
    public double dot(Vector2D other)        { return x * other.x + y * other.y; }

    /** 2D cross product (z component of the 3D cross product). */
    public double cross(Vector2D other)      { return x * other.y - y * other.x; }

    /** Vector rotated by +90 degrees. */
    public Vector2D perpendicular()          { return new Vector2D(-y, x); }

    public double length()                   { return Math.hypot(x, y); }
    public double distanceTo(Vector2D other) { return subtract(other).length(); }

    /** Direction of this vector in radians. */
    public double angle()                    { return Math.atan2(y, x); }

    public Vector2D normalize() {
        double length = length();
        return length < 1e-9 ? ZERO : new Vector2D(x / length, y / length);
    }

    @Override
    public String toString() {
        return String.format("(%.1f, %.1f)", x, y);
    }
}
