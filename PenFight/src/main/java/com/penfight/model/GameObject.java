package com.penfight.model;

import com.penfight.core.Updatable;
import java.util.Objects;

/**
 * Abstract base class for everything that lives on the table.
 * Inheritance: Pen extends GameObject.
 * Encapsulation: fields are private and change only through methods.
 * Template method: update() is final and calls the overridable hook onUpdate().
 */
public abstract class GameObject implements Updatable {

    private Vector2D position;
    private Vector2D velocity = Vector2D.ZERO;
    private double angle;
    private double angularVelocity;

    protected GameObject(Vector2D startPosition, double startAngle) {
        this.position = Objects.requireNonNull(startPosition);
        this.angle = startAngle;
    }

    /** Every object decides its own collision radius. */
    public abstract double getRadius();

    /** Hook for subclasses (timers, animation); default does nothing. */
    protected void onUpdate(double deltaSeconds) { }

    @Override
    public final void update(double deltaSeconds) {
        position = position.add(velocity.scale(deltaSeconds));
        angle += angularVelocity * deltaSeconds;
        onUpdate(deltaSeconds);
    }

    public Vector2D getPosition()     { return position; }
    public Vector2D getVelocity()     { return velocity; }
    public double getAngle()          { return angle; }
    public double getAngularVelocity() { return angularVelocity; }

    public void setVelocity(Vector2D velocity)  { this.velocity = Objects.requireNonNull(velocity); }
    public void addVelocity(Vector2D change)    { this.velocity = velocity.add(change); }
    public void moveTo(Vector2D newPosition)    { this.position = Objects.requireNonNull(newPosition); }
    public void setAngle(double angle)          { this.angle = angle; }
    public void setAngularVelocity(double w)    { this.angularVelocity = w; }
    public void addAngularVelocity(double w)    { this.angularVelocity += w; }
}
