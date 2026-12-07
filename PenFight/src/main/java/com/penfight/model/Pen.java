package com.penfight.model;

/**
 * Abstract pen: a large capsule (a line segment with rounded ends).
 * Shared behaviour (grab test, launch, respawn, protection) lives here; the numbers that make pen types different are
 * ABSTRACT getters, so each subclass must supply them (polymorphism).
 */
public abstract class Pen extends GameObject {

    /** Half the length of the straight centre line (without the rounded ends). */
    private static final double HALF_LENGTH = 80.0;
    /** Radius of the capsule = half of the pen thickness. */
    private static final double RADIUS = 11.0;
    private static final double PROTECTION_SECONDS = 2.0;

    private final Vector2D spawnPoint;
    private final double spawnAngle;
    private double protectionLeft;

    protected Pen(Vector2D spawnPoint, double spawnAngle) {
        super(spawnPoint, spawnAngle);
        this.spawnPoint = spawnPoint;
        this.spawnAngle = spawnAngle;
    }

    public abstract double getMass();

    /** Speed (units per second) of a shot with 100 % power. */
    public abstract double getMaxShotSpeed();

    @Override
    public double getRadius() { return RADIUS; }

    public double getHalfLength() { return HALF_LENGTH; }

    /** Total visible length including both rounded ends. */
    public double getLength() { return 2 * (HALF_LENGTH + RADIUS); }

    /** Rod-like moment of inertia: heavier and longer pens turn more slowly. */
    public double getMomentOfInertia() {
        double length = getLength();
        return getMass() * length * length / 12.0;
    }

    public Vector2D getAxis() { return Vector2D.fromAngle(getAngle()); }

    /** The writing end (centre of the rounded tip). */
    public Vector2D getTip()  { return getPosition().add(getAxis().scale(HALF_LENGTH)); }

    /** The tail end (centre of the rounded tail). */
    public Vector2D getTail() { return getPosition().subtract(getAxis().scale(HALF_LENGTH)); }

    public Vector2D getSpawnPoint() { return spawnPoint; }

    public double getSpawnAngleValue() { return spawnAngle; }

    /** True if the point touches the pen, or is within tolerance of it. Any part of the pen counts. */
    public boolean containsPoint(Vector2D point, double tolerance) {
        return Geometry.distanceToSegment(point, getTail(), getTip()) <= RADIUS + tolerance;
    }

    public boolean isProtected() { return protectionLeft > 0; }

    /** True while the pen still slides or spins. */
    public boolean isMoving() {
        return getVelocity().length() > 0 || getAngularVelocity() != 0;
    }

    /** Gives the pen its shot velocity and points it along the shot. */
    public void launch(Vector2D velocity) {
        setVelocity(velocity);
        setAngularVelocity(0);                           // the pen keeps its orientation; only physics rotates it later
    }

    /** Back to the original start position with temporary protection. */
    public void respawn() {
        moveTo(spawnPoint);
        setVelocity(Vector2D.ZERO);
        setAngularVelocity(0);
        setAngle(spawnAngle);
        protectionLeft = PROTECTION_SECONDS;
    }

    @Override
    protected void onUpdate(double deltaSeconds) {
        protectionLeft = Math.max(0, protectionLeft - deltaSeconds);
    }
}
