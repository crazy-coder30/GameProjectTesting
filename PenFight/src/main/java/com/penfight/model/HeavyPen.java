package com.penfight.model;

/** Example of a FUTURE pen type: heavier and slower. Not used in version 1. */
public class HeavyPen extends Pen {

    public HeavyPen(Vector2D spawnPoint, double spawnAngle) {
        super(spawnPoint, spawnAngle);
    }

    @Override public double getMass()         { return 1.5; }
    @Override public double getMaxShotSpeed() { return 950.0; }
}
