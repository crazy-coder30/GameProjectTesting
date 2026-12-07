package com.penfight.effect;

import com.penfight.model.Vector2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** A ring that shrinks into the spawn point while the pen reappears. */
public class RespawnEffect extends Effect {

    private final Vector2D position;
    private final Color color;

    public RespawnEffect(Vector2D position, Color color) {
        super(0.7);
        this.position = position;
        this.color = color;
    }

    @Override
    public void render(GraphicsContext gc) {
        double p = getProgress();
        double radius = 80 * (1 - p) + 6;
        gc.setStroke(Color.color(color.getRed(), color.getGreen(), color.getBlue(), 0.4 + 0.6 * p));
        gc.setLineWidth(5 * (1 - p) + 1);
        gc.strokeOval(position.getX() - radius, position.getY() - radius, radius * 2, radius * 2);
        gc.setFill(Color.color(color.getRed(), color.getGreen(), color.getBlue(), 0.25 * p));
        gc.fillOval(position.getX() - 22, position.getY() - 22, 44, 44);
    }
}
