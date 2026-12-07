package com.penfight.effect;

import com.penfight.core.Updatable;
import javafx.scene.canvas.GraphicsContext;

/**
 * Abstract short-lived visual effect (collision ring, dash streak, ...).
 * Subclasses only decide how to draw themselves at a given progress 0..1.
 */
public abstract class Effect implements Updatable {

    private final double duration;
    private double age;

    protected Effect(double durationSeconds) {
        this.duration = durationSeconds;
    }

    @Override
    public void update(double deltaSeconds) {
        age += deltaSeconds;
    }

    public boolean isFinished() { return age >= duration; }

    /** 0 at the start, 1 at the end. */
    protected double getProgress() { return Math.min(1.0, age / duration); }

    public abstract void render(GraphicsContext gc);
}
