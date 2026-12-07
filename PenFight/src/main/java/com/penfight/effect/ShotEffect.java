package com.penfight.effect;

import com.penfight.model.Vector2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Attack animation: a shock ring and speed streaks behind a pen that was just shot. */
public class ShotEffect extends Effect {

    private final Vector2D position;
    private final double angle;
    private final double power;
    private final Color color;

    public ShotEffect(Vector2D position, double angle, double power, Color color) {
        super(0.45);
        this.position = position;
        this.angle = angle;
        this.power = power;
        this.color = color;
    }

    @Override
    public void render(GraphicsContext gc) {
        double progress = getProgress();
        double alpha = 1.0 - progress;

        double ring = 20 + 70 * progress;
        gc.setStroke(Color.color(color.getRed(), color.getGreen(), color.getBlue(), alpha * 0.8));
        gc.setLineWidth(5 * (1 - progress) + 1);
        gc.strokeOval(position.getX() - ring, position.getY() - ring, ring * 2, ring * 2);

        Vector2D back = Vector2D.fromAngle(angle + Math.PI);
        Vector2D side = back.perpendicular();
        gc.setStroke(Color.color(1, 1, 1, alpha * 0.75));
        gc.setLineWidth(3);
        double length = (30 + 90 * power) * (0.4 + 0.6 * progress);
        for (int i = -2; i <= 2; i++) {
            Vector2D start = position.add(side.scale(i * 9)).add(back.scale(40 + Math.abs(i) * 6));
            Vector2D end = start.add(back.scale(length));
            gc.strokeLine(start.getX(), start.getY(), end.getX(), end.getY());
        }
    }
}
