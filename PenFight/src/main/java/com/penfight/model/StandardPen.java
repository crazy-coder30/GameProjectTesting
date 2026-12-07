package com.penfight.model;

/** The default pen used by both players, so the match is fair. */
public class StandardPen extends Pen {

    public StandardPen(Vector2D spawnPoint, double spawnAngle) {
        super(spawnPoint, spawnAngle);
    }

    @Override public double getMass()         { return 1.0; }
    @Override public double getMaxShotSpeed() { return 1150.0; }
}
