package com.penfight.effect;

import com.penfight.model.Vector2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Expanding white ring with sparks where two pens hit. */
public class CollisionEffect extends Effect {

    private static final int SPARKS = 8;

    private final Vector2D position;

    public CollisionEffect(Vector2D position) {
        super(0.45);
        this.position = position;
    }

    @Override
    public void render(GraphicsContext gc) {
        double p = getProgress();
        double alpha = 1.0 - p;
        double ring = 12 + 48 * p;
        gc.setStroke(Color.rgb(255, 255, 255, alpha));
        gc.setLineWidth(4 * (1 - p) + 1);
        gc.strokeOval(position.getX() - ring, position.getY() - ring, ring * 2, ring * 2);

        gc.setStroke(Color.rgb(255, 220, 90, alpha));
        gc.setLineWidth(3);
        for (int i = 0; i < SPARKS; i++) {
            double angle = i * Math.PI * 2 / SPARKS;
            double from = ring * 0.6;
            double to = ring * 1.25;
            gc.strokeLine(position.getX() + Math.cos(angle) * from, position.getY() + Math.sin(angle) * from,
                          position.getX() + Math.cos(angle) * to,   position.getY() + Math.sin(angle) * to);
        }
    }
}
