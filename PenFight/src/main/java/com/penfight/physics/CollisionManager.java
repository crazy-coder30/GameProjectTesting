package com.penfight.physics;

import com.penfight.model.Geometry;
import com.penfight.model.Pen;
import com.penfight.model.Vector2D;

/**
 * Pen-to-pen collision detection and response for capsule shaped pens.
 * The response is a rigid-body impulse at the contact point, so a hit near
 * the tip pushes AND spins the other pen. The harder the attack, the bigger
 * the push. Both pens are treated exactly the same (fair).
 */
public class CollisionManager {

    /** 1 = perfectly bouncy, 0 = no bounce. */
    public static final double RESTITUTION = 0.8;

    /** True if the two capsules overlap. */
    public boolean overlaps(Pen a, Pen b) {
        Geometry.ClosestPoints closest = Geometry.closestPoints(a.getTail(), a.getTip(), b.getTail(), b.getTip());
        return closest.distance() < a.getRadius() + b.getRadius();
    }

    /** Separates overlapping pens and changes their velocities. */
    public CollisionResult resolve(Pen a, Pen b) {
        Geometry.ClosestPoints closest = Geometry.closestPoints(a.getTail(), a.getTip(), b.getTail(), b.getTip());
        double minDistance = a.getRadius() + b.getRadius();
        if (closest.distance() >= minDistance) {
            return CollisionResult.NONE;
        }

        Vector2D normal = contactNormal(a, b, closest);
        double penetration = minDistance - closest.distance();
        Vector2D contact = closest.pointA().add(normal.scale(a.getRadius()));
        Vector2D radiusA = contact.subtract(a.getPosition());
        Vector2D radiusB = contact.subtract(b.getPosition());

        double inverseMassA = 1.0 / a.getMass();
        double inverseMassB = 1.0 / b.getMass();

        // 1. push the pens apart (lighter pen moves more)
        Vector2D correction = normal.scale(penetration / (inverseMassA + inverseMassB));
        a.moveTo(a.getPosition().subtract(correction.scale(inverseMassA)));
        b.moveTo(b.getPosition().add(correction.scale(inverseMassB)));

        // 2. velocity of each pen at the contact point (linear + spin)
        Vector2D velocityA = a.getVelocity().add(radiusA.perpendicular().scale(a.getAngularVelocity()));
        Vector2D velocityB = b.getVelocity().add(radiusB.perpendicular().scale(b.getAngularVelocity()));
        double approach = velocityB.subtract(velocityA).dot(normal);
        if (approach >= 0) {
            return new CollisionResult(true, 0, contact);       // already moving apart
        }

        // 3. impulse along the normal
        double crossA = radiusA.cross(normal);
        double crossB = radiusB.cross(normal);
        double denominator = inverseMassA + inverseMassB
                + crossA * crossA / a.getMomentOfInertia()
                + crossB * crossB / b.getMomentOfInertia();
        double magnitude = -(1 + RESTITUTION) * approach / denominator;
        Vector2D impulse = normal.scale(magnitude);

        a.addVelocity(impulse.scale(-inverseMassA));
        b.addVelocity(impulse.scale(inverseMassB));
        a.addAngularVelocity(-radiusA.cross(impulse) / a.getMomentOfInertia());
        b.addAngularVelocity(radiusB.cross(impulse) / b.getMomentOfInertia());
        return new CollisionResult(true, -approach, contact);
    }

    /** Unit vector from pen a towards pen b at the contact. */
    private Vector2D contactNormal(Pen a, Pen b, Geometry.ClosestPoints closest) {
        if (closest.distance() > 1e-6) {
            return closest.pointB().subtract(closest.pointA()).normalize();
        }
        Vector2D centres = b.getPosition().subtract(a.getPosition());
        if (centres.length() > 1e-6) {
            return centres.normalize();
        }
        return a.getAxis().perpendicular();
    }
}
